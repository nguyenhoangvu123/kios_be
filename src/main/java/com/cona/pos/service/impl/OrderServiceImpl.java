package com.cona.pos.service.impl;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.entity.Order;
import com.cona.pos.entity.OrderItem;
import com.cona.pos.exception.BadRequestException;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.mapper.OrderMapper;
import com.cona.pos.repository.OrderRepository;
import com.cona.pos.service.OrderPricingService;
import com.cona.pos.service.OrderService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 100;

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderPricingService orderPricingService;

    @Value("${app.timezone}")
    private String timezone;

    @Override
    public Page<Order> getOrders(LocalDate date, OrderStatus orderStatus, PaymentStatus paymentStatus, int page, int size) {
        if (page < 1) {
            throw new BadRequestException("INVALID_REQUEST", "page phải >= 1");
        }
        if (size < MIN_PAGE_SIZE || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("INVALID_REQUEST", "size phải trong khoảng " + MIN_PAGE_SIZE + "-" + MAX_PAGE_SIZE);
        }

        Specification<Order> spec = buildFilterSpec(date, orderStatus, paymentStatus);
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return orderRepository.findAll(spec, pageable);
    }

    @Override
    public Order getOrder(String id) {
        return findOrderOrThrow(id);
    }

    @Override
    public Order createOrder(CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new ValidationException("EMPTY_CART", "Chưa có món nào trong đơn");
        }

        List<OrderItem> items = orderMapper.toItemEntities(request.items());
        orderPricingService.validateTotal(items, request.total());

        Order order = orderMapper.toEntity(request);
        order.setId(UUID.randomUUID().toString());
        order.setCreatedAt(Instant.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setTotal(orderPricingService.calculateTotal(items));
        order.setItems(items);
        for (int i = 0; i < items.size(); i++) {
            items.get(i).setOrder(order);
            items.get(i).setItemIndex(i);
        }

        return orderRepository.save(order);
    }

    @Override
    public Order updateOrderStatus(String id, OrderStatus orderStatus) {
        Order order = findOrderOrThrow(id);
        order.setOrderStatus(orderStatus);
        return orderRepository.save(order);
    }

    @Override
    public Order updatePaymentStatus(String id, PaymentStatus paymentStatus) {
        Order order = findOrderOrThrow(id);
        order.setPaymentStatus(paymentStatus);
        return orderRepository.save(order);
    }

    @Override
    public void deleteOrder(String id) {
        // order_items có ON DELETE CASCADE (V1__init.sql) nên xoá Order tự dọn
        // luôn các dòng món con, không cần xoá tay từng OrderItem.
        Order order = findOrderOrThrow(id);
        orderRepository.delete(order);
    }

    private Order findOrderOrThrow(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đơn hàng"));
    }

    private Specification<Order> buildFilterSpec(LocalDate date, OrderStatus orderStatus, PaymentStatus paymentStatus) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (date != null) {
                ZoneId zoneId = ZoneId.of(timezone);
                Instant start = date.atStartOfDay(zoneId).toInstant();
                Instant end = date.plusDays(1).atStartOfDay(zoneId).toInstant();
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
                predicates.add(cb.lessThan(root.get("createdAt"), end));
            }
            if (orderStatus != null) {
                predicates.add(cb.equal(root.get("orderStatus"), orderStatus));
            }
            if (paymentStatus != null) {
                predicates.add(cb.equal(root.get("paymentStatus"), paymentStatus));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
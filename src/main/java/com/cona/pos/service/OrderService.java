package com.cona.pos.service;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.entity.Order;
import org.springframework.data.domain.Page;

import java.time.LocalDate;

public interface OrderService {

    /**
     * {@code page} đánh số từ 1. Ném {@link com.cona.pos.exception.BadRequestException}
     * (code {@code INVALID_REQUEST}) nếu {@code page < 1} hoặc {@code size} ngoài
     * khoảng [1, 100].
     */
    Page<Order> getOrders(LocalDate date, OrderStatus orderStatus, PaymentStatus paymentStatus, int page, int size);

    Order getOrder(String id);

    Order createOrder(CreateOrderRequest request);

    Order updateOrderStatus(String id, OrderStatus orderStatus);

    Order updatePaymentStatus(String id, PaymentStatus paymentStatus);

    /** Ném {@link com.cona.pos.exception.NotFoundException} nếu id không tồn tại. */
    void deleteOrder(String id);
}
package com.cona.pos.service.impl;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.dto.request.OrderItemRequest;
import com.cona.pos.entity.Order;
import com.cona.pos.entity.OrderItem;
import com.cona.pos.exception.BadRequestException;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.mapper.OrderMapper;
import com.cona.pos.repository.OrderRepository;
import com.cona.pos.service.OrderPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private OrderPricingService orderPricingService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "timezone", "Asia/Ho_Chi_Minh");
    }

    @Test
    void createOrder_emptyCart_throwsValidationException() {
        CreateOrderRequest request = new CreateOrderRequest(
                "Anh Tuấn", "Bàn 5", OrderType.DINE_IN, List.of(), 0L, PaymentMethod.CASH);

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ValidationException.class)
                .satisfies(ex -> assertThat(((ValidationException) ex).getCode()).isEqualTo("EMPTY_CART"));
    }

    @Test
    void createOrder_success_setsServerControlledFields() {
        OrderItemRequest itemRequest = new OrderItemRequest("pho-bo", "Phở bò tái", 55000, 2, "Ít cay");
        CreateOrderRequest request = new CreateOrderRequest(
                "Anh Tuấn", "Bàn 5", OrderType.DINE_IN, List.of(itemRequest), 118800L, PaymentMethod.CASH);

        OrderItem itemEntity = OrderItem.builder().productId("pho-bo").name("Phở bò tái").price(55000).quantity(2).note("Ít cay").build();
        when(orderMapper.toItemEntities(request.items())).thenReturn(List.of(itemEntity));
        when(orderMapper.toEntity(request)).thenReturn(Order.builder()
                .customerName("Anh Tuấn").table("Bàn 5").orderType(OrderType.DINE_IN).paymentMethod(PaymentMethod.CASH).build());
        when(orderPricingService.calculateTotal(List.of(itemEntity))).thenReturn(118800L);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.createOrder(request);

        verify(orderPricingService).validateTotal(List.of(itemEntity), 118800L);
        assertThat(result.getId()).isNotBlank();
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getOrderStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(result.getPaymentStatus()).isEqualTo(PaymentStatus.UNPAID);
        assertThat(result.getTotal()).isEqualTo(118800L);
        assertThat(result.getItems()).containsExactly(itemEntity);
        assertThat(itemEntity.getOrder()).isEqualTo(result);
    }

    @Test
    void getOrder_notFound_throwsNotFoundException() {
        when(orderRepository.findById("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder("ghost")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void getOrders_delegatesToRepositoryWithSortDescAndPageable() {
        Order order = Order.builder().id("8f2a91").build();
        when(orderRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));

        Page<Order> result = orderService.getOrders(null, null, null, 1, 20);

        assertThat(result.getContent()).containsExactly(order);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderRepository).findAll(any(Specification.class), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(0); // page=1 (1-based) -> pageNumber=0 (Spring Data 0-based)
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("createdAt").isDescending()).isTrue();
    }

    @Test
    void getOrders_pageBelowOne_throwsBadRequestException() {
        assertThatThrownBy(() -> orderService.getOrders(null, null, null, 0, 20))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getCode()).isEqualTo("INVALID_REQUEST"));
    }

    @Test
    void getOrders_sizeOutOfRange_throwsBadRequestException() {
        assertThatThrownBy(() -> orderService.getOrders(null, null, null, 1, 0))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getCode()).isEqualTo("INVALID_REQUEST"));

        assertThatThrownBy(() -> orderService.getOrders(null, null, null, 1, 101))
                .isInstanceOf(BadRequestException.class)
                .satisfies(ex -> assertThat(((BadRequestException) ex).getCode()).isEqualTo("INVALID_REQUEST"));
    }

    @Test
    void updateOrderStatus_notFound_throwsNotFoundException() {
        when(orderRepository.findById("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrderStatus("ghost", OrderStatus.PREPARING))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateOrderStatus_found_updatesAndSaves() {
        Order order = Order.builder().id("8f2a91").orderStatus(OrderStatus.PENDING).build();
        when(orderRepository.findById("8f2a91")).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderService.updateOrderStatus("8f2a91", OrderStatus.PREPARING);

        assertThat(result.getOrderStatus()).isEqualTo(OrderStatus.PREPARING);
    }

    @Test
    void updatePaymentStatus_found_updatesAndSaves() {
        Order order = Order.builder().id("8f2a91").paymentStatus(PaymentStatus.UNPAID).build();
        when(orderRepository.findById("8f2a91")).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderService.updatePaymentStatus("8f2a91", PaymentStatus.PAID);

        assertThat(result.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @Test
    void deleteOrder_notFound_throwsNotFoundException() {
        when(orderRepository.findById("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.deleteOrder("ghost")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteOrder_found_deletesEntity() {
        Order order = Order.builder().id("8f2a91").build();
        when(orderRepository.findById("8f2a91")).thenReturn(Optional.of(order));

        orderService.deleteOrder("8f2a91");

        verify(orderRepository).delete(order);
    }
}
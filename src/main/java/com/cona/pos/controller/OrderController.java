package com.cona.pos.controller;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.dto.request.UpdateOrderStatusRequest;
import com.cona.pos.dto.request.UpdatePaymentStatusRequest;
import com.cona.pos.dto.response.OrderResponse;
import com.cona.pos.dto.response.PageResponse;
import com.cona.pos.entity.Order;
import com.cona.pos.mapper.OrderMapper;
import com.cona.pos.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> getOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) OrderStatus orderStatus,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Order> result = orderService.getOrders(date, orderStatus, paymentStatus, page, size);
        PageResponse<OrderResponse> response = new PageResponse<>(
                orderMapper.toResponseList(result.getContent()),
                page,
                size,
                result.getTotalElements(),
                result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String id) {
        return ResponseEntity.ok(orderMapper.toResponse(orderService.getOrder(id)));
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderMapper.toResponse(orderService.createOrder(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable String id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        OrderResponse response = orderMapper.toResponse(orderService.updateOrderStatus(id, request.orderStatus()));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/payment-status")
    public ResponseEntity<OrderResponse> updatePaymentStatus(
            @PathVariable String id, @Valid @RequestBody UpdatePaymentStatusRequest request) {
        OrderResponse response = orderMapper.toResponse(orderService.updatePaymentStatus(id, request.paymentStatus()));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
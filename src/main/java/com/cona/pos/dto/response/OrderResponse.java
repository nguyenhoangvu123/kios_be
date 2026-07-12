package com.cona.pos.dto.response;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.PaymentStatus;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String customerName,
        String table,
        OrderType orderType,
        List<OrderItemResponse> items,
        long total,
        OrderStatus orderStatus,
        PaymentStatus paymentStatus,
        PaymentMethod paymentMethod,
        Instant createdAt
) {
}
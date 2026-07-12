package com.cona.pos.dto.request;

import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * {@code items} không @NotEmpty ở đây — giỏ hàng rỗng có mã lỗi riêng
 * (EMPTY_CART, 422) theo mục 8.3 API_SPEC.md, kiểm tra thủ công ở Service
 * thay vì để @Valid trả lỗi VALIDATION_ERROR chung chung.
 * {@code orderStatus}/{@code paymentStatus} KHÔNG có ở đây — server tự set.
 */
public record CreateOrderRequest(
        String customerName,
        @NotBlank String table,
        @NotNull OrderType orderType,
        @Valid List<OrderItemRequest> items,
        long total,
        @NotNull PaymentMethod paymentMethod
) {
}
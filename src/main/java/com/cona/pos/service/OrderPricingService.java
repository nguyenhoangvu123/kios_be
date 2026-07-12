package com.cona.pos.service;

import com.cona.pos.entity.OrderItem;

import java.util.List;

/**
 * Tách riêng khỏi {@link OrderService} theo Single Responsibility trong
 * CLAUDE.md: OrderService lo nghiệp vụ đơn hàng, OrderPricingService chỉ lo
 * tính/đối chiếu tiền.
 */
public interface OrderPricingService {

    /** Tính lại total từ items + vatRate hiện tại của quán (Settings). */
    long calculateTotal(List<OrderItem> items);

    /**
     * Đối chiếu total client gửi với total server tự tính — mục 8.3
     * API_SPEC.md. Ném ValidationException nếu lệch quá ngưỡng cho phép.
     */
    void validateTotal(List<OrderItem> items, long clientTotal);
}
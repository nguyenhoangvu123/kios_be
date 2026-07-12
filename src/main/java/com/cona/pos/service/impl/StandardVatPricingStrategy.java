package com.cona.pos.service.impl;

import com.cona.pos.entity.OrderItem;
import com.cona.pos.service.PricingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Cách tính mặc định hiện tại: tổng tiền = tạm tính (subtotal) + VAT trên
 * subtotal, làm tròn đến đơn vị đồng — khớp hành vi client hiện tại.
 */
@Component
public class StandardVatPricingStrategy implements PricingStrategy {

    @Override
    public long calculateTotal(List<OrderItem> items, int vatRatePercent) {
        long subtotal = items.stream()
                .mapToLong(item -> item.getPrice() * item.getQuantity())
                .sum();
        long vat = Math.round(subtotal * vatRatePercent / 100.0);
        return subtotal + vat;
    }
}
package com.cona.pos.service;

import com.cona.pos.entity.OrderItem;

import java.util.List;

/**
 * Strategy tính tổng tiền từ danh sách món + % VAT — theo Open/Closed trong
 * CLAUDE.md: thêm cách tính mới (khuyến mãi, giảm giá...) bằng cách thêm 1
 * implementation mới, không sửa {@link com.cona.pos.service.impl.OrderPricingServiceImpl}.
 */
public interface PricingStrategy {

    long calculateTotal(List<OrderItem> items, int vatRatePercent);
}
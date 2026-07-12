package com.cona.pos.service.impl;

import com.cona.pos.entity.OrderItem;
import com.cona.pos.entity.StoreSettings;
import com.cona.pos.exception.NotFoundException;
import com.cona.pos.exception.ValidationException;
import com.cona.pos.repository.StoreSettingsRepository;
import com.cona.pos.service.OrderPricingService;
import com.cona.pos.service.PricingStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderPricingServiceImpl implements OrderPricingService {

    private static final Long SETTINGS_ID = 1L;

    private final StoreSettingsRepository storeSettingsRepository;
    private final PricingStrategy pricingStrategy;

    @Value("${app.order.total-tolerance}")
    private long totalTolerance;

    @Override
    public long calculateTotal(List<OrderItem> items) {
        StoreSettings settings = storeSettingsRepository.findById(SETTINGS_ID)
                .orElseThrow(() -> new NotFoundException("Chưa cấu hình cửa hàng"));
        return pricingStrategy.calculateTotal(items, settings.getVatRate());
    }

    @Override
    public void validateTotal(List<OrderItem> items, long clientTotal) {
        long expectedTotal = calculateTotal(items);
        if (Math.abs(expectedTotal - clientTotal) > totalTolerance) {
            throw new ValidationException("TOTAL_MISMATCH", "Tổng tiền không khớp với giỏ hàng, vui lòng thử lại");
        }
    }
}
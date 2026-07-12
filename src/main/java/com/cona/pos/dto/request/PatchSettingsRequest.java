package com.cona.pos.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Partial update — mọi field có thể null (không gửi lên nghĩa là giữ nguyên).
 * @Min/@Max của Bean Validation coi null là hợp lệ nên chỉ áp dụng khi client
 * thực sự gửi vatRate.
 */
public record PatchSettingsRequest(
        @Min(value = 0, message = "vatRate phải trong khoảng 0-100")
        @Max(value = 100, message = "vatRate phải trong khoảng 0-100")
        Integer vatRate,
        String storeName,
        String storeTagline,
        String storeAddress,
        String storeTaxCode,
        String storePhone
) {
}
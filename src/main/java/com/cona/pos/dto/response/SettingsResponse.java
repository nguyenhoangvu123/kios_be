package com.cona.pos.dto.response;

public record SettingsResponse(
        int vatRate,
        String storeName,
        String storeTagline,
        String storeAddress,
        String storeTaxCode,
        String storePhone
) {
}
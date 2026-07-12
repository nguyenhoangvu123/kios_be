package com.cona.pos.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Loại đơn hàng — API_SPEC.md mục 1.3 yêu cầu giữ nguyên chuỗi tiếng Việt
 * ("Tại bàn" | "Mang về" | "Giao đi"), không mã hoá thành enum tiếng Anh.
 */
public enum OrderType {
    DINE_IN("Tại bàn"),
    TAKE_AWAY("Mang về"),
    DELIVERY("Giao đi");

    private final String value;

    OrderType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static OrderType fromValue(String value) {
        for (OrderType type : values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid orderType: " + value);
    }
}
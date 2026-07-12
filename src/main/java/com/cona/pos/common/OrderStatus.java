package com.cona.pos.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Trạng thái xử lý đơn hàng — xem mục 1.3 API_SPEC.md.
 */
public enum OrderStatus {
    PENDING("pending"),
    RECEIVED("received"),
    PREPARING("preparing"),
    COMPLETED("completed"),
    CANCELED("canceled");

    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static OrderStatus fromValue(String value) {
        for (OrderStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid orderStatus: " + value);
    }
}
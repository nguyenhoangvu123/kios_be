package com.cona.pos.dto.response;

public record OrderItemResponse(String id, String name, long price, int quantity, String note) {
}
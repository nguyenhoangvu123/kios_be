package com.cona.pos.dto.response;

public record ProductResponse(String id, String name, long price, String category, String image) {
}
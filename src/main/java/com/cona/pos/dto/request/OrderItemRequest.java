package com.cona.pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderItemRequest(
        @NotBlank String id,
        @NotBlank String name,
        @Positive long price,
        @Positive int quantity,
        String note
) {
}
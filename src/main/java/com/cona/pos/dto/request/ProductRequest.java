package com.cona.pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ProductRequest(
        @NotBlank(message = "Nhập tên món và giá hợp lệ") String name,
        @Positive(message = "Nhập tên món và giá hợp lệ") long price,
        @NotBlank(message = "Nhập tên món và giá hợp lệ") String category,
        String image
) {
}
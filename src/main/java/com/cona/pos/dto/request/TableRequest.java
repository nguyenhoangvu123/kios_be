package com.cona.pos.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TableRequest(@NotBlank(message = "Nhập tên bàn hợp lệ") String name) {
}
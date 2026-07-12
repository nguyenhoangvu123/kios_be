package com.cona.pos.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(@NotBlank(message = "Nhập tên danh mục hợp lệ") String label, String icon, String fg, String bg) {
}
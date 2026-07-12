package com.cona.pos.dto.request;

/**
 * Không dùng @NotBlank + @Valid ở đây: mục 3.1 API_SPEC.md yêu cầu lỗi thiếu
 * field trả 400/MISSING_FIELDS, khác với format 422/VALIDATION_ERROR mà
 * @Valid mặc định trả — AuthServiceImpl tự kiểm tra field rỗng.
 */
public record LoginRequest(String username, String password) {
}
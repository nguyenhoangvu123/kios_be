package com.cona.pos.common;

/**
 * Payload lỗi chuẩn theo mục 1.2 API_SPEC.md: {"error": {"code", "message"}}.
 */
public record ApiError(String code, String message) {
}
package com.cona.pos.dto.response;

import com.cona.pos.common.ApiError;

/**
 * Envelope lỗi duy nhất toàn hệ thống — mục 1.2 API_SPEC.md.
 * {@code {"error": {"code": "...", "message": "..."}}}
 */
public record ApiErrorResponse(ApiError error) {

    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(new ApiError(code, message));
    }
}
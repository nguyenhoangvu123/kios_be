package com.cona.pos.exception;

import org.springframework.http.HttpStatus;

/**
 * Lỗi 400 với mã lỗi tuỳ theo ngữ cảnh (vd: MISSING_FIELDS ở POST /auth/login) —
 * khác với {@link ValidationException} (luôn 422).
 */
public class BadRequestException extends RuntimeException implements ApiException {

    private final String code;

    public BadRequestException(String code, String message) {
        super(message);
        this.code = code;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
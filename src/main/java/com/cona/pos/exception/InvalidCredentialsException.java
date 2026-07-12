package com.cona.pos.exception;

import org.springframework.http.HttpStatus;

/**
 * Ném khi sai username/password ở POST /auth/login (mục 3.1 API_SPEC.md).
 */
public class InvalidCredentialsException extends RuntimeException implements ApiException {

    private static final String CODE = "INVALID_CREDENTIALS";

    public InvalidCredentialsException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.UNAUTHORIZED;
    }
}
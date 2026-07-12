package com.cona.pos.exception;

import org.springframework.http.HttpStatus;

/**
 * Ném khi truy vấn theo id/key không tìm thấy bản ghi (vd: GET/PATCH/DELETE theo :id).
 */
public class NotFoundException extends RuntimeException implements ApiException {

    private static final String CODE = "NOT_FOUND";

    public NotFoundException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
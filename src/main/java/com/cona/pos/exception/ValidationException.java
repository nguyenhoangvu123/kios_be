package com.cona.pos.exception;

import org.springframework.http.HttpStatus;

/**
 * Ném khi input hợp lệ theo bean validation nhưng vi phạm ràng buộc nghiệp vụ
 * (vd: category không tồn tại, giỏ hàng rỗng...). Mỗi tình huống trong
 * API_SPEC.md có 1 mã lỗi riêng (VALIDATION_ERROR, EMPTY_CART, MISSING_FIELDS...)
 * nên code được truyền vào theo từng nơi gọi, không cố định.
 */
public class ValidationException extends RuntimeException implements ApiException {

    private final String code;

    public ValidationException(String code, String message) {
        super(message);
        this.code = code;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }
}
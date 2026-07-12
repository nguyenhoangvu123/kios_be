package com.cona.pos.exception;

import org.springframework.http.HttpStatus;

/**
 * Hợp đồng chung cho mọi exception nghiệp vụ — GlobalExceptionHandler dựa vào
 * {@link #getCode()} + {@link #getHttpStatus()} để dựng response lỗi chuẩn
 * (mục 1.2 API_SPEC.md), không cần biết chi tiết từng loại exception cụ thể.
 */
public interface ApiException {

    String getCode();

    HttpStatus getHttpStatus();

    String getMessage();
}
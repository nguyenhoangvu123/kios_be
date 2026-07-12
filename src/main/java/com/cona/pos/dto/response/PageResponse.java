package com.cona.pos.dto.response;

import java.util.List;

/**
 * Wrapper phân trang dùng chung cho mọi endpoint danh sách cần phân trang
 * (hiện tại: {@code GET /orders}). {@code page} đánh số từ 1 (không phải 0
 * như quy ước nội bộ của Spring Data) để khớp trực tiếp với số trang hiển thị
 * trên UI, tránh phải trừ 1 ở phía frontend.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}

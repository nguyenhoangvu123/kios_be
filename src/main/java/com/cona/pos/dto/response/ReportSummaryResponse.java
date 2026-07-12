package com.cona.pos.dto.response;

import java.util.List;

/**
 * {@code period}/{@code from}/{@code to} echo lại tham số đã áp dụng (kể cả
 * khi dùng giá trị mặc định) — mục 9.2 API_SPEC.md. {@code chart} giữ nguyên
 * tên field {@code label}/{@code revenue} để khớp code vẽ SVG có sẵn ở
 * frontend ({@code ReportPage.jsx}).
 */
public record ReportSummaryResponse(
        String period,
        String from,
        String to,
        long totalRevenue,
        int totalItems,
        int totalOrders,
        long avgOrder,
        List<ChartPointResponse> chart,
        List<BestSellerResponse> bestSellers
) {
}
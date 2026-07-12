package com.cona.pos.dto.response;

/**
 * Dùng cho field {@code user} trong LoginResponse (mục 3.1) và trực tiếp cho
 * GET /auth/me (mục 3.3) — cùng 1 schema {username, name, role}.
 */
public record UserSummaryResponse(String username, String name, String role) {
}
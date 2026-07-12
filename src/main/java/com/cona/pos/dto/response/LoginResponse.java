package com.cona.pos.dto.response;

import java.time.Instant;

public record LoginResponse(String token, Instant expiresAt, UserSummaryResponse user) {
}
package com.cona.pos.security;

import com.cona.pos.entity.RevokedToken;
import com.cona.pos.repository.RevokedTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Cho phép thu hồi JWT phía server (POST /auth/logout, mục 3.2 API_SPEC.md)
 * dù JWT vốn stateless — lưu SHA-256 hash của token đã đăng xuất, JwtAuthFilter
 * tra bảng này trước khi tin token còn hợp lệ.
 *
 * <p>{@code isRevoked} chạy trên MỌI request có Bearer token (JwtAuthFilter) nên
 * cache kết quả — {@code revoke} evict đúng token đó ngay lúc logout nên không có
 * độ trễ lan truyền (chạy 1 instance duy nhất, cache local là đủ).
 */
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtService jwtService;

    @CacheEvict(cacheNames = "revokedTokenCheck", key = "#token")
    public void revoke(String token) {
        Instant expiresAt = jwtService.extractExpiration(token);
        revokedTokenRepository.save(RevokedToken.builder().tokenHash(hash(token)).expiresAt(expiresAt).build());
    }

    @Cacheable(cacheNames = "revokedTokenCheck", key = "#token")
    public boolean isRevoked(String token) {
        return revokedTokenRepository.existsById(hash(token));
    }

    private String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
package com.cona.pos.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.cache.CacheManagerCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache in-memory (Caffeine) — chạy 1 instance duy nhất nên không cần
 * Redis/cache phân tán. Dùng cho 2 nhóm:
 * <ul>
 *   <li>Dữ liệu tĩnh ít đổi ("products"/"categories"/"tables"/"settings"):
 *   Service tự evict đúng lúc ghi (@CacheEvict/@CachePut) nên TTL ở đây chỉ là
 *   lưới an toàn, không phải cơ chế làm mới chính.</li>
 *   <li>"revokedTokenCheck" (JwtAuthFilter tra mỗi request): TokenBlacklistService
 *   tự evict đúng token vừa bị thu hồi lúc logout nên không có độ trễ lan
 *   truyền — TTL/maxSize ở đây cũng chỉ để cache không phình vô hạn.</li>
 * </ul>
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManagerCustomizer<CaffeineCacheManager> caffeineCacheManagerCustomizer() {
        return cacheManager -> cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .maximumSize(1_000)
                        .expireAfterWrite(10, TimeUnit.MINUTES)
        );
    }
}

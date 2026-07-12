package com.cona.pos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.time.Instant;

/**
 * Danh sách token đã bị thu hồi qua POST /auth/logout (mục 3.2 API_SPEC.md).
 * Lưu SHA-256 hash của token (không lưu token gốc) — {@code expiresAt} khớp
 * hạn JWT gốc, dùng để dọn dẹp bản ghi hết hạn.
 *
 * <p>Implement {@link Persistable} vì {@code tokenHash} gán tay (không
 * {@code @GeneratedValue}) — nếu không, Spring Data JPA gọi {@code merge()}
 * thay vì {@code persist()} khi tạo mới (coi id khác null là "đã tồn tại").
 */
@Entity
@Table(name = "revoked_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevokedToken implements Persistable<String> {

    @Id
    @Column(name = "token_hash")
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public String getId() {
        return tokenHash;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostPersist
    @PostLoad
    void markNotNew() {
        isNew = false;
    }
}
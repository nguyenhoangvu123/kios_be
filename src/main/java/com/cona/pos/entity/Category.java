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

/**
 * Định danh của danh mục là {@code key} (không phải {@code id}) — xem lưu ý
 * field naming ở mục 5 API_SPEC.md, Product.category trỏ tới field này.
 *
 * <p>Implement {@link Persistable} vì {@code key} gán tay (không
 * {@code @GeneratedValue}) — nếu không, Spring Data JPA gọi {@code merge()}
 * thay vì {@code persist()} khi tạo mới (coi key khác null là "đã tồn tại").
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category implements Persistable<String> {

    @Id
    @Column(name = "key")
    private String key;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String icon;

    @Column(nullable = false)
    private String fg;

    @Column(nullable = false)
    private String bg;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public String getId() {
        return key;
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
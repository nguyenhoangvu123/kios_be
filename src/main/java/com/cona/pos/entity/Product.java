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
 * {@code category} lưu thẳng {@link Category#getKey()} dạng chuỗi, KHÔNG phải
 * khoá ngoại ràng buộc — theo mục 5.3 API_SPEC.md, xoá danh mục không cascade
 * xoá/chặn sản phẩm, món cũ vẫn giữ nguyên category key dù không còn tồn tại.
 *
 * <p>Implement {@link Persistable} vì {@code id} gán tay (không
 * {@code @GeneratedValue}) — nếu không, Spring Data JPA gọi {@code merge()}
 * thay vì {@code persist()} khi tạo mới (coi id khác null là "đã tồn tại").
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product implements Persistable<String> {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private long price;

    @Column(nullable = false)
    private String category;

    private String image;

    @Transient
    @Builder.Default
    private boolean isNew = true;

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
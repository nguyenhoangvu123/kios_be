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
 * Tên "TableEntity" (thay vì "Table") vì {@code Table} trùng tên annotation JPA
 * — theo naming convention trong CLAUDE.md.
 *
 * <p>Implement {@link Persistable} vì {@code id} gán tay (không
 * {@code @GeneratedValue}) — nếu không, Spring Data JPA gọi {@code merge()}
 * thay vì {@code persist()} khi tạo mới (coi id khác null là "đã tồn tại").
 */
@Entity
@Table(name = "tables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableEntity implements Persistable<String> {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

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
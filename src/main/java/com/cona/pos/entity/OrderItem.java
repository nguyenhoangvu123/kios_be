package com.cona.pos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dòng món trong 1 đơn — lưu snapshot {@code name}/{@code price} tại thời điểm
 * đặt, KHÔNG có khoá ngoại sang {@link Product} (mục 1.4 API_SPEC.md +
 * "Database & migration" trong CLAUDE.md): giá/tên món cũ không đổi dù
 * Product gốc bị sửa hoặc xoá sau này.
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Vị trí món trong đơn — set tường minh ở OrderServiceImpl khi tạo đơn.
     * KHÔNG dùng {@code @OrderColumn} trên Order.items: kết hợp với
     * {@code @OneToMany(mappedBy=...)} hai chiều, Hibernate không set đúng
     * index lúc INSERT (cột bị NULL) — hạn chế đã biết của Hibernate.
     */
    @Column(name = "item_index", nullable = false)
    private int itemIndex;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private long price;

    @Column(nullable = false)
    private int quantity;

    @Column(columnDefinition = "text")
    private String note;
}
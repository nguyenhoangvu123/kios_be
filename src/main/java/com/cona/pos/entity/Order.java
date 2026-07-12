package com.cona.pos.entity;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.PaymentStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code table}/{@code orderType} lưu bản chụp tại thời điểm đặt (mục 1.4
 * API_SPEC.md), không tham chiếu khoá ngoại tới TableEntity/Category.
 *
 * <p>Implement {@link Persistable} vì {@code id} được gán tay (không
 * {@code @GeneratedValue}) — nếu không, Spring Data JPA coi mọi entity có id
 * khác null là "đã tồn tại" và gọi {@code merge()} thay vì {@code persist()}
 * lúc tạo mới.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order implements Persistable<String> {

    @Id
    private String id;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "table_name", nullable = false)
    private String table;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false)
    private OrderType orderType;

    // EAGER: mọi endpoint trả Order đều cần items đầy đủ (không có view nào chỉ
    // cần Order trần) — dùng LAZY sẽ ném LazyInitializationException vì
    // open-in-view=false đóng session trước khi Controller/Mapper serialize.
    // Fetch(SUBSELECT): EAGER mặc định lấy items bằng 1 SELECT phụ MỖI Order (N+1)
    // khi load danh sách — SUBSELECT gộp lại thành đúng 1 SELECT phụ duy nhất cho
    // cả danh sách (WHERE order_id IN (subquery)), quan trọng nhất ở ReportService
    // (load hàng nghìn đơn cùng lúc, không phân trang).
    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("itemIndex ASC")
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false)
    private long total;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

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
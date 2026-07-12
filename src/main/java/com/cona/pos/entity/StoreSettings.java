package com.cona.pos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Chỉ có duy nhất 1 bản ghi cho toàn quán — mục 7 API_SPEC.md. Migration seed
 * sẵn 1 row với id cố định = 1L, service không bao giờ insert thêm row khác.
 */
@Entity
@Table(name = "store_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoreSettings {

    @Id
    private Long id;

    @Column(name = "vat_rate", nullable = false)
    private int vatRate;

    @Column(name = "store_name", nullable = false)
    private String storeName;

    @Column(name = "store_tagline")
    private String storeTagline;

    @Column(name = "store_address")
    private String storeAddress;

    @Column(name = "store_tax_code")
    private String storeTaxCode;

    @Column(name = "store_phone")
    private String storePhone;
}
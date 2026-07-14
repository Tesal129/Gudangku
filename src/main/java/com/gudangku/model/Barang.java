package com.gudangku.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "barang")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Barang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Kode barang tidak boleh kosong")
    @Column(unique = true, nullable = false, length = 50)
    private String kode;

    @NotBlank(message = "Nama barang tidak boleh kosong")
    @Column(nullable = false)
    private String nama;

    @Column(columnDefinition = "TEXT")
    private String deskripsi;

    // FIX: Menggunakan EAGER agar data kategori langsung diangkut dan terbaca oleh Thymeleaf di Modal
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "kategori_id")
    private Kategori kategori;

    @NotNull(message = "Harga tidak boleh kosong")
    @DecimalMin(value = "0.0", message = "Harga tidak boleh negatif")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal harga;

    @NotNull(message = "Stok tidak boleh kosong")
    @Min(value = 0, message = "Stok tidak boleh negatif")
    @Column(nullable = false)
    private Integer stok = 0;

    @Column(name = "stok_minimum")
    private Integer stokMinimum = 0;

    private String satuan;

    private String lokasi;

    @Column(name = "gambar_url")
    private String gambarUrl;

    @Column(nullable = false)
    private boolean aktif = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isStokRendah() {
        return stok <= stokMinimum;
    }
}
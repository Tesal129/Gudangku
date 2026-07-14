package com.gudangku.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "transaksi_stok")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransaksiStok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "barang_id", nullable = false)
    private Barang barang;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JenisTransaksi jenis;

    @NotNull(message = "Jumlah tidak boleh kosong")
    @Min(value = 1, message = "Jumlah minimal 1")
    @Column(nullable = false)
    private Integer jumlah;

    @Column(name = "stok_sebelum")
    private Integer stokSebelum;

    @Column(name = "stok_sesudah")
    private Integer stokSesudah;

    @Column(columnDefinition = "TEXT")
    private String keterangan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "referensi_nomor")
    private String referensiNomor;

    @Column(name = "tanggal_transaksi")
    private LocalDateTime tanggalTransaksi;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (tanggalTransaksi == null) {
            tanggalTransaksi = LocalDateTime.now();
        }
    }

    public enum JenisTransaksi {
        MASUK("Stok Masuk"),
        KELUAR("Stok Keluar"),
        PENYESUAIAN("Penyesuaian");

        private final String label;

        JenisTransaksi(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }
}

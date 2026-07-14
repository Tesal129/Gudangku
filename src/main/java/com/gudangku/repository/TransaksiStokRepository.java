package com.gudangku.repository;

import com.gudangku.model.Barang;
import com.gudangku.model.TransaksiStok;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransaksiStokRepository extends JpaRepository<TransaksiStok, Long> {

    Page<TransaksiStok> findByOrderByCreatedAtDesc(Pageable pageable);

    List<TransaksiStok> findByBarangOrderByCreatedAtDesc(Barang barang);

    @Query("SELECT t FROM TransaksiStok t WHERE t.tanggalTransaksi BETWEEN :start AND :end ORDER BY t.tanggalTransaksi DESC")
    List<TransaksiStok> findByTanggalRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT t FROM TransaksiStok t WHERE t.jenis = :jenis AND t.tanggalTransaksi BETWEEN :start AND :end")
    List<TransaksiStok> findByJenisAndTanggalRange(
            @Param("jenis") TransaksiStok.JenisTransaksi jenis,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // ❌ findByTanggalBetween dihapus — tidak ada field 'tanggal' di model
    // ❌ findAllByOrderByTanggalDesc dihapus — tidak ada field 'tanggal' di model

    long countByJenis(TransaksiStok.JenisTransaksi jenis);

    @Query("SELECT COUNT(t) FROM TransaksiStok t WHERE t.createdAt >= :startOfDay")
    long countTransaksiHariIni(@Param("startOfDay") LocalDateTime startOfDay);
}
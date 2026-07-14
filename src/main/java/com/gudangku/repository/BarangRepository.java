package com.gudangku.repository;

import com.gudangku.model.Barang;
import com.gudangku.model.Kategori;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BarangRepository extends JpaRepository<Barang, Long> {
    Optional<Barang> findByKode(String kode);
    boolean existsByKode(String kode);

    Page<Barang> findByAktifTrue(Pageable pageable);

    @Query("SELECT b FROM Barang b WHERE b.aktif = true AND " +
           "(LOWER(b.nama) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.kode) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Barang> searchBarang(@Param("keyword") String keyword, Pageable pageable);

    List<Barang> findByKategoriAndAktifTrue(Kategori kategori);

    @Query("SELECT b FROM Barang b WHERE b.aktif = true AND b.stok <= b.stokMinimum")
    List<Barang> findBarangStokRendah();
    long countByStokLessThanEqual(int stok);

    long countByAktifTrue();

    @Query("SELECT SUM(b.stok) FROM Barang b WHERE b.aktif = true")
    Long sumTotalStok();
}

package com.gudangku.service;

import com.gudangku.model.Barang;
import com.gudangku.model.TransaksiStok;
import com.gudangku.model.User;
import com.gudangku.repository.BarangRepository;
import com.gudangku.repository.TransaksiStokRepository;
import com.gudangku.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BarangService {

    private final BarangRepository barangRepository;
    private final TransaksiStokRepository transaksiStokRepository;
    private final UserRepository userRepository;

    public Page<Barang> findAll(Pageable pageable) {
        return barangRepository.findByAktifTrue(pageable);
    }

    public Page<Barang> search(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return barangRepository.findByAktifTrue(pageable);
        }
        return barangRepository.searchBarang(keyword, pageable);
    }

    public Optional<Barang> findById(Long id) {
        return barangRepository.findById(id);
    }

    public Optional<Barang> findByKode(String kode) {
        return barangRepository.findByKode(kode);
    }

    @Transactional
    public Barang simpan(Barang barang) {
        return barangRepository.save(barang);
    }

    @Transactional
    public void hapus(Long id) {
        barangRepository.findById(id).ifPresent(barang -> {
            barang.setAktif(false);
            barangRepository.save(barang);
        });
    }

    @Transactional
    public TransaksiStok tambahStok(Long barangId, int jumlah, String keterangan) {
        Barang barang = barangRepository.findById(barangId)
            .orElseThrow(() -> new RuntimeException("Barang tidak ditemukan"));

        int stokSebelum = barang.getStok();
        barang.setStok(stokSebelum + jumlah);
        barangRepository.save(barang);

        return buatTransaksi(barang, TransaksiStok.JenisTransaksi.MASUK,
            jumlah, stokSebelum, barang.getStok(), keterangan);
    }

    @Transactional
    public TransaksiStok kurangiStok(Long barangId, int jumlah, String keterangan) {
        Barang barang = barangRepository.findById(barangId)
            .orElseThrow(() -> new RuntimeException("Barang tidak ditemukan"));

        if (barang.getStok() < jumlah) {
            throw new RuntimeException("Stok tidak mencukupi. Stok saat ini: " + barang.getStok());
        }

        int stokSebelum = barang.getStok();
        barang.setStok(stokSebelum - jumlah);
        barangRepository.save(barang);

        return buatTransaksi(barang, TransaksiStok.JenisTransaksi.KELUAR,
            jumlah, stokSebelum, barang.getStok(), keterangan);
    }

    private TransaksiStok buatTransaksi(Barang barang, TransaksiStok.JenisTransaksi jenis,
                                         int jumlah, int stokSebelum, int stokSesudah,
                                         String keterangan) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        TransaksiStok transaksi = new TransaksiStok();
        transaksi.setBarang(barang);
        transaksi.setJenis(jenis);
        transaksi.setJumlah(jumlah);
        transaksi.setStokSebelum(stokSebelum);
        transaksi.setStokSesudah(stokSesudah);
        transaksi.setKeterangan(keterangan);
        transaksi.setUser(user);

        return transaksiStokRepository.save(transaksi);
    }

    public List<Barang> findBarangStokRendah() {
        return barangRepository.findBarangStokRendah();
    }

    public long countBarang() {
        return barangRepository.countByAktifTrue();
    }

    public Long sumTotalStok() {
        return barangRepository.sumTotalStok();
    }

    public boolean existsByKode(String kode) {
        return barangRepository.existsByKode(kode);
    }
}

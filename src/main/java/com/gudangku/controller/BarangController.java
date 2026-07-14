package com.gudangku.controller;

import com.gudangku.model.Barang;
import com.gudangku.repository.KategoriRepository;
import com.gudangku.service.BarangService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/barang")
@RequiredArgsConstructor
public class BarangController {

    private final BarangService barangService;
    private final KategoriRepository kategoriRepository;

    @GetMapping
    public String daftarBarang(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("nama").ascending());
        Page<Barang> barangPage = barangService.search(keyword, pageable);

        model.addAttribute("barangPage", barangPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", barangPage.getTotalPages());

        var kategoriList = kategoriRepository.findAll();
        System.out.println("Jumlah kategori: " + kategoriList.size());
        model.addAttribute("kategoriList", kategoriList);
        model.addAttribute("barang", new Barang());

        return "barang/daftar";
    }

    @GetMapping("/tambah")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String formTambah(Model model) {
        model.addAttribute("barang", new Barang());
        model.addAttribute("kategoriList", kategoriRepository.findAll());
        model.addAttribute("mode", "tambah");
        return "barang/form";
    }

    @PostMapping("/tambah")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String simpanBarang(@Valid @ModelAttribute Barang barang,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttr) {
        if (barang.getId() == null && barangService.existsByKode(barang.getKode())) {
            result.rejectValue("kode", "duplicate", "Kode barang sudah digunakan");
        }

        if (result.hasErrors()) {
            model.addAttribute("kategoriList", kategoriRepository.findAll());
            model.addAttribute("mode", "tambah");
            return "barang/form";
        }

        barangService.simpan(barang);
        redirectAttr.addFlashAttribute("sukses", "Barang berhasil disimpan!");
        return "redirect:/barang";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String formEdit(@PathVariable Long id, Model model, RedirectAttributes redirectAttr) {
        return barangService.findById(id).map(barang -> {
            model.addAttribute("barang", barang);
            model.addAttribute("kategoriList", kategoriRepository.findAll());
            model.addAttribute("mode", "edit");
            return "barang/form";
        }).orElseGet(() -> {
            redirectAttr.addFlashAttribute("error", "Barang tidak ditemukan!");
            return "redirect:/barang";
        });
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateBarang(@PathVariable Long id,
                                @Valid @ModelAttribute Barang barang,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttr) {
        if (result.hasErrors()) {
            model.addAttribute("kategoriList", kategoriRepository.findAll());
            model.addAttribute("mode", "edit");
            return "barang/form";
        }

        barang.setId(id);
        barangService.simpan(barang);
        redirectAttr.addFlashAttribute("sukses", "Barang berhasil diperbarui!");
        return "redirect:/barang";
    }

    @GetMapping("/detail/{id}")
    public String detailBarang(@PathVariable Long id, Model model, RedirectAttributes redirectAttr) {
        return barangService.findById(id).map(barang -> {
            model.addAttribute("barang", barang);
            return "barang/detail";
        }).orElseGet(() -> {
            redirectAttr.addFlashAttribute("error", "Barang tidak ditemukan!");
            return "redirect:/barang";
        });
    }

    @PostMapping("/hapus/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String hapusBarang(@PathVariable Long id, RedirectAttributes redirectAttr) {
        barangService.hapus(id);
        redirectAttr.addFlashAttribute("sukses", "Barang berhasil dihapus!");
        return "redirect:/barang";
    }

    @PostMapping("/stok/masuk/{id}")
    public String stokMasuk(@PathVariable Long id,
                             @RequestParam int jumlah,
                             @RequestParam String keterangan,
                             RedirectAttributes redirectAttr) {
        try {
            barangService.tambahStok(id, jumlah, keterangan);
            redirectAttr.addFlashAttribute("sukses", "Stok masuk berhasil dicatat!");
        } catch (Exception e) {
            redirectAttr.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/barang/detail/" + id;
    }

    @PostMapping("/stok/keluar/{id}")
    public String stokKeluar(@PathVariable Long id,
                              @RequestParam int jumlah,
                              @RequestParam String keterangan,
                              RedirectAttributes redirectAttr) {
        try {
            barangService.kurangiStok(id, jumlah, keterangan);
            redirectAttr.addFlashAttribute("sukses", "Stok keluar berhasil dicatat!");
        } catch (Exception e) {
            redirectAttr.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/barang/detail/" + id;
    }
}
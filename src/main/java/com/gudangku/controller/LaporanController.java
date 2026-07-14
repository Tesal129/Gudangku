package com.gudangku.controller;

import com.gudangku.model.TransaksiStok;
import com.gudangku.repository.BarangRepository;
import com.gudangku.repository.TransaksiStokRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/laporan")
@RequiredArgsConstructor
public class LaporanController {

    private final TransaksiStokRepository transaksiStokRepository;
    private final BarangRepository barangRepository;

    @GetMapping
    public String index(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai,
            Model model) {

        List<TransaksiStok> transaksi;

        if (dari != null && sampai != null) {
            transaksi = transaksiStokRepository.findByTanggalRange(
                    dari.atStartOfDay(), sampai.atTime(23, 59, 59));
        } else {
            transaksi = transaksiStokRepository
                    .findByOrderByCreatedAtDesc(Pageable.unpaged())
                    .getContent();
        }

        long totalMasuk = transaksiStokRepository
                .countByJenis(TransaksiStok.JenisTransaksi.MASUK);
        long totalKeluar = transaksiStokRepository
                .countByJenis(TransaksiStok.JenisTransaksi.KELUAR);

        model.addAttribute("transaksi", transaksi);
        model.addAttribute("totalBarang", barangRepository.countByAktifTrue());
        model.addAttribute("totalMasuk", totalMasuk);
        model.addAttribute("totalKeluar", totalKeluar);
        model.addAttribute("stokMenipis", barangRepository.findBarangStokRendah().size());
        model.addAttribute("dari", dari);
        model.addAttribute("sampai", sampai);

        return "laporan/index";
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dari,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate sampai)
            throws Exception {

        List<TransaksiStok> transaksi;

        if (dari != null && sampai != null) {
            transaksi = transaksiStokRepository.findByTanggalRange(
                    dari.atStartOfDay(), sampai.atTime(23, 59, 59));
        } else {
            transaksi = transaksiStokRepository
                    .findByOrderByCreatedAtDesc(Pageable.unpaged())
                    .getContent();
        }

        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Laporan Transaksi");

        // Style header
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(font);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        // Style data
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        // Style data angka
        CellStyle numberStyle = workbook.createCellStyle();
        numberStyle.cloneStyleFrom(dataStyle);
        numberStyle.setAlignment(HorizontalAlignment.CENTER);

        // Baris judul
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("LAPORAN TRANSAKSI STOK - GUDANGKU");
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 7));

        // Baris tanggal cetak
        Row dateRow = sheet.createRow(1);
        dateRow.createCell(0).setCellValue(
                "Dicetak: " + LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm")));
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, 7));

        if (dari != null && sampai != null) {
            Row rangeRow = sheet.createRow(2);
            rangeRow.createCell(0).setCellValue(
                    "Periode: " + dari + " s/d " + sampai);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(2, 2, 0, 7));
        }

        // Header kolom (baris ke-4)
        Row header = sheet.createRow(4);
        String[] cols = {"Tanggal", "Kode Barang", "Nama Barang", "Jenis Transaksi",
                         "Jumlah", "Stok Sebelum", "Stok Sesudah", "Keterangan"};
        for (int i = 0; i < cols.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(cols[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data rows
        int rowNum = 5;
        for (TransaksiStok t : transaksi) {
            Row row = sheet.createRow(rowNum++);

            Cell c0 = row.createCell(0);
            c0.setCellValue(t.getTanggalTransaksi() != null
                    ? t.getTanggalTransaksi().format(
                            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    : "-");
            c0.setCellStyle(dataStyle);

            Cell c1 = row.createCell(1);
            c1.setCellValue(t.getBarang() != null ? t.getBarang().getKode() : "-");
            c1.setCellStyle(dataStyle);

            Cell c2 = row.createCell(2);
            c2.setCellValue(t.getBarang() != null ? t.getBarang().getNama() : "-");
            c2.setCellStyle(dataStyle);

            Cell c3 = row.createCell(3);
            c3.setCellValue(t.getJenis() != null ? t.getJenis().getLabel() : "-");
            c3.setCellStyle(dataStyle);

            Cell c4 = row.createCell(4);
            c4.setCellValue(t.getJumlah() != null ? t.getJumlah() : 0);
            c4.setCellStyle(numberStyle);

            Cell c5 = row.createCell(5);
            c5.setCellValue(t.getStokSebelum() != null ? t.getStokSebelum() : 0);
            c5.setCellStyle(numberStyle);

            Cell c6 = row.createCell(6);
            c6.setCellValue(t.getStokSesudah() != null ? t.getStokSesudah() : 0);
            c6.setCellStyle(numberStyle);

            Cell c7 = row.createCell(7);
            c7.setCellValue(t.getKeterangan() != null ? t.getKeterangan() : "-");
            c7.setCellStyle(dataStyle);
        }

        // Baris total
        Row totalRow = sheet.createRow(rowNum + 1);
        CellStyle totalStyle = workbook.createCellStyle();
        Font totalFont = workbook.createFont();
        totalFont.setBold(true);
        totalStyle.setFont(totalFont);

        Cell totalLabel = totalRow.createCell(0);
        totalLabel.setCellValue("Total Transaksi: " + transaksi.size());
        totalLabel.setCellStyle(totalStyle);

        long totalMasuk = transaksi.stream()
                .filter(t -> t.getJenis() == TransaksiStok.JenisTransaksi.MASUK)
                .mapToLong(t -> t.getJumlah() != null ? t.getJumlah() : 0)
                .sum();
        long totalKeluar = transaksi.stream()
                .filter(t -> t.getJenis() == TransaksiStok.JenisTransaksi.KELUAR)
                .mapToLong(t -> t.getJumlah() != null ? t.getJumlah() : 0)
                .sum();

        Row summaryRow = sheet.createRow(rowNum + 2);
        summaryRow.createCell(0).setCellValue(
                "Total Masuk: " + totalMasuk + "  |  Total Keluar: " + totalKeluar);

        // Auto size kolom
        for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);

        // Output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        String filename = (dari != null && sampai != null)
                ? "laporan-" + dari + "-sd-" + sampai + ".xlsx"
                : "laporan-gudangku.xlsx";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(
                ContentDisposition.attachment().filename(filename).build());

        return ResponseEntity.ok().headers(headers).body(out.toByteArray());
    }
}
package com.gudangku.service;

import com.gudangku.model.TransaksiStok;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.*;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import com.itextpdf.layout.element.Table;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class LaporanService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DATETIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ── PDF ──────────────────────────────────────────────────────────
    public byte[] exportPdf(List<TransaksiStok> list, LocalDate mulai, LocalDate akhir) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        // Judul
        doc.add(new Paragraph("Laporan Transaksi Stok")
                .setBold().setFontSize(16).setTextAlignment(TextAlignment.CENTER));
        doc.add(new Paragraph("Periode: " + format(mulai) + " s/d " + format(akhir))
                .setFontSize(10).setTextAlignment(TextAlignment.CENTER));
        doc.add(new Paragraph(" ")); // spasi

        Table table = new Table(UnitValue.createPercentArray(new float[]{2, 4, 3, 2, 4, 5}))
                .setWidth(UnitValue.createPercentValue(100));

        // Header tabel
        String[] headers = {"Tanggal", "Barang", "Jenis", "Jumlah", "Keterangan", "User"};
        for (String h : headers) {
            table.addHeaderCell(
                    new Cell().add(new Paragraph(h).setBold())
                            .setBackgroundColor(ColorConstants.LIGHT_GRAY)
            );
        }

        // FIX: Bungkus semua data String ke dalam objek Paragraph -> Cell untuk iText 7
        for (TransaksiStok t : list) {
            String valTgl = t.getTanggalTransaksi() != null ? t.getTanggalTransaksi().format(FMT_DATETIME) : "-";
            String valBrg = t.getBarang() != null ? t.getBarang().getNama() : "-";
            String valJns = t.getJenis() != null ? t.getJenis().name() : "-";
            String valJml = String.valueOf(t.getJumlah());
            String valKet = t.getKeterangan() != null ? t.getKeterangan() : "-";
            String valUsr = t.getUser() != null ? t.getUser().getFullName() : "-";

            table.addCell(new Cell().add(new Paragraph(valTgl)));
            table.addCell(new Cell().add(new Paragraph(valBrg)));
            table.addCell(new Cell().add(new Paragraph(valJns)));
            table.addCell(new Cell().add(new Paragraph(valJml)));
            table.addCell(new Cell().add(new Paragraph(valKet)));
            table.addCell(new Cell().add(new Paragraph(valUsr)));
        }

        doc.add(table);

        // FIX: Tambahkan check `t != null` agar stream tidak kena NullPointerException
        long totalMasuk = list.stream()
                .filter(t -> t != null && t.getJenis() == TransaksiStok.JenisTransaksi.MASUK)
                .mapToLong(TransaksiStok::getJumlah).sum();
        long totalKeluar = list.stream()
                .filter(t -> t != null && t.getJenis() == TransaksiStok.JenisTransaksi.KELUAR)
                .mapToLong(TransaksiStok::getJumlah).sum();

        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Total Masuk  : " + totalMasuk).setBold());
        doc.add(new Paragraph("Total Keluar : " + totalKeluar).setBold());

        doc.close();
        return baos.toByteArray();
    }

    // ── EXCEL ─────────────────────────────────────────────────────────
    public byte[] exportExcel(List<TransaksiStok> list, LocalDate mulai, LocalDate akhir) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Transaksi Stok");

            // Style header
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Judul
            Row judulRow = sheet.createRow(0);
            org.apache.poi.ss.usermodel.Cell judulCell = judulRow.createCell(0);
            judulCell.setCellValue("Laporan Transaksi Stok - Periode: "
                    + format(mulai) + " s/d " + format(akhir));

            // Header kolom
            Row headerRow = sheet.createRow(2);
            String[] cols = {"Tanggal", "Nama Barang", "Jenis", "Jumlah", "Keterangan", "User"};
            for (int i = 0; i < cols.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data
            int rowNum = 3;
            for (TransaksiStok t : list) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(t.getTanggalTransaksi() != null
                        ? t.getTanggalTransaksi().format(FMT_DATETIME) : "-");
                row.createCell(1).setCellValue(t.getBarang() != null
                        ? t.getBarang().getNama() : "-");
                row.createCell(2).setCellValue(t.getJenis() != null
                        ? t.getJenis().name() : "-");
                row.createCell(3).setCellValue(t.getJumlah());
                row.createCell(4).setCellValue(t.getKeterangan() != null
                        ? t.getKeterangan() : "-");
                row.createCell(5).setCellValue(t.getUser() != null
                        ? t.getUser().getFullName() : "-");
            }

            // Auto-size semua kolom
            for (int i = 0; i < cols.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Ringkasan (juga diberi t != null check)
            rowNum++;
            long totalMasuk = list.stream()
                    .filter(t -> t != null && t.getJenis() == TransaksiStok.JenisTransaksi.MASUK)
                    .mapToLong(TransaksiStok::getJumlah).sum();
            long totalKeluar = list.stream()
                    .filter(t -> t != null && t.getJenis() == TransaksiStok.JenisTransaksi.KELUAR)
                    .mapToLong(TransaksiStok::getJumlah).sum();

            Row r1 = sheet.createRow(rowNum++);
            r1.createCell(0).setCellValue("Total Masuk");
            r1.createCell(1).setCellValue(totalMasuk);

            Row r2 = sheet.createRow(rowNum);
            r2.createCell(0).setCellValue("Total Keluar");
            r2.createCell(1).setCellValue(totalKeluar);

            wb.write(baos);
        }
        return baos.toByteArray();
    }

    private String format(LocalDate date) {
        return date != null ? date.format(FMT) : "-";
    }
}
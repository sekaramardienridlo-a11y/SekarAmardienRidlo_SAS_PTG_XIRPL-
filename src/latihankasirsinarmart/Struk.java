package latihankasirsinarmart; // Sesuaikan dengan nama package kamu

import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;

public class Struk {
    private Transaksi transaksi;
    private boolean sudahDicetak;

    public Struk(Transaksi transaksi) {
        this.transaksi = transaksi;
        this.sudahDicetak = false;
    }

    private String formatRupiah(double angka) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", simbol);
        return df.format(angka);
    }

    // Membuat teks pratinjau struk sesuai format contoh soal
    public String buatTeksStruk() {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        sb.append("        TOKO SINAR MART\n");
        sb.append("   Jl. Mawar No. 12, Kota Contoh\n");
        sb.append("----------------------------------\n");
        sb.append(String.format("No   : %s\n", transaksi.getNomorTransaksi()));
        sb.append(String.format("Tgl  : %s\n", transaksi.getWaktuTransaksi().format(fmt)));
        sb.append(String.format("Kasir: %s\n", transaksi.getNamaKasir()));
        sb.append("----------------------------------\n");

        for (DetailTransaksi item : transaksi.getDaftarItem()) {
            String nama = item.getBarang().getNama();
            if (nama.length() > 14) nama = nama.substring(0, 14);
            sb.append(String.format("%-14s %2d x %7s %7s\n",
                    nama,
                    item.getJumlah(),
                    formatRupiah(item.getHargaSatuan()),
                    formatRupiah(item.getSubTotalItem())));
        }

        sb.append("----------------------------------\n");
        sb.append(String.format("%-20s %13s\n", "Subtotal", formatRupiah(transaksi.hitungSubtotal())));
        
        double diskon = transaksi.hitungDiskon();
        String teksDiskon = (diskon > 0) ? "-" + formatRupiah(diskon) : "0";
        sb.append(String.format("%-20s %13s\n", "Diskon 5%", teksDiskon));
        sb.append(String.format("%-20s %13s\n", "TOTAL", formatRupiah(transaksi.hitungTotal())));

        if (transaksi.getPembayaran() != null) {
            Pembayaran p = transaksi.getPembayaran();
            sb.append(String.format("%-20s %13s\n", p.getMetode(), formatRupiah(p.getNominalBayar())));
            sb.append(String.format("%-20s %13s\n", "Kembali", formatRupiah(p.hitungKembalian())));
        }

        sb.append("----------------------------------\n");
        sb.append("  Terima kasih, selamat belanja\n");
        return sb.toString();
    }

    // Simpan struk ke file .txt (hanya 1 kali cetak agar tidak ganda - Tugas 4a)
    public String simpanKeTxt() {
        if (sudahDicetak) {
            return "Info: Struk untuk " + transaksi.getNomorTransaksi() + " sudah pernah dicetak (mencegah cetak ganda).";
        }
        String namaFile = "Struk_" + transaksi.getNomorTransaksi() + ".txt";
        try (FileWriter writer = new FileWriter(namaFile)) {
            writer.write(buatTeksStruk());
            sudahDicetak = true;
            return "Berhasil disimpan ke " + namaFile;
        } catch (IOException e) {
            return "Gagal menyimpan struk: " + e.getMessage();
        }
    }
}
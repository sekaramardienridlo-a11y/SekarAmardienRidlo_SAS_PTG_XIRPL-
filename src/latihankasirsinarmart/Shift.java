package latihankasirsinarmart; // Sesuaikan dengan nama package kamu

import java.util.ArrayList;
import java.util.List;

public class Shift {
    private String namaKasir;
    private double modalAwal;
    private double uangFisik;
    private double selisih;
    private boolean terbuka;
    private List<Transaksi> daftarTransaksi;

    public Shift(String namaKasir, double modalAwal) {
        this.namaKasir = namaKasir;
        this.modalAwal = modalAwal;
        this.terbuka = true;
        this.daftarTransaksi = new ArrayList<>();
    }

    // Validasi Aturan Bisnis #9: Satu kasir hanya boleh punya 1 shift terbuka
    public static String cekBolehBukaShift(Shift shiftAktif, String kasirBaru) {
        if (shiftAktif != null && shiftAktif.isTerbuka()) {
            if (shiftAktif.getNamaKasir().equalsIgnoreCase(kasirBaru.trim())) {
                return "Ditolak: Kasir " + kasirBaru + " masih memiliki shift yang terbuka!";
            }
            return "Ditolak: Tutup dulu shift kasir sebelumnya (" + shiftAktif.getNamaKasir() + ")!";
        }
        return "Boleh";
    }

    public void catatTransaksi(Transaksi trx) {
        if (terbuka && trx.isSudahLunas()) {
            daftarTransaksi.add(trx);
        }
    }

    public double getTotalPenjualanTunai() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (t.getPembayaran() instanceof Tunai) {
                total += t.hitungTotal();
            }
        }
        return total;
    }

    public double getTotalPenjualanNonTunai() {
        double total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (t.getPembayaran() instanceof NonTunai) {
                total += t.hitungTotal();
            }
        }
        return total;
    }

    public double getUangSeharusnya() {
        return modalAwal + getTotalPenjualanTunai();
    }

    // Proses P6: Tutup shift & kunci data agar tidak bisa diubah
    public String tutupShift(double uangFisikDiLaci) {
        if (!terbuka) {
            return "Ditolak: Shift ini sudah ditutup dan terkunci!";
        }
        this.uangFisik = uangFisikDiLaci;
        this.selisih = uangFisikDiLaci - getUangSeharusnya();
        this.terbuka = false;
        return "Berhasil";
    }

    public String getNamaKasir() { return namaKasir; }
    public double getModalAwal() { return modalAwal; }
    public double getUangFisik() { return uangFisik; }
    public double getSelisih() { return selisih; }
    public boolean isTerbuka() { return terbuka; }
    public List<Transaksi> getDaftarTransaksi() { return daftarTransaksi; }
}
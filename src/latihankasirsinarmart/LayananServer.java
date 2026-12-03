package latihankasirsinarmart; // Sesuaikan dengan nama package kamu

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LayananServer {
    private boolean online;
    private boolean simulasiResponsHilang;
    private Set<String> kunciUnikDiterima;
    private List<Transaksi> dataServer;

    public LayananServer() {
        this.online = true;
        this.simulasiResponsHilang = false;
        this.kunciUnikDiterima = new HashSet<>();
        this.dataServer = new ArrayList<>();
    }

    // Menerima kiriman dari AntreanKirim
    public String terimaTransaksi(Transaksi trx) {
        if (!online) {
            return "GAGAL_OFFLINE";
        }

        // Cek apakah kunci unik transaksi sudah pernah masuk sebelumnya (Tugas 4b)
        if (kunciUnikDiterima.contains(trx.getIdUnik())) {
            return "DUPLIKAT_DIABAIKAN";
        }

        // Simpan transaksi baru ke server
        kunciUnikDiterima.add(trx.getIdUnik());
        dataServer.add(trx);

        // Simulasi kejadian Bukti 1: Data masuk server, tapi jaringan putus sebelum respons sampai ke kasir
        if (simulasiResponsHilang) {
            this.online = false; // Koneksi langsung terputus setelah data masuk
            this.simulasiResponsHilang = false;
            return "RESPONS_HILANG";
        }

        return "TERKIRIM_SUKSES";
    }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    
    public boolean isSimulasiResponsHilang() { return simulasiResponsHilang; }
    public void setSimulasiResponsHilang(boolean simulasiResponsHilang) {
        this.simulasiResponsHilang = simulasiResponsHilang;
    }

    public List<Transaksi> getDataServer() { return dataServer; }
}
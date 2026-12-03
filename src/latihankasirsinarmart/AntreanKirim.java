package latihankasirsinarmart; // Sesuaikan dengan nama package kamu

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AntreanKirim {
    private List<Transaksi> riwayatLokal;
    private final String namaFileJson = "antrean_transaksi.json";

    public AntreanKirim() {
        this.riwayatLokal = new ArrayList<>();
    }

    // Simpan transaksi ke penyimpanan lokal (JSON) dan antrean
    public void tambahKeAntrean(Transaksi trx) {
        trx.setStatusKirim("Menunggu kirim");
        riwayatLokal.add(trx);
        simpanKeFileJson();
    }

    // Mengirim semua transaksi berstatus "Menunggu kirim" ke LayananServer
    public String kirimUlangKeServer(LayananServer server) {
        if (!server.isOnline()) {
            return "Jaringan Offline: Transaksi tetap disimpan di antrean lokal.";
        }

        int berhasil = 0;
        int duplikatDicegah = 0;

        for (Transaksi trx : riwayatLokal) {
            if ("Menunggu kirim".equals(trx.getStatusKirim())) {
                String hasil = server.terimaTransaksi(trx);

                if ("TERKIRIM_SUKSES".equals(hasil)) {
                    trx.setStatusKirim("Terkirim");
                    berhasil++;
                } else if ("DUPLIKAT_DIABAIKAN".equals(hasil)) {
                    // Server mengenali kunci unik sudah ada, tandai terkirim tanpa menggandakan data
                    trx.setStatusKirim("Terkirim");
                    duplikatDicegah++;
                } else if ("RESPONS_HILANG".equals(hasil)) {
                    // Status lokal tetap "Menunggu kirim" karena kasir tidak menerima balasan
                    simpanKeFileJson();
                    return "Peringatan: Koneksi terputus saat menunggu respons server! Status masih Menunggu kirim.";
                }
            }
        }

        simpanKeFileJson();
        return "Sinkronisasi selesai. Terkirim baru: " + berhasil + ", Duplikat dicegah server: " + duplikatDicegah;
    }

    // Menulis data riwayat lokal ke file JSON agar bisa dilihat & di-SS untuk LKPD Tugas 4a
    public void simpanKeFileJson() {
        try (FileWriter writer = new FileWriter(namaFileJson)) {
            writer.write("[\n");
            for (int i = 0; i < riwayatLokal.size(); i++) {
                Transaksi t = riwayatLokal.get(i);
                writer.write("  {\n");
                writer.write("    \"nomorTransaksi\": \"" + t.getNomorTransaksi() + "\",\n");
                writer.write("    \"idUnik\": \"" + t.getIdUnik() + "\",\n");
                writer.write("    \"kasir\": \"" + t.getNamaKasir() + "\",\n");
                writer.write("    \"total\": " + t.hitungTotal() + ",\n");
                writer.write("    \"statusKirim\": \"" + t.getStatusKirim() + "\"\n");
                writer.write("  }" + (i < riwayatLokal.size() - 1 ? "," : "") + "\n");
            }
            writer.write("]\n");
        } catch (IOException e) {
            System.out.println("Gagal menulis JSON: " + e.getMessage());
        }
    }

    public List<Transaksi> getRiwayatLokal() {
        return riwayatLokal;
    }
}
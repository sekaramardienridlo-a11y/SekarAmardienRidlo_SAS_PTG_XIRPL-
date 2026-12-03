package latihankasirsinarmart;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Transaksi {
    private String nomorTransaksi;
    private String idUnik;
    private LocalDateTime waktuTransaksi;
    private String namaKasir;
    private List<DetailTransaksi> daftarItem;
    private Pembayaran pembayaran;
    private boolean sudahLunas;
    private String statusKirim; // "Menunggu kirim" atau "Terkirim"

    public Transaksi(int urutanHariIni, String namaKasir) {
        this.waktuTransaksi = LocalDateTime.now();
        String tanggal = waktuTransaksi.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        this.nomorTransaksi = String.format("TRX-%s-%04d", tanggal, urutanHariIni);
        
        // Kunci unik dibuat sekali saat transaksi dibuat (Tugas 4)
        this.idUnik = UUID.randomUUID().toString();
        this.namaKasir = namaKasir;
        this.daftarItem = new ArrayList<>();
        this.sudahLunas = false;
        this.statusKirim = "Menunggu kirim";
    }

    // 1. Tambah barang ke keranjang
    public String tambahBarang(Barang barang, int jumlah) {
        if (sudahLunas) {
            return "Ditolak: Transaksi sudah lunas dan tidak dapat diubah!";
        }
        if (barang.kurangiStok(jumlah)) {
            daftarItem.add(new DetailTransaksi(barang, jumlah));
            return "Berhasil";
        } else {
            return "Ditolak: Stok " + barang.getNama() + " tidak mencukupi!";
        }
    }

    // 2. Ubah jumlah barang di keranjang (Tugas 3c)
    public String ubahJumlahBarang(int index, int jumlahBaru) {
        if (sudahLunas) {
            return "Ditolak: Transaksi sudah lunas dan tidak dapat diubah!";
        }
        if (jumlahBaru <= 0) {
            return "Ditolak: Jumlah minimal 1 (gunakan tombol batal untuk menghapus).";
        }
        DetailTransaksi item = daftarItem.get(index);
        int selisih = jumlahBaru - item.getJumlah();

        if (selisih > 0) {
            // Jika jumlah ditambah, cek apakah stok masih cukup
            if (!item.getBarang().kurangiStok(selisih)) {
                return "Ditolak: Stok tidak mencukupi untuk penambahan!";
            }
        } else if (selisih < 0) {
            // Jika jumlah dikurangi, kembalikan sisa stok ke barang
            item.getBarang().tambahStok(Math.abs(selisih));
        }
        item.setJumlah(jumlahBaru);
        return "Berhasil";
    }

    // 3. Batalkan satu barang dari keranjang (Tugas 3c)
    public String hapusBarang(int index) {
        if (sudahLunas) {
            return "Ditolak: Transaksi sudah lunas dan tidak dapat dihapus!";
        }
        DetailTransaksi item = daftarItem.remove(index);
        item.getBarang().tambahStok(item.getJumlah()); // Stok dikembalikan
        return "Berhasil";
    }

    // 4. Perhitungan Subtotal, Diskon 5% (> 100.000), dan Total
    public double hitungSubtotal() {
        double subtotal = 0;
        for (DetailTransaksi item : daftarItem) {
            subtotal += item.getSubTotalItem();
        }
        return subtotal;
    }

    public double hitungDiskon() {
        double subtotal = hitungSubtotal();
        if (subtotal > 100000) {
            return subtotal * 0.05;
        }
        return 0;
    }

    public double hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    // 5. Interaksi Pembayaran memvalidasi total Transaksi (Tugas 1b)
    public String prosesPembayaran(Pembayaran pembayaran) {
        if (daftarItem.isEmpty()) {
            return "Ditolak: Keranjang belanja masih kosong!";
        }
        if (sudahLunas) {
            return "Ditolak: Transaksi ini sudah lunas!";
        }
        if (pembayaran.validasi(hitungTotal())) {
            this.pembayaran = pembayaran;
            this.sudahLunas = true;
            return "Lunas";
        } else {
            return "Ditolak: Nominal pembayaran kurang atau bukti belum valid!";
        }
    }

    // Getter & Setter
    public String getNomorTransaksi() { return nomorTransaksi; }
    public String getIdUnik() { return idUnik; }
    public LocalDateTime getWaktuTransaksi() { return waktuTransaksi; }
    public String getNamaKasir() { return namaKasir; }
    public List<DetailTransaksi> getDaftarItem() { return daftarItem; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public boolean isSudahLunas() { return sudahLunas; }
    public String getStatusKirim() { return statusKirim; }
    public void setStatusKirim(String statusKirim) { this.statusKirim = statusKirim; }
}
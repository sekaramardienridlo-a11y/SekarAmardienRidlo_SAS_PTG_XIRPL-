package latihankasirsinarmart;

 // Sesuaikan dengan nama package kamu

import org.junit.Test;
import static org.junit.Assert.*;

public class SinarMartTest {

    // 1. Uji diskon 5% untuk belanja > Rp100.000 (Kasus Bukti 1: Rp119.000)
    @Test
    public void testDiskonBelanjaDiatas100Ribu() {
        Barang beras = new Barang("B01", "Beras 5kg", "Sembako", "Karung", 60000, 68000, 10, 2);
        Barang minyak = new Barang("B02", "Minyak 1L", "Sembako", "Pouch", 15000, 18000, 10, 2);
        Barang teh = new Barang("B03", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2);

        Transaksi trx = new Transaksi(1, "Rina");
        trx.tambahBarang(beras, 1);
        trx.tambahBarang(minyak, 2);
        trx.tambahBarang(teh, 3);

        assertEquals(119000, trx.hitungSubtotal(), 0.01);
        assertEquals(5950, trx.hitungDiskon(), 0.01);
        assertEquals(113050, trx.hitungTotal(), 0.01);
    }

    // 2. Uji belanja tepat Rp100.000 tidak mendapat diskon (Tugas 2)
    @Test
    public void testBelanjaTepat100RibuTanpaDiskon() {
        Barang paket = new Barang("B05", "Paket 100rb", "Paket", "Paket", 85000, 100000, 10, 2);
        Transaksi trx = new Transaksi(2, "Rina");
        trx.tambahBarang(paket, 1);

        assertEquals(100000, trx.hitungSubtotal(), 0.01);
        assertEquals(0, trx.hitungDiskon(), 0.01);
        assertEquals(100000, trx.hitungTotal(), 0.01);
    }

    // 3. Uji penolakan transaksi jika stok tidak cukup (Aturan Bisnis #2)
    @Test
    public void testTolakStokTidakCukup() {
        Barang kopi = new Barang("B08", "Kopi", "Minuman", "Renteng", 10000, 12000, 2, 5);
        Transaksi trx = new Transaksi(3, "Rina");

        String hasil = trx.tambahBarang(kopi, 5); // Beli 5 padahal stok cuma 2
        assertTrue(hasil.startsWith("Ditolak"));
        assertEquals(2, kopi.getStok()); // Stok tidak boleh berkurang
    }

    // 4. Uji penolakan pembayaran tunai kurang & hitung kembalian (Aturan Bisnis #4)
    @Test
    public void testValidasiPembayaranTunaiDanKembalian() {
        Barang barang = new Barang("B01", "Beras", "Sembako", "Karung", 60000, 68000, 10, 2);
        Transaksi trx = new Transaksi(4, "Rina");
        trx.tambahBarang(barang, 1);

        // Bayar kurang (Rp50.000 untuk tagihan Rp68.000) -> harus ditolak
        Pembayaran bayarKurang = new Tunai(50000);
        assertTrue(trx.prosesPembayaran(bayarKurang).startsWith("Ditolak"));

        // Bayar cukup (Rp100.000 untuk tagihan Rp68.000) -> harus lunas & kembali Rp32.000
        Pembayaran bayarCukup = new Tunai(100000);
        assertEquals("Lunas", trx.prosesPembayaran(bayarCukup));
        assertEquals(32000, bayarCukup.hitungKembalian(), 0.01);
    }

    // 5. Uji transaksi lunas tidak boleh diubah atau dihapus (Aturan Bisnis #6)
    @Test
    public void testTolakUbahTransaksiLunas() {
        Barang barang = new Barang("B03", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2);
        Transaksi trx = new Transaksi(5, "Rina");
        trx.tambahBarang(barang, 2);
        trx.prosesPembayaran(new Tunai(10000));

        // Coba hapus barang setelah lunas -> harus ditolak
        String hasilHapus = trx.hapusBarang(0);
        assertTrue(hasilHapus.startsWith("Ditolak"));
    }

    // 6. Uji kirim ulang offline-to-online tidak membuat transaksi ganda di server (Tugas 4)
    @Test
    public void testKirimUlangAntiDuplikatServer() {
        Barang barang = new Barang("B03", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2);
        Transaksi trx = new Transaksi(6, "Rina");
        trx.tambahBarang(barang, 1);
        trx.prosesPembayaran(new Tunai(5000));

        LayananServer server = new LayananServer();
        
        // Kirim pertama kali -> masuk ke server
        assertEquals("TERKIRIM_SUKSES", server.terimaTransaksi(trx));
        // Kirim ulang transaksi yang sama (misal karena respons sebelumnya hilang) -> diabaikan
        assertEquals("DUPLIKAT_DIABAIKAN", server.terimaTransaksi(trx));
        // Pastikan jumlah data di server tetap 1, bukan 2
        assertEquals(1, server.getDataServer().size());
    }
}
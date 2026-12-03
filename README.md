
# Aplikasi Kasir (POS) Desktop - Toko Sinar Mart

Proyek Sumatif Akhir Semester (SAS) Ganjil 2026/2027 - Mata Pelajaran Pemrograman Berbasis Teks dan Grafis (XI RPL).

## Deskripsi Aplikasi
Aplikasi Point of Sale (POS) desktop berbasis Java Swing untuk Toko Sinar Mart yang menerapkan konsep Pemrograman Berorientasi Objek (OOP), validasi aturan bisnis, cetak struk `.txt`, serta mekanisme sinkronisasi *offline-to-online* anti-duplikat menggunakan ID unik transaksi dan penyimpanan lokal JSON.

## Fitur Utama
- Manajemen buka & tutup shift kasir beserta perhitungan selisih kas.
- Perhitungan subtotal, diskon otomatis 5% untuk belanja di atas Rp100.000, dan kembalian.
- Validasi penolakan stok kurang, nominal tunai kurang, shift ganda, dan perubahan transaksi lunas.
- Cetak pratinjau struk dan ekspor ke berkas `.txt`.
- Simulasi jaringan Online/Offline, antrean lokal JSON, dan pencegahan transaksi ganda di server.

## Cara Menjalankan
1. Buka proyek di **Apache NetBeans** (JDK 17/21).
2. Klik kanan file `KasirFrame.java` > pilih **Run File** (`Shift + F6`).
3. Untuk menjalankan pengujian otomatis, klik kanan `SinarMartTest.java` > pilih **Test File** (`Ctrl + F6`).

## Identitas Pengembang
- **Nama:** [Isi Nama Lengkap Kamu]
- **Kelas:** XI RPL

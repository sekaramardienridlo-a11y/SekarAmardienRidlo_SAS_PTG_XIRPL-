package latihankasirsinarmart; // Sesuaikan nama package kamu

public class DetailTransaksi {
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;

    public DetailTransaksi(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHargaJual(); // Mencatat harga saat transaksi terjadi
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }

    public double getSubTotalItem() {
        return hargaSatuan * jumlah;
    }
}
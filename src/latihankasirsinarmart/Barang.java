package latihankasirsinarmart; // Sesuaikan dengan nama package kamu

public class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private double hargaBeli;
    private double hargaJual;
    private int stok;
    private int stokMinimum;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori, String satuan,
                  double hargaBeli, double hargaJual, int stok, int stokMinimum) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = true;
    }

    // Getter
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public String getSatuan() { return satuan; }
    public double getHargaBeli() { return hargaBeli; }
    public double getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public boolean isAktif() { return aktif; }

    // Method wajib sesuai tabel LKPD
    public boolean cekStok(int jumlah) {
        return aktif && jumlah > 0 && stok >= jumlah;
    }

    public boolean kurangiStok(int jumlah) {
        if (cekStok(jumlah)) {
            stok -= jumlah;
            return true;
        }
        return false;
    }

    public void tambahStok(int jumlah) {
        if (jumlah > 0) {
            stok += jumlah;
        }
    }

    public boolean stokMenipis() {
        return stok < stokMinimum;
    }
}
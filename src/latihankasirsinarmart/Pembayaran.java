package latihankasirsinarmart;

public abstract class Pembayaran {
    protected String metode;
    protected double totalTagihan;
    protected double nominalBayar;

    public Pembayaran(String metode, double nominalBayar) {
        this.metode = metode;
        this.nominalBayar = nominalBayar;
    }

    // Method ini wajib diisi oleh kelas turunannya (Tunai & NonTunai)
    public abstract boolean validasi(double totalTagihan);
    public abstract double hitungKembalian();

    public String getMetode() { return metode; }
    public double getNominalBayar() { return nominalBayar; }
    public double getTotalTagihan() { return totalTagihan; }
}
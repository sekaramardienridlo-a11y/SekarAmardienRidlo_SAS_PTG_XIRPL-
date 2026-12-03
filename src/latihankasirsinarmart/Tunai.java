package latihankasirsinarmart;

public class Tunai extends Pembayaran {

    public Tunai(double nominalBayar) {
        super("Tunai", nominalBayar);
    }

    @Override
    public boolean validasi(double totalTagihan) {
        this.totalTagihan = totalTagihan;
        // Aturan Bisnis #4: Uang tunai kurang dari total belanja ditolak
        return nominalBayar >= totalTagihan;
    }

    @Override
    public double hitungKembalian() {
        if (nominalBayar >= totalTagihan) {
            return nominalBayar - totalTagihan;
        }
        return 0;
    }
}
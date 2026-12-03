package latihankasirsinarmart;

public class NonTunai extends Pembayaran {
    private boolean buktiTerverifikasi;

    public NonTunai(String metode, double nominalBayar, boolean buktiTerverifikasi) {
        super(metode, nominalBayar); // Isi metode dengan "QRIS" atau "Transfer"
        this.buktiTerverifikasi = buktiTerverifikasi;
    }

    @Override
    public boolean validasi(double totalTagihan) {
        this.totalTagihan = totalTagihan;
        // Proses P4: Kasir memastikan bukti bayar valid & nominal sesuai
        return buktiTerverifikasi && nominalBayar >= totalTagihan;
    }

    @Override
    public double hitungKembalian() {
        return 0; // QRIS/Transfer tidak menghasilkan kembalian tunai
    }
}
package latihankasirsinarmart; // Sesuaikan dengan nama package kamu

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;

public class KasirFrame extends JFrame {
    // Objek Bisnis (OOP)
    private List<Barang> daftarBarang;
    private Shift shiftAktif;
    private Transaksi transaksiAktif;
    private Struk strukAktif;
    private AntreanKirim antreanKirim;
    private LayananServer layananServer;
    private int urutanTransaksi = 1;

    // Komponen Header & Jaringan
    private JLabel lblInfoShift, lblStatusJaringan;
    private JButton btnToggleKoneksi, btnKirimUlang;
    private JCheckBox chkResponsHilang;

    // Komponen Tab Kasir
    private JTextField txtCariBarang, txtJumlah, txtBayar;
    private JComboBox<String> cmbBarang, cmbMetodeBayar;
    private JTable tblKeranjang;
    private DefaultTableModel modelKeranjang;
    private JLabel lblNoTrx, lblSubtotal, lblDiskon, lblTotal, lblKembalian;
    private JTextArea txtAreaStruk;

    // Komponen Tab Shift
    private JTextField txtNamaKasir, txtModalAwal, txtUangFisik;
    private JLabel lblRekapShift;

    // Komponen Tab Riwayat & Server
    private JTable tblRiwayatLokal, tblDataServer;
    private DefaultTableModel modelRiwayatLokal, modelDataServer;

    public KasirFrame() {
        inisialisasiData();
        inisialisasiTampilan();
        perbaruiTampilanSemua();
    }

    private void inisialisasiData() {
        layananServer = new LayananServer();
        antreanKirim = new AntreanKirim();
        daftarBarang = new ArrayList<>();

        // Data barang sesuai studi kasus soal + data uji batas diskon & stok
        daftarBarang.add(new Barang("BRG01", "Beras 5 kg", "Sembako", "Karung", 60000, 68000, 20, 5));
        daftarBarang.add(new Barang("BRG02", "Minyak 1 L", "Sembako", "Pouch", 15000, 18000, 30, 5));
        daftarBarang.add(new Barang("BRG03", "Teh Botol", "Minuman", "Botol", 3500, 5000, 50, 10));
        daftarBarang.add(new Barang("BRG04", "Air Mineral", "Minuman", "Botol", 2500, 4000, 22, 10));
        daftarBarang.add(new Barang("BRG05", "Paket Pas 100rb", "Paket", "Paket", 85000, 100000, 10, 2));
        daftarBarang.add(new Barang("BRG06", "Paket 99rb", "Paket", "Paket", 84000, 99000, 10, 2));
        daftarBarang.add(new Barang("BRG07", "Paket 150rb", "Paket", "Paket", 130000, 150000, 10, 2));
        daftarBarang.add(new Barang("BRG08", "Kopi Renteng", "Minuman", "Renteng", 10000, 12000, 2, 5));
    }

    private void inisialisasiTampilan() {
        setTitle("Aplikasi Kasir POS - Toko Sinar Mart (Java Swing)");
        setSize(1020, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ================= PANEL ATAS (STATUS SHIFT & JARINGAN) =================
        JPanel panelAtas = new JPanel(new BorderLayout(10, 5));
        panelAtas.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        panelAtas.setBackground(new Color(235, 242, 250));

        lblInfoShift = new JLabel("Shift: Belum Dibuka (Silakan buka shift di Tab Shift)");
        lblInfoShift.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel panelKoneksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelKoneksi.setOpaque(false);

        lblStatusJaringan = new JLabel(" ONLINE ");
        lblStatusJaringan.setOpaque(true);
        lblStatusJaringan.setBackground(new Color(34, 139, 34));
        lblStatusJaringan.setForeground(Color.WHITE);
        lblStatusJaringan.setFont(new Font("SansSerif", Font.BOLD, 12));

        chkResponsHilang = new JCheckBox("Simulasi Respons Server Hilang");
        chkResponsHilang.setOpaque(false);
        chkResponsHilang.addActionListener(e -> layananServer.setSimulasiResponsHilang(chkResponsHilang.isSelected()));

        btnToggleKoneksi = new JButton("Putus Koneksi");
        btnToggleKoneksi.addActionListener(e -> aksiToggleKoneksi());

        btnKirimUlang = new JButton("Kirim Ulang Antrean");
        btnKirimUlang.addActionListener(e -> aksiKirimUlang());

        panelKoneksi.add(lblStatusJaringan);
        panelKoneksi.add(chkResponsHilang);
        panelKoneksi.add(btnToggleKoneksi);
        panelKoneksi.add(btnKirimUlang);

        panelAtas.add(lblInfoShift, BorderLayout.WEST);
        panelAtas.add(panelKoneksi, BorderLayout.EAST);
        add(panelAtas, BorderLayout.NORTH);

        // ================= TAB UTAMA =================
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Kasir & Transaksi", buatPanelKasir());
        tabbedPane.addTab("2. Buka / Tutup Shift", buatPanelShift());
        tabbedPane.addTab("3. Riwayat Lokal & Data Server", buatPanelRiwayat());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buatPanelKasir() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- KIRI: PILIH BARANG & KERANJANG ---
        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));

        JPanel panelPilih = new JPanel(new GridLayout(2, 1, 5, 5));
        panelPilih.setBorder(BorderFactory.createTitledBorder("Pilih / Cari Barang"));

        JPanel barisCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisCari.add(new JLabel("Cari Nama/Kode:"));
        txtCariBarang = new JTextField(15);
        JButton btnCari = new JButton("Filter");
        btnCari.addActionListener(e -> muatComboBarang(txtCariBarang.getText()));
        barisCari.add(txtCariBarang);
        barisCari.add(btnCari);

        JPanel barisTambah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cmbBarang = new JComboBox<>();
        muatComboBarang("");
        barisTambah.add(new JLabel("Barang:"));
        barisTambah.add(cmbBarang);
        barisTambah.add(new JLabel("Qty:"));
        txtJumlah = new JTextField("1", 4);
        barisTambah.add(txtJumlah);
        JButton btnTambah = new JButton("Tambah");
        btnTambah.addActionListener(e -> aksiTambahBarang());
        barisTambah.add(btnTambah);

        panelPilih.add(barisCari);
        panelPilih.add(barisTambah);

        // Tabel Keranjang
        modelKeranjang = new DefaultTableModel(new String[]{"Kode", "Nama Barang", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKeranjang = new JTable(modelKeranjang);
        JScrollPane scrollKeranjang = new JScrollPane(tblKeranjang);
        scrollKeranjang.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));

        JPanel panelAksiKeranjang = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnUbahQty = new JButton("Ubah Jumlah Barang");
        btnUbahQty.addActionListener(e -> aksiUbahJumlah());
        JButton btnBatalItem = new JButton("Batalkan Satu Barang");
        btnBatalItem.addActionListener(e -> aksiHapusBarang());
        panelAksiKeranjang.add(btnUbahQty);
        panelAksiKeranjang.add(btnBatalItem);

        panelKiri.add(panelPilih, BorderLayout.NORTH);
        panelKiri.add(scrollKeranjang, BorderLayout.CENTER);
        panelKiri.add(panelAksiKeranjang, BorderLayout.SOUTH);

        // --- KANAN: RINGKASAN, PEMBAYARAN & STRUK ---
        JPanel panelKanan = new JPanel(new BorderLayout(8, 8));
        panelKanan.setPreferredSize(new Dimension(380, 0));

        JPanel panelBayar = new JPanel(new GridLayout(8, 2, 5, 5));
        panelBayar.setBorder(BorderFactory.createTitledBorder("Ringkasan & Pembayaran"));

        lblNoTrx = new JLabel("-");
        lblSubtotal = new JLabel("Rp 0");
        lblDiskon = new JLabel("Rp 0");
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        cmbMetodeBayar = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer"});
        txtBayar = new JTextField();
        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton btnBayar = new JButton("Proses Bayar");
        btnBayar.addActionListener(e -> aksiProsesBayar());
        JButton btnTrxBaru = new JButton("Transaksi Baru");
        btnTrxBaru.addActionListener(e -> aksiTransaksiBaru());

        panelBayar.add(new JLabel("No. Transaksi:")); panelBayar.add(lblNoTrx);
        panelBayar.add(new JLabel("Subtotal:")); panelBayar.add(lblSubtotal);
        panelBayar.add(new JLabel("Diskon 5% (>100rb):")); panelBayar.add(lblDiskon);
        panelBayar.add(new JLabel("TOTAL:")); panelBayar.add(lblTotal);
        panelBayar.add(new JLabel("Metode Bayar:")); panelBayar.add(cmbMetodeBayar);
        panelBayar.add(new JLabel("Nominal Bayar:")); panelBayar.add(txtBayar);
        panelBayar.add(new JLabel("Kembalian:")); panelBayar.add(lblKembalian);
        panelBayar.add(btnBayar); panelBayar.add(btnTrxBaru);

        // Pratinjau Struk
        JPanel panelStruk = new JPanel(new BorderLayout(5, 5));
        panelStruk.setBorder(BorderFactory.createTitledBorder("Pratinjau Struk"));
        txtAreaStruk = new JTextArea();
        txtAreaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtAreaStruk.setEditable(false);
        JButton btnCetakStruk = new JButton("Cetak & Simpan Struk (.txt)");
        btnCetakStruk.addActionListener(e -> aksiCetakStruk());

        panelStruk.add(new JScrollPane(txtAreaStruk), BorderLayout.CENTER);
        panelStruk.add(btnCetakStruk, BorderLayout.SOUTH);

        panelKanan.add(panelBayar, BorderLayout.NORTH);
        panelKanan.add(panelStruk, BorderLayout.CENTER);

        panel.add(panelKiri, BorderLayout.CENTER);
        panel.add(panelKanan, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatPanelShift() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel Buka Shift
        JPanel panelBuka = new JPanel(new GridLayout(5, 2, 8, 8));
        panelBuka.setBorder(BorderFactory.createTitledBorder("Buka Shift Kasir (Aturan Bisnis #9)"));
        txtNamaKasir = new JTextField("Rina");
        txtModalAwal = new JTextField("200000");
        JButton btnBukaShift = new JButton("Buka Shift");
        btnBukaShift.addActionListener(e -> aksiBukaShift());

        panelBuka.add(new JLabel("Nama Kasir:")); panelBuka.add(txtNamaKasir);
        panelBuka.add(new JLabel("Modal Awal Laci (Rp):")); panelBuka.add(txtModalAwal);
        panelBuka.add(new JLabel("")); panelBuka.add(btnBukaShift);

        // Panel Tutup Shift
        JPanel panelTutup = new JPanel(new BorderLayout(8, 8));
        panelTutup.setBorder(BorderFactory.createTitledBorder("Tutup Shift & Rekonsiliasi Kas (Proses P6)"));
        lblRekapShift = new JLabel("<html>Belum ada data shift aktif.</html>");
        lblRekapShift.setVerticalAlignment(SwingConstants.TOP);

        JPanel formTutup = new JPanel(new GridLayout(2, 2, 5, 5));
        txtUangFisik = new JTextField();
        JButton btnTutupShift = new JButton("Tutup & Kunci Shift");
        btnTutupShift.addActionListener(e -> aksiTutupShift());

        formTutup.add(new JLabel("Uang Fisik di Laci (Rp):")); formTutup.add(txtUangFisik);
        formTutup.add(new JLabel("")); formTutup.add(btnTutupShift);

        panelTutup.add(lblRekapShift, BorderLayout.CENTER);
        panelTutup.add(formTutup, BorderLayout.SOUTH);

        panel.add(panelBuka);
        panel.add(panelTutup);
        return panel;
    }

    private JPanel buatPanelRiwayat() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Kiri: Riwayat Lokal Kasir
        JPanel panelLokal = new JPanel(new BorderLayout(5, 5));
        panelLokal.setBorder(BorderFactory.createTitledBorder("Riwayat Lokal Kasir (JSON)"));
        modelRiwayatLokal = new DefaultTableModel(new String[]{"No TRX", "Total", "Status Lunas", "Status Kirim"}, 0);
        tblRiwayatLokal = new JTable(modelRiwayatLokal);

        JButton btnUjiEditLunas = new JButton("Uji Ubah/Hapus Transaksi Lunas (Aturan #6)");
        btnUjiEditLunas.addActionListener(e -> aksiUjiEditLunas());

        panelLokal.add(new JScrollPane(tblRiwayatLokal), BorderLayout.CENTER);
        panelLokal.add(btnUjiEditLunas, BorderLayout.SOUTH);

        // Kanan: Data Server
        JPanel panelServer = new JPanel(new BorderLayout(5, 5));
        panelServer.setBorder(BorderFactory.createTitledBorder("Data Diterima Layanan Server (Anti-Duplikat)"));
        modelDataServer = new DefaultTableModel(new String[]{"No TRX", "ID Unik Transaksi", "Kasir", "Total"}, 0);
        tblDataServer = new JTable(modelDataServer);

        panelServer.add(new JScrollPane(tblDataServer), BorderLayout.CENTER);

        panel.add(panelLokal);
        panel.add(panelServer);
        return panel;
    }

    // ================= EVENT HANDLER (HANYA MEMANGGIL METHOD OBJEK) =================

    private void aksiBukaShift() {
        String kasir = txtNamaKasir.getText().trim();
        if (kasir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kasir wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Validasi Aturan Bisnis #9 lewat method kelas Shift
        String validasi = Shift.cekBolehBukaShift(shiftAktif, kasir);
        if (!"Boleh".equals(validasi)) {
            JOptionPane.showMessageDialog(this, validasi, "Penolakan Aturan Bisnis #9", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            double modal = Double.parseDouble(txtModalAwal.getText().trim());
            shiftAktif = new Shift(kasir, modal);
            transaksiAktif = new Transaksi(urutanTransaksi++, kasir);
            strukAktif = null;
            txtAreaStruk.setText("");
            perbaruiTampilanSemua();
            JOptionPane.showMessageDialog(this, "Shift berhasil dibuka untuk kasir: " + kasir);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Modal awal harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambahBarang() {
        if (shiftAktif == null || !shiftAktif.isTerbuka()) {
            JOptionPane.showMessageDialog(this, "Buka shift kasir terlebih dahulu di Tab 2!", "Shift Belum Aktif", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cmbBarang.getSelectedIndex() < 0) return;

        try {
            int qty = Integer.parseInt(txtJumlah.getText().trim());
            String itemTerpilih = (String) cmbBarang.getSelectedItem();
            String kodeBarang = itemTerpilih.split(" - ")[0];
            Barang barang = cariBarangByKode(kodeBarang);

            // GUI memanggil method objek Transaksi
            String hasil = transaksiAktif.tambahBarang(barang, qty);
            if (!"Berhasil".equals(hasil)) {
                JOptionPane.showMessageDialog(this, hasil, "Penolakan Validasi", JOptionPane.ERROR_MESSAGE);
            }
            perbaruiTampilanSemua();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbahJumlah() {
        int baris = tblKeranjang.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris barang di keranjang terlebih dahulu!");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Masukkan jumlah baru:");
        if (input != null) {
            try {
                int qtyBaru = Integer.parseInt(input.trim());
                String hasil = transaksiAktif.ubahJumlahBarang(baris, qtyBaru);
                if (!"Berhasil".equals(hasil)) {
                    JOptionPane.showMessageDialog(this, hasil, "Penolakan", JOptionPane.ERROR_MESSAGE);
                }
                perbaruiTampilanSemua();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Jumlah harus angka!");
            }
        }
    }

    private void aksiHapusBarang() {
        int baris = tblKeranjang.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris barang di keranjang yang ingin dibatalkan!");
            return;
        }
        String hasil = transaksiAktif.hapusBarang(baris);
        if (!"Berhasil".equals(hasil)) {
            JOptionPane.showMessageDialog(this, hasil, "Penolakan", JOptionPane.ERROR_MESSAGE);
        }
        perbaruiTampilanSemua();
    }

    private void aksiProsesBayar() {
        if (shiftAktif == null || !shiftAktif.isTerbuka()) {
            JOptionPane.showMessageDialog(this, "Shift belum dibuka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double nominal = Double.parseDouble(txtBayar.getText().trim());
            String metode = (String) cmbMetodeBayar.getSelectedItem();

            Pembayaran pembayaran;
            if ("Tunai".equals(metode)) {
                pembayaran = new Tunai(nominal);
            } else {
                int konfirmasi = JOptionPane.showConfirmDialog(this,
                        "Apakah bukti pembayaran " + metode + " sudah diterima?", "Verifikasi Non-Tunai", JOptionPane.YES_NO_OPTION);
                pembayaran = new NonTunai(metode, nominal, konfirmasi == JOptionPane.YES_OPTION);
            }

            // Validasi pembayaran lewat objek Transaksi
            String hasil = transaksiAktif.prosesPembayaran(pembayaran);
            if (!"Lunas".equals(hasil)) {
                JOptionPane.showMessageDialog(this, hasil, "Pembayaran Ditolak", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Catat ke shift, buat struk, masukkan antrean lokal
            shiftAktif.catatTransaksi(transaksiAktif);
            strukAktif = new Struk(transaksiAktif);
            txtAreaStruk.setText(strukAktif.buatTeksStruk());
            lblKembalian.setText("Rp " + formatRupiah(pembayaran.hitungKembalian()));

            antreanKirim.tambahKeAntrean(transaksiAktif);
            if (layananServer.isOnline()) {
                String infoKirim = antreanKirim.kirimUlangKeServer(layananServer);
                chkResponsHilang.setSelected(layananServer.isSimulasiResponsHilang());
                JOptionPane.showMessageDialog(this, "Pembayaran Berhasil!\n" + infoKirim);
            } else {
                JOptionPane.showMessageDialog(this, "Pembayaran Berhasil (Mode Offline)!\nTransaksi disimpan ke antrean lokal.");
            }
            perbaruiTampilanSemua();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal pembayaran harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTransaksiBaru() {
        if (shiftAktif == null || !shiftAktif.isTerbuka()) {
            JOptionPane.showMessageDialog(this, "Buka shift terlebih dahulu!");
            return;
        }
        if (transaksiAktif != null && !transaksiAktif.isSudahLunas() && !transaksiAktif.getDaftarItem().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selesaikan atau batalkan isi keranjang transaksi saat ini dulu!");
            return;
        }
        transaksiAktif = new Transaksi(urutanTransaksi++, shiftAktif.getNamaKasir());
        strukAktif = null;
        txtBayar.setText("");
        lblKembalian.setText("Rp 0");
        txtAreaStruk.setText("");
        perbaruiTampilanSemua();
    }

    private void aksiCetakStruk() {
        if (strukAktif == null) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi lunas untuk dicetak!");
            return;
        }
        String hasil = strukAktif.simpanKeTxt();
        JOptionPane.showMessageDialog(this, hasil, "Cetak Struk", JOptionPane.INFORMATION_MESSAGE);
    }

    private void aksiToggleKoneksi() {
        boolean statusBaru = !layananServer.isOnline();
        layananServer.setOnline(statusBaru);
        perbaruiTampilanSemua();
    }

    private void aksiKirimUlang() {
        String hasil = antreanKirim.kirimUlangKeServer(layananServer);
        chkResponsHilang.setSelected(layananServer.isSimulasiResponsHilang());
        perbaruiTampilanSemua();
        JOptionPane.showMessageDialog(this, hasil, "Sinkronisasi Server", JOptionPane.INFORMATION_MESSAGE);
    }

    private void aksiTutupShift() {
        if (shiftAktif == null || !shiftAktif.isTerbuka()) {
            JOptionPane.showMessageDialog(this, "Tidak ada shift terbuka atau shift sudah terkunci!", "Penolakan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            double uangFisik = Double.parseDouble(txtUangFisik.getText().trim());
            String hasil = shiftAktif.tutupShift(uangFisik);
            perbaruiTampilanSemua();
            if ("Berhasil".equals(hasil)) {
                JOptionPane.showMessageDialog(this,
                        "Shift Ditutup & Terkunci!\nUang Seharusnya: Rp " + formatRupiah(shiftAktif.getUangSeharusnya())
                        + "\nUang Fisik: Rp " + formatRupiah(shiftAktif.getUangFisik())
                        + "\nSelisih: Rp " + formatRupiah(shiftAktif.getSelisih()));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal uang fisik dalam angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUjiEditLunas() {
        int baris = tblRiwayatLokal.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi lunas pada tabel di atas untuk menguji penolakan edit/hapus!");
            return;
        }
        Transaksi trx = antreanKirim.getRiwayatLokal().get(baris);
        String hasil = trx.hapusBarang(0); // Mencoba menghapus item pada transaksi lunas
        JOptionPane.showMessageDialog(this, hasil, "Penolakan Aturan Bisnis #6", JOptionPane.ERROR_MESSAGE);
    }

    // ================= HELPER REFRESH TAMPILAN =================

    private void muatComboBarang(String kataKunci) {
        cmbBarang.removeAllItems();
        String filter = kataKunci.toLowerCase().trim();
        for (Barang b : daftarBarang) {
            if (b.getNama().toLowerCase().contains(filter) || b.getKode().toLowerCase().contains(filter)) {
                cmbBarang.addItem(b.getKode() + " - " + b.getNama() + " (Rp " + formatRupiah(b.getHargaJual()) + " | Stok: " + b.getStok() + ")");
            }
        }
    }

    private Barang cariBarangByKode(String kode) {
        for (Barang b : daftarBarang) {
            if (b.getKode().equals(kode)) return b;
        }
        return null;
    }

    private void perbaruiTampilanSemua() {
        // 1. Update status jaringan
        if (layananServer.isOnline()) {
            lblStatusJaringan.setText("  ONLINE  ");
            lblStatusJaringan.setBackground(new Color(34, 139, 34));
            btnToggleKoneksi.setText("Putus Koneksi");
        } else {
            lblStatusJaringan.setText("  OFFLINE  ");
            lblStatusJaringan.setBackground(new Color(200, 30, 30));
            btnToggleKoneksi.setText("Sambungkan Koneksi");
        }

        // 2. Update info shift & rekap
        if (shiftAktif == null) {
            lblInfoShift.setText("Shift: Belum Dibuka (Buka shift di Tab 2)");
        } else {
            String st = shiftAktif.isTerbuka() ? "TERBUKA" : "TERKUNCI";
            lblInfoShift.setText("Shift [" + st + "] | Kasir: " + shiftAktif.getNamaKasir() + " | Modal: Rp " + formatRupiah(shiftAktif.getModalAwal()));
            lblRekapShift.setText("<html><b>Status Shift: " + st + "</b><br><br>"
                    + "Kasir: " + shiftAktif.getNamaKasir() + "<br>"
                    + "Modal Awal: Rp " + formatRupiah(shiftAktif.getModalAwal()) + "<br>"
                    + "Total Penjualan Tunai: Rp " + formatRupiah(shiftAktif.getTotalPenjualanTunai()) + "<br>"
                    + "Total Penjualan Non-Tunai: Rp " + formatRupiah(shiftAktif.getTotalPenjualanNonTunai()) + "<br>"
                    + "<b>Uang Seharusnya di Laci: Rp " + formatRupiah(shiftAktif.getUangSeharusnya()) + "</b><br>"
                    + (!shiftAktif.isTerbuka() ? "<br><font color='blue'>Uang Fisik: Rp " + formatRupiah(shiftAktif.getUangFisik())
                    + "<br>Selisih Kas: Rp " + formatRupiah(shiftAktif.getSelisih()) + "</font>" : "")
                    + "</html>");
        }

        // 3. Update keranjang & ringkasan
        modelKeranjang.setRowCount(0);
        if (transaksiAktif != null) {
            lblNoTrx.setText(transaksiAktif.getNomorTransaksi());
            for (DetailTransaksi d : transaksiAktif.getDaftarItem()) {
                modelKeranjang.addRow(new Object[]{
                    d.getBarang().getKode(),
                    d.getBarang().getNama(),
                    formatRupiah(d.getHargaSatuan()),
                    d.getJumlah(),
                    formatRupiah(d.getSubTotalItem())
                });
            }
            lblSubtotal.setText("Rp " + formatRupiah(transaksiAktif.hitungSubtotal()));
            lblDiskon.setText("Rp " + formatRupiah(transaksiAktif.hitungDiskon()));
            lblTotal.setText("Rp " + formatRupiah(transaksiAktif.hitungTotal()));
        }
        muatComboBarang(txtCariBarang.getText());

        // 4. Update tabel riwayat lokal & server
        modelRiwayatLokal.setRowCount(0);
        for (Transaksi t : antreanKirim.getRiwayatLokal()) {
            modelRiwayatLokal.addRow(new Object[]{
                t.getNomorTransaksi(),
                "Rp " + formatRupiah(t.hitungTotal()),
                t.isSudahLunas() ? "Lunas" : "Belum",
                t.getStatusKirim()
            });
        }

        modelDataServer.setRowCount(0);
        for (Transaksi t : layananServer.getDataServer()) {
            modelDataServer.addRow(new Object[]{
                t.getNomorTransaksi(),
                t.getIdUnik(),
                t.getNamaKasir(),
                "Rp " + formatRupiah(t.hitungTotal())
            });
        }
    }

    private String formatRupiah(double angka) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        return new DecimalFormat("#,###", simbol).format(angka);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KasirFrame().setVisible(true));
    }
}

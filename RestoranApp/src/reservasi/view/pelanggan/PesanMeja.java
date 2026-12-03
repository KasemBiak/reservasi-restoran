/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package reservasi.view.pelanggan;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import reservasi.dao.MenuDAO;
import reservasi.dao.ReservasiDAO;
import reservasi.dao.WaktuDAO;
import reservasi.model.DetailReservasi;
import reservasi.model.Meja;
import reservasi.model.Menu;
import reservasi.model.Reservasi;
import reservasi.model.User;
import reservasi.model.Waktu;
import reservasi.util.FormatRupiah;
import reservasi.util.FormatTanggal;
import reservasi.util.Sesi;

/**
 *
 * @author ricor
 */
public class PesanMeja extends javax.swing.JFrame {

    private static final String PESAN_TANGGAL_KURANG = "Tanggal tidak boleh kurang dari tanggal sekarang.";

    private final ReservasiDAO reservasiDAO = new ReservasiDAO();
    private final WaktuDAO waktuDAO = new WaktuDAO();
    private final MenuDAO menuDAO = new MenuDAO();

    private final List<Waktu> daftarWaktu = new ArrayList<>();
    private final List<Meja> daftarMejaTersedia = new ArrayList<>();
    private final List<Menu> daftarMenuTersedia = new ArrayList<>();
    private final List<DetailReservasi> keranjangMenu = new ArrayList<>();

    private boolean sedangMemuatData = false;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(PesanMeja.class.getName());

    /**
     * Creates new form PesanMeja
     */
    public PesanMeja() {
        initComponents();
        inisialisasiForm();
    }

    private void inisialisasiForm() {
        setTitle("Pesan Meja & Pre-Order Menu");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        spnQty.setModel(new SpinnerNumberModel(1, 1, 50, 1));
        lblTanggal.setText(FormatTanggal.hariIni().toString());

        pasangEvent();
        muatDataAwal();
        sinkronkanStatusJadwal();
        muatUlangTabelKeranjang();
        perbaruiTotal();
    }

    private void pasangEvent() {
        lblTanggal.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                sinkronkanStatusJadwal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                sinkronkanStatusJadwal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                sinkronkanStatusJadwal();
            }
        });

        cmcSesi.addActionListener(evt -> {
            if (!sedangMemuatData) {
                muatMejaTersedia();
            }
        });
        btnTambahPesanan.addActionListener(evt -> tambahMenuTerpilih());
        jButton2.addActionListener(evt -> simpanReservasi());
    }

    private boolean isTanggalKurangDariSekarang(Date tanggal) {
        Date hariIni = FormatTanggal.hariIni();
        return tanggal != null && hariIni != null && tanggal.before(hariIni);
    }

    private void sinkronkanStatusJadwal() {
        Date tanggal = FormatTanggal.dariTeks(lblTanggal.getText());
        boolean tanggalKurang = isTanggalKurangDariSekarang(tanggal);

        if (tanggalKurang) {
            sedangMemuatData = true;
            try {
                if (cmcSesi.getItemCount() > 0) {
                    cmcSesi.setSelectedIndex(0);
                }
            } finally {
                sedangMemuatData = false;
            }
            cmcSesi.setEnabled(false);
            cmcMeja.setEnabled(false);

            daftarMejaTersedia.clear();
            cmcMeja.removeAllItems();
            cmcMeja.addItem("-- Tanggal kurang dari hari ini --");
            perbaruiTotal();
            return;
        }

        cmcSesi.setEnabled(true);
        cmcMeja.setEnabled(true);
        muatMejaTersedia();
    }

    private void muatDataAwal() {
        sedangMemuatData = true;
        try {
            daftarWaktu.clear();
            cmcSesi.removeAllItems();
            cmcSesi.addItem("-- Pilih sesi waktu --");
            for (Waktu w : waktuDAO.getAll()) {
                daftarWaktu.add(w);
                cmcSesi.addItem(w.getNamaSesi() + " (" + w.getJamMulai() + " - " + w.getJamSelesai() + ") - "
                        + FormatRupiah.keRupiah(w.getBiaya()));
            }
            cmcSesi.setSelectedIndex(0);

            daftarMenuTersedia.clear();
            cmcMenu.removeAllItems();
            cmcMenu.addItem("-- Pilih menu pre-order --");
            for (Menu m : menuDAO.getAll()) {
                if ("tersedia".equalsIgnoreCase(m.getStatus())) {
                    daftarMenuTersedia.add(m);
                    cmcMenu.addItem(m.getNamaMenu() + " (" + FormatRupiah.keRupiah(m.getHarga()) + ")");
                }
            }
        } finally {
            sedangMemuatData = false;
        }
    }

    private int getIndeksSesiTerpilih() {
        if (!cmcSesi.isEnabled()) {
            return -1;
        }
        int idxCombo = cmcSesi.getSelectedIndex();
        // Indeks 0 adalah placeholder "-- Pilih sesi waktu --"
        if (idxCombo <= 0) {
            return -1;
        }
        int idxSesi = idxCombo - 1;
        return (idxSesi >= 0 && idxSesi < daftarWaktu.size()) ? idxSesi : -1;
    }

    private void muatMejaTersedia() {
        daftarMejaTersedia.clear();
        cmcMeja.removeAllItems();

        Date tanggal = FormatTanggal.dariTeks(lblTanggal.getText());
        if (isTanggalKurangDariSekarang(tanggal)) {
            cmcMeja.addItem("-- Tanggal kurang dari hari ini --");
            perbaruiTotal();
            return;
        }

        int idxSesi = getIndeksSesiTerpilih();
        if (idxSesi < 0) {
            cmcMeja.addItem("-- Pilih sesi waktu terlebih dahulu --");
            perbaruiTotal();
            return;
        }

        if (tanggal == null) {
            cmcMeja.addItem("-- Masukkan tanggal valid (yyyy-MM-dd) --");
            perbaruiTotal();
            return;
        }

        int slotId = daftarWaktu.get(idxSesi).getId();
        List<Meja> tersedia = reservasiDAO.ambilMejaTersedia(tanggal, slotId);
        if (tersedia.isEmpty()) {
            cmcMeja.addItem("-- Tidak ada meja tersedia --");
        } else {
            for (Meja m : tersedia) {
                daftarMejaTersedia.add(m);
                cmcMeja.addItem(m.getNomorMeja() + " (Kapasitas " + m.getKapasitas() + " orang)");
            }
        }
        perbaruiTotal();
    }

    private void tambahMenuTerpilih() {
        int idxCombo = cmcMenu.getSelectedIndex();
        // Indeks 0 adalah placeholder "-- Pilih menu pre-order --"
        if (idxCombo <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih menu terlebih dahulu sebelum menambah pesanan.");
            return;
        }

        int idxMenu = idxCombo - 1;
        if (idxMenu < 0 || idxMenu >= daftarMenuTersedia.size()) {
            return;
        }

        int qty = (Integer) spnQty.getValue();
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Jumlah menu harus lebih dari 0.");
            return;
        }

        Menu menuDipilih = daftarMenuTersedia.get(idxMenu);
        boolean sudahAda = false;
        for (DetailReservasi item : keranjangMenu) {
            if (item.getMenuId() == menuDipilih.getId()) {
                item.setJumlah(item.getJumlah() + qty);
                item.setSubtotal(item.getJumlah() * menuDipilih.getHarga());
                sudahAda = true;
                break;
            }
        }

        if (!sudahAda) {
            DetailReservasi baru = new DetailReservasi(menuDipilih.getId(), qty);
            baru.setNamaMenu(menuDipilih.getNamaMenu());
            baru.setHargaSatuan(menuDipilih.getHarga());
            baru.setSubtotal(menuDipilih.getHarga() * qty);
            keranjangMenu.add(baru);
        }

        spnQty.setValue(1);
        muatUlangTabelKeranjang();
        perbaruiTotal();

        sedangMemuatData = true;
        try {
            cmcMenu.setSelectedIndex(0);
        } finally {
            sedangMemuatData = false;
        }
    }

    private void hapusItemDariKeranjang() {
        int barisTampil = tblPesananMenu.getSelectedRow();
        if (barisTampil == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item menu pada tabel keranjang terlebih dahulu.");
            return;
        }

        int barisModel = tblPesananMenu.convertRowIndexToModel(barisTampil);
        if (barisModel >= 0 && barisModel < keranjangMenu.size()) {
            keranjangMenu.remove(barisModel);
            muatUlangTabelKeranjang();
            perbaruiTotal();
        }
    }

    private void muatUlangTabelKeranjang() {
        DefaultTableModel model = (DefaultTableModel) tblPesananMenu.getModel();
        model.setRowCount(0);
        for (DetailReservasi item : keranjangMenu) {
            model.addRow(new Object[]{
                item.getNamaMenu(),
                FormatRupiah.keRupiah(item.getHargaSatuan()),
                item.getJumlah(),
                FormatRupiah.keRupiah(item.getSubtotal())
            });
        }
    }

    private void perbaruiTotal() {
        int total = 0;
        int idxSesi = getIndeksSesiTerpilih();
        if (idxSesi >= 0) {
            total += daftarWaktu.get(idxSesi).getBiaya();
        }
        for (DetailReservasi item : keranjangMenu) {
            total += item.getSubtotal();
        }
        jLabel9.setText("TOTAL: " + FormatRupiah.keRupiah(total));
    }

    private void simpanReservasi() {
        User aktif = Sesi.penggunaAktif;
        if (aktif == null || aktif.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Sesi pengguna tidak ditemukan. Silakan login ulang.");
            return;
        }

        Date tanggal = FormatTanggal.dariTeks(lblTanggal.getText());
        if (tanggal == null) {
            JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan yyyy-MM-dd.");
            lblTanggal.requestFocus();
            return;
        }
        if (isTanggalKurangDariSekarang(tanggal)) {
            JOptionPane.showMessageDialog(
                    this,
                    PESAN_TANGGAL_KURANG,
                    "Peringatan Tanggal",
                    JOptionPane.WARNING_MESSAGE
            );
            lblTanggal.requestFocus();
            return;
        }

        int idxSesi = getIndeksSesiTerpilih();
        if (idxSesi < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih sesi waktu terlebih dahulu.");
            return;
        }

        int idxMeja = cmcMeja.getSelectedIndex();
        if (idxMeja < 0 || idxMeja >= daftarMejaTersedia.size()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih meja yang tersedia.");
            return;
        }

        Waktu sesiDipilih = daftarWaktu.get(idxSesi);
        Meja mejaDipilih = daftarMejaTersedia.get(idxMeja);

        Reservasi reservasiBaru = new Reservasi();
        reservasiBaru.setUserId(aktif.getId());
        reservasiBaru.setMejaId(mejaDipilih.getId());
        reservasiBaru.setSlotId(sesiDipilih.getId());
        reservasiBaru.setTanggal(tanggal);

        String pesanError = reservasiDAO.simpanReservasi(reservasiBaru, keranjangMenu);
        if (pesanError != null) {
            JOptionPane.showMessageDialog(this, pesanError, "Gagal Menyimpan", JOptionPane.WARNING_MESSAGE);
            sinkronkanStatusJadwal();
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Reservasi #" + reservasiBaru.getId() + " berhasil disimpan!\n"
                + "Total Bayar: " + FormatRupiah.keRupiah(reservasiBaru.getTotalHarga()),
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
        );

        keranjangMenu.clear();
        muatUlangTabelKeranjang();
        sinkronkanStatusJadwal();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        pnlJadwal = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        lblTanggal = new javax.swing.JTextField();
        cmcSesi = new javax.swing.JComboBox<>();
        cmcMeja = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        cmcMenu = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        spnQty = new javax.swing.JSpinner();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPesananMenu = new javax.swing.JTable();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        btnTambahPesanan = new javax.swing.JButton();
        btnHapusPesanan = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(1150, 650));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Pesan Meja & Pre-Order  Menu");

        pnlJadwal.setPreferredSize(new java.awt.Dimension(460, 470));

        jLabel2.setText("Tanggal (yyyy-MM-dd):");

        jLabel4.setText("Sesi Waktu:");

        jLabel5.setText("Meja Tersedia:");

        lblTanggal.addActionListener(this::lblTanggalActionPerformed);

        javax.swing.GroupLayout pnlJadwalLayout = new javax.swing.GroupLayout(pnlJadwal);
        pnlJadwal.setLayout(pnlJadwalLayout);
        pnlJadwalLayout.setHorizontalGroup(
            pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlJadwalLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(cmcSesi, 0, 240, Short.MAX_VALUE)
                        .addComponent(cmcMeja, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(lblTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(55, Short.MAX_VALUE))
        );
        pnlJadwalLayout.setVerticalGroup(
            pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlJadwalLayout.createSequentialGroup()
                .addGap(96, 96, 96)
                .addGroup(pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(lblTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmcSesi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlJadwalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmcMeja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(272, Short.MAX_VALUE))
        );

        jPanel1.setPreferredSize(new java.awt.Dimension(580, 470));

        jLabel7.setText("Menu:");

        cmcMenu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel8.setText("Qty:");

        tblPesananMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Menu", "Harga", "Qty", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPesananMenu);

        jButton2.setText("Simpan");

        jButton3.setText("Keluar");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("TOTAL: Rp -");

        btnTambahPesanan.setText("Tambah Pesanan");

        btnHapusPesanan.setText("Hapus Pesanan");
        btnHapusPesanan.addActionListener(this::btnHapusPesananActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnTambahPesanan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnHapusPesanan))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 483, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(18, 18, 18)
                        .addComponent(cmcMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(spnQty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2)
                        .addGap(18, 18, 18)
                        .addComponent(jButton3)))
                .addContainerGap(79, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cmcMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(spnQty, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahPesanan)
                    .addComponent(btnHapusPesanan))
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jButton2)
                    .addComponent(jButton3))
                .addContainerGap(69, Short.MAX_VALUE))
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("1. Pilih Jadwal & Meja");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("2. Pre-Order Menu");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel3))))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(41, 41, 41)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(91, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lblTanggalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lblTanggalActionPerformed
        sinkronkanStatusJadwal();
    }//GEN-LAST:event_lblTanggalActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        dispose();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void btnHapusPesananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusPesananActionPerformed
        hapusItemDariKeranjang();
    }//GEN-LAST:event_btnHapusPesananActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new PesanMeja().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapusPesanan;
    private javax.swing.JButton btnTambahPesanan;
    private javax.swing.JComboBox<String> cmcMeja;
    private javax.swing.JComboBox<String> cmcMenu;
    private javax.swing.JComboBox<String> cmcSesi;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField lblTanggal;
    private javax.swing.JPanel pnlJadwal;
    private javax.swing.JSpinner spnQty;
    private javax.swing.JTable tblPesananMenu;
    // End of variables declaration//GEN-END:variables
}

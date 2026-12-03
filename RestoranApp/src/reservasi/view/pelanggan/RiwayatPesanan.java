/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package reservasi.view.pelanggan;

import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import reservasi.dao.ReservasiDAO;
import reservasi.dao.WaktuDAO;
import reservasi.model.Meja;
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
public class RiwayatPesanan extends javax.swing.JFrame {

    private static final DateTimeFormatter FORMAT_INPUT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReservasiDAO reservasiDAO = new ReservasiDAO();
    private final WaktuDAO waktuDAO = new WaktuDAO();

    private DefaultTableModel modelTabel;
    private List<Reservasi> daftarPesanan = new ArrayList<>();
    private Reservasi pesananTerpilih;
    private boolean sedangMemuatForm = false;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RiwayatPesanan.class.getName());

    /**
     * Creates new form RiwayatPesanan
     */
    public RiwayatPesanan() {
        initComponents();
        inisialisasiForm();
    }

    private void inisialisasiForm() {
        sedangMemuatForm = true;
        setTitle("Riwayat Pesanan");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        siapkanTabel();
        siapkanComboSesi();
        pasangEvent();
        muatDataRiwayat();
        sedangMemuatForm = false;
        sinkronkanFormEdit();
    }

    private void siapkanTabel() {
        String[] kolom = {"ID", "Tanggal", "Meja", "Sesi", "Status", "Total"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jTable1.setModel(modelTabel);
    }

    private void siapkanComboSesi() {
        DefaultComboBoxModel<Waktu> modelSesi = new DefaultComboBoxModel<>();
        for (Waktu waktu : waktuDAO.getAll()) {
            modelSesi.addElement(waktu);
        }
        @SuppressWarnings("unchecked")
        JComboBox<Waktu> cmbSesi = (JComboBox<Waktu>) (JComboBox<?>) jComboBox1;
        cmbSesi.setModel(modelSesi);
        cmbSesi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Waktu waktu) {
                    setText(waktu.getNamaSesi() != null ? waktu.getNamaSesi() : ("Sesi #" + waktu.getId()));
                }
                return this;
            }
        });

        @SuppressWarnings("unchecked")
        JComboBox<Meja> cmbMeja = (JComboBox<Meja>) (JComboBox<?>) jComboBox2;
        cmbMeja.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Meja meja) {
                    setText(meja.getNomorMeja() != null ? meja.getNomorMeja() : ("Meja #" + meja.getId()));
                }
                return this;
            }
        });
    }

    private void pasangEvent() {
        jTable1.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                sinkronkanFormEdit();
            }
        });
        jTextField1.addActionListener(evt -> {
            if (!sedangMemuatForm) {
                perbaruiPilihanMejaTersedia();
            }
        });
        jComboBox1.addActionListener(evt -> {
            if (!sedangMemuatForm) {
                perbaruiPilihanMejaTersedia();
            }
        });
        jButton1.addActionListener(evt -> batalkanPesananTerpilih());
        jButton2.addActionListener(evt -> dispose());
        jButton3.addActionListener(evt -> simpanPerubahanJadwal());
    }

    private void muatDataRiwayat() {
        modelTabel.setRowCount(0);
        daftarPesanan = new ArrayList<>();
        pesananTerpilih = null;

        User pengguna = Sesi.penggunaAktif;
        if (pengguna == null || pengguna.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Sesi pengguna tidak ditemukan. Silakan login ulang.");
            return;
        }

        daftarPesanan = reservasiDAO.ambilBerdasarkanUser(pengguna.getId());
        for (Reservasi r : daftarPesanan) {
            Object[] baris = {
                r.getId(),
                FormatTanggal.keTeksSingkat(r.getTanggal()),
                r.getNomorMeja() != null ? r.getNomorMeja() : ("Meja #" + r.getMejaId()),
                r.getNamaSesi() != null ? r.getNamaSesi() : ("Slot #" + r.getSlotId()),
                r.getStatus(),
                FormatRupiah.keRupiah(r.getTotalHarga())
            };
            modelTabel.addRow(baris);
        }
    }

    private void sinkronkanFormEdit() {
        int barisTampil = jTable1.getSelectedRow();
        if (barisTampil == -1) {
            pesananTerpilih = null;
            jTextField1.setText("");
            aturAktifKontrolEdit(false);
            return;
        }

        int barisModel = jTable1.convertRowIndexToModel(barisTampil);
        int idPesanan = Integer.parseInt(modelTabel.getValueAt(barisModel, 0).toString());
        pesananTerpilih = cariPesananById(idPesanan);

        if (pesananTerpilih == null) {
            jTextField1.setText("");
            aturAktifKontrolEdit(false);
            return;
        }

        boolean bisaDiubah = "aktif".equalsIgnoreCase(pesananTerpilih.getStatus())
                && !tanggalSudahLewat(pesananTerpilih.getTanggal());

        jButton1.setEnabled("aktif".equalsIgnoreCase(pesananTerpilih.getStatus()));
        aturAktifKontrolEdit(bisaDiubah);

        if (pesananTerpilih.getTanggal() != null) {
            LocalDate tglLokal = pesananTerpilih.getTanggal().toLocalDate();
            if (tglLokal.isBefore(LocalDate.now())) {
                tglLokal = LocalDate.now();
            }
            sedangMemuatForm = true;
            jTextField1.setText(tglLokal.format(FORMAT_INPUT_TANGGAL));
            pilihSesiById(pesananTerpilih.getSlotId());
            sedangMemuatForm = false;
            perbaruiPilihanMejaTersedia();
            pilihMejaById(pesananTerpilih.getMejaId());
        } else {
            jTextField1.setText("");
        }
    }

    private void aturAktifKontrolEdit(boolean aktif) {
        if (!aktif) {
            jButton1.setEnabled(false);
        }
        jTextField1.setEnabled(aktif);
        jComboBox1.setEnabled(aktif);
        jComboBox2.setEnabled(aktif);
        jButton3.setEnabled(aktif);
    }

    private void perbaruiPilihanMejaTersedia() {
        @SuppressWarnings("unchecked")
        JComboBox<Waktu> cmbSesi = (JComboBox<Waktu>) (JComboBox<?>) jComboBox1;
        @SuppressWarnings("unchecked")
        JComboBox<Meja> cmbMeja = (JComboBox<Meja>) (JComboBox<?>) jComboBox2;

        Waktu waktuDipilih = (cmbSesi.getSelectedItem() instanceof Waktu w) ? w : null;
        LocalDate tanggalDipilih = parseTanggalTextField(false);
        Meja mejaSebelumnya = (cmbMeja.getSelectedItem() instanceof Meja m) ? m : null;

        DefaultComboBoxModel<Meja> modelMeja = new DefaultComboBoxModel<>();
        if (waktuDipilih != null && tanggalDipilih != null) {
            int kecualiId = (pesananTerpilih != null) ? pesananTerpilih.getId() : 0;
            List<Meja> tersedia = reservasiDAO.ambilMejaTersedia(
                    java.sql.Date.valueOf(tanggalDipilih),
                    waktuDipilih.getId(),
                    kecualiId
            );
            for (Meja meja : tersedia) {
                modelMeja.addElement(meja);
            }
        }
        cmbMeja.setModel(modelMeja);
        if (mejaSebelumnya != null) {
            pilihMejaById(mejaSebelumnya.getId());
        }
    }

    private void batalkanPesananTerpilih() {
        User pengguna = Sesi.penggunaAktif;
        if (pengguna == null || pengguna.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Sesi pengguna tidak ditemukan. Silakan login ulang.");
            return;
        }
        if (pesananTerpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan terlebih dahulu.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin membatalkan pesanan #" + pesananTerpilih.getId() + "?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        boolean berhasil = reservasiDAO.batalkan(pesananTerpilih.getId(), pengguna.getId());
        if (!berhasil) {
            JOptionPane.showMessageDialog(this, "Gagal membatalkan pesanan.", "Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Pesanan berhasil dibatalkan.");
        muatDataRiwayat();
        sinkronkanFormEdit();
    }

    private void simpanPerubahanJadwal() {
        User pengguna = Sesi.penggunaAktif;
        if (pengguna == null || pengguna.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Sesi pengguna tidak ditemukan. Silakan login ulang.");
            return;
        }
        if (pesananTerpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang ingin diubah jadwalnya terlebih dahulu.");
            return;
        }

        LocalDate tanggalBaru = parseTanggalTextField(true);
        if (tanggalBaru == null) {
            return;
        }
        if (tanggalBaru.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Masukkan Tanggal yang benar!.");
            jTextField1.requestFocus();
            return;
        }

        @SuppressWarnings("unchecked")
        JComboBox<Waktu> cmbSesi = (JComboBox<Waktu>) (JComboBox<?>) jComboBox1;
        @SuppressWarnings("unchecked")
        JComboBox<Meja> cmbMeja = (JComboBox<Meja>) (JComboBox<?>) jComboBox2;

        Waktu sesiBaru = (Waktu) cmbSesi.getSelectedItem();
        Meja mejaBaru = (Meja) cmbMeja.getSelectedItem();
        if (sesiBaru == null || mejaBaru == null) {
            JOptionPane.showMessageDialog(this, "Pilih sesi dan meja terlebih dahulu.");
            return;
        }

        String pesanError = reservasiDAO.ubahJadwal(
                pesananTerpilih.getId(),
                pengguna.getId(),
                mejaBaru.getId(),
                sesiBaru.getId(),
                java.sql.Date.valueOf(tanggalBaru)
        );
        if (pesanError != null) {
            JOptionPane.showMessageDialog(this, pesanError, "Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Jadwal pesanan berhasil diperbarui!");
        muatDataRiwayat();
        sinkronkanFormEdit();
    }

    private LocalDate parseTanggalTextField(boolean tampilkanPesan) {
        String teks = jTextField1.getText() != null ? jTextField1.getText().trim() : "";
        if (teks.isEmpty()) {
            if (tampilkanPesan) {
                JOptionPane.showMessageDialog(this, "Tanggal tidak boleh kosong (format dd/MM/yyyy atau yyyy-MM-dd).");
                jTextField1.requestFocus();
            }
            return null;
        }
        try {
            return LocalDate.parse(teks, FORMAT_INPUT_TANGGAL);
        } catch (DateTimeParseException ex) {
            try {
                return LocalDate.parse(teks);
            } catch (DateTimeParseException ex2) {
                if (tampilkanPesan) {
                    JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan dd/MM/yyyy atau yyyy-MM-dd.");
                    jTextField1.requestFocus();
                }
                return null;
            }
        }
    }

    private boolean tanggalSudahLewat(java.sql.Date tanggal) {
        return tanggal != null && tanggal.toLocalDate().isBefore(LocalDate.now());
    }

    private Reservasi cariPesananById(int id) {
        for (Reservasi r : daftarPesanan) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    private void pilihSesiById(int slotId) {
        @SuppressWarnings("unchecked")
        JComboBox<Waktu> cmbSesi = (JComboBox<Waktu>) (JComboBox<?>) jComboBox1;
        for (int i = 0; i < cmbSesi.getItemCount(); i++) {
            Waktu item = cmbSesi.getItemAt(i);
            if (item != null && item.getId() == slotId) {
                cmbSesi.setSelectedIndex(i);
                return;
            }
        }
    }

    private void pilihMejaById(int mejaId) {
        @SuppressWarnings("unchecked")
        JComboBox<Meja> cmbMeja = (JComboBox<Meja>) (JComboBox<?>) jComboBox2;
        for (int i = 0; i < cmbMeja.getItemCount(); i++) {
            Meja item = cmbMeja.getItemAt(i);
            if (item != null && item.getId() == mejaId) {
                cmbMeja.setSelectedIndex(i);
                return;
            }
        }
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
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jButton3 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(800, 590));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Riwayat Transaksi");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tanggal", "Meja", "Sesi", "Status", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jButton1.setText("Batalkan Pesanan");

        jButton2.setText("Keluar");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Ubah Jadwal Pesanan");

        jLabel3.setText("Tanggal:");

        jLabel4.setText("Sesi:");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel5.setText("Meja:");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jButton3.setText("Simpan");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel1)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton1)
                            .addGap(18, 18, 18)
                            .addComponent(jButton2))
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addGap(52, 52, 52)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                            .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jComboBox2, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jTextField1))))
                .addContainerGap(186, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addComponent(jButton3)
                .addContainerGap(69, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
        java.awt.EventQueue.invokeLater(() -> new RiwayatPesanan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}

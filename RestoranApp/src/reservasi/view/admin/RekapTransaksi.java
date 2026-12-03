/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package reservasi.view.admin;

import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import reservasi.dao.DetailReservasiDAO;
import reservasi.dao.ReservasiDAO;
import reservasi.model.DetailReservasi;
import reservasi.model.Reservasi;
import reservasi.util.FormatRupiah;
import reservasi.util.FormatTanggal;

/**
 *
 * @author ricor
 */
public class RekapTransaksi extends javax.swing.JFrame {

    private final ReservasiDAO reservasiDAO = new ReservasiDAO();
    private final DetailReservasiDAO detailReservasiDAO = new DetailReservasiDAO();

    private DefaultTableModel modelTabel;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RekapTransaksi.class.getName());

    /**
     * Creates new form RekapTransaksi
     */
    public RekapTransaksi() {
        initComponents();

        setTitle("Rekap Transaksi Reservasi");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        siapkanKomponenDesign();
        pasangEvent();
        tampilDataRekap();
    }

    // Menyiapkan isi combo filter dan struktur kolom tabel pada komponen Design view
    private void siapkanKomponenDesign() {
        jComboBox1.setModel(new DefaultComboBoxModel<>(new String[]{"Semua", "aktif", "selesai", "dibatalkan"}));
        jComboBox1.setSelectedIndex(0);

        String[] kolom = {"ID", "Tanggal", "Pelanggan", "Meja", "Sesi", "Status", "Total"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jTable1.setModel(modelTabel);
    }

    // Menghubungkan event komponen Design view
    private void pasangEvent() {
        jComboBox1.addActionListener(evt -> tampilDataRekap());
        jButton1.addActionListener(evt -> lihatDetailReservasiTerpilih());
        jButton2.addActionListener(evt -> dispose());
    }

    // Mengambil data reservasi dari DAO dan menghitung ringkasan transaksi
    private void tampilDataRekap() {
        if (modelTabel == null) {
            return;
        }
        modelTabel.setRowCount(0);

        String filter = (jComboBox1.getSelectedItem() != null)
                ? jComboBox1.getSelectedItem().toString()
                : "Semua";

        List<Reservasi> daftar = reservasiDAO.ambilSemua();
        int totalPendapatan = 0;
        int jumlahTampil = 0;

        for (Reservasi r : daftar) {
            boolean cocok = "Semua".equalsIgnoreCase(filter)
                    || (r.getStatus() != null && filter.equalsIgnoreCase(r.getStatus()));
            if (!cocok) {
                continue;
            }

            Object[] baris = {
                r.getId(),
                FormatTanggal.keTeksSingkat(r.getTanggal()),
                r.getNamaPelanggan() != null ? r.getNamaPelanggan() : ("User #" + r.getUserId()),
                r.getNomorMeja() != null ? r.getNomorMeja() : ("Meja #" + r.getMejaId()),
                r.getNamaSesi() != null ? r.getNamaSesi() : ("Slot #" + r.getSlotId()),
                r.getStatus(),
                FormatRupiah.keRupiah(r.getTotalHarga())
            };
            modelTabel.addRow(baris);
            jumlahTampil++;

            if (!"dibatalkan".equalsIgnoreCase(r.getStatus())) {
                totalPendapatan += r.getTotalHarga();
            }
        }

        jLabel3.setText("Total Reservasi: " + jumlahTampil);
        jLabel4.setText("Total Pendapatan: " + FormatRupiah.keRupiah(totalPendapatan));
    }

    // Menampilkan rincian menu pre-order pada reservasi yang dipilih di tabel
    private void lihatDetailReservasiTerpilih() {
        int barisTampil = jTable1.getSelectedRow();
        if (barisTampil == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris reservasi terlebih dahulu.");
            return;
        }

        int barisModel = jTable1.convertRowIndexToModel(barisTampil);
        int reservasiId = Integer.parseInt(modelTabel.getValueAt(barisModel, 0).toString());
        List<DetailReservasi> detailList = detailReservasiDAO.ambilBerdasarkanReservasi(reservasiId);

        if (detailList.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Reservasi #" + reservasiId + " tidak memiliki item menu pre-order.",
                    "Detail Menu",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int totalMenu = 0;
        StringBuilder sb = new StringBuilder("Rincian Menu Reservasi #" + reservasiId + ":\n\n");
        for (DetailReservasi d : detailList) {
            String nama = (d.getNamaMenu() != null && !d.getNamaMenu().isEmpty())
                    ? d.getNamaMenu()
                    : ("Menu #" + d.getMenuId());
            sb.append("- ")
                    .append(nama)
                    .append(" x")
                    .append(d.getJumlah())
                    .append(" = ")
                    .append(FormatRupiah.keRupiah(d.getSubtotal()))
                    .append("\n");
            totalMenu += d.getSubtotal();
        }

        sb.append("\nTotal Menu: ").append(FormatRupiah.keRupiah(totalMenu));

        JOptionPane.showMessageDialog(this, sb.toString(), "Detail Menu", JOptionPane.INFORMATION_MESSAGE);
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
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(700, 640));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Rekap Transaksi");

        jLabel2.setText("Filter Status:");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jButton1.setText("Lihat Detail Menu");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Keluar");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tanggal", "Pelanggan", "Meja", "Sesi", "Status", "Total"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel1Layout.createSequentialGroup()
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 663, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 439, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Total Reservasi: 0");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("Total Pendapatan: Rp 0");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(103, 103, 103)
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton1)
                                .addGap(61, 61, 61)
                                .addComponent(jButton2)
                                .addGap(8, 8, 8)))
                        .addContainerGap(25, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addContainerGap(58, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new RekapTransaksi().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}

package reservasi.view.admin;

import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import reservasi.dao.MenuDAO;
import reservasi.model.Menu;
import reservasi.util.FormatRupiah;

/**
 *
 * @author ricor
 */
public class KelolaMenu extends javax.swing.JFrame {

    private final MenuDAO menuDAO = new MenuDAO();
    private int idDipilih = 0;
    private DefaultTableModel modelTabel;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(KelolaMenu.class.getName());

    /**
     * Creates new form KelolaMenu
     */
    public KelolaMenu() {
        initComponents();

        // Pusatkan jendela dan tutup form ini saja saat ditekan X
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        // Pasang event listener tombol dan tabel
        pasangEvent();

        // Siapkan tabel, tampilkan data dari database, lalu kosongkan input
        siapkanTabel();
        tampilData();
        kosongkanInput();
    }

    // Menghubungkan event klik tombol dan klik baris tabel
    private void pasangEvent() {
        btnTambah.addActionListener(evt -> btnTambahActionPerformed(evt));
        btnUbah.addActionListener(evt -> btnUbahActionPerformed(evt));
        btnHapus.addActionListener(evt -> btnHapusActionPerformed(evt));
        btnBersihkan.addActionListener(evt -> btnBersihkanActionPerformed(evt));
        jButton1.addActionListener(evt -> dispose());

        tblMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMenuMouseClicked(evt);
            }
        });
    }

    // Event handler tombol Tambah
    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {
        if (!cekInputValid()) {
            return;
        }

        Menu menuBaru = ambilDataForm(0);
        if (menuDAO.insert(menuBaru)) {
            JOptionPane.showMessageDialog(this, "Data menu berhasil ditambah.");
            tampilData();
            kosongkanInput();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambah data menu.");
        }
    }

    // Event handler tombol Ubah
    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {
        if (idDipilih == 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih data menu di tabel terlebih dahulu.");
            return;
        }
        if (!cekInputValid()) {
            return;
        }

        Menu menuDiubah = ambilDataForm(idDipilih);
        if (menuDAO.update(menuDiubah)) {
            JOptionPane.showMessageDialog(this, "Data menu berhasil diubah.");
            tampilData();
            kosongkanInput();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data menu.");
        }
    }

    // Event handler tombol Hapus
    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        if (idDipilih == 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih data menu di tabel terlebih dahulu.");
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus menu ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (jawab == JOptionPane.YES_OPTION) {
            if (menuDAO.delete(idDipilih)) {
                JOptionPane.showMessageDialog(this, "Data menu berhasil dihapus.");
                tampilData();
                kosongkanInput();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus menu (mungkin sedang dipakai di data lain).");
            }
        }
    }

    // Event handler tombol Bersihkan
    private void btnBersihkanActionPerformed(java.awt.event.ActionEvent evt) {
        kosongkanInput();
    }

    // Event handler saat baris tabel diklik
    private void tblMenuMouseClicked(java.awt.event.MouseEvent evt) {
        int barisTampil = tblMenu.getSelectedRow();
        if (barisTampil == -1) {
            return;
        }

        int barisModel = tblMenu.convertRowIndexToModel(barisTampil);
        int id = Integer.parseInt(modelTabel.getValueAt(barisModel, 0).toString());
        Menu m = menuDAO.getById(id);

        if (m != null) {
            idDipilih = m.getId();
            txtNamaMenu.setText(m.getNamaMenu());
            cmbKategori.setSelectedItem(m.getKategori());
            txtHarga.setText(String.valueOf(m.getHarga()));
            cmbStatus.setSelectedItem(m.getStatus());

            // Saat baris dipilih, aktifkan Ubah & Hapus dan nonaktifkan Tambah
            btnTambah.setEnabled(false);
            btnUbah.setEnabled(true);
            btnHapus.setEnabled(true);
        }
    }

    // Menyiapkan judul kolom tabel dan mencegah edit langsung di sel tabel
    private void siapkanTabel() {
        String[] judulKolom = {"ID", "Nama Menu", "Kategori", "Harga", "Status"};
        modelTabel = new DefaultTableModel(judulKolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tblMenu.setModel(modelTabel);
    }

    // Mengambil data dari MenuDAO lalu menampilkannya ke JTable
    private void tampilData() {
        modelTabel.setRowCount(0);
        List<Menu> daftarMenu = menuDAO.getAll();

        for (Menu m : daftarMenu) {
            Object[] baris = {
                m.getId(),
                m.getNamaMenu(),
                m.getKategori(),
                FormatRupiah.keRupiah(m.getHarga()),
                m.getStatus()
            };
            modelTabel.addRow(baris);
        }

        lblTotalMenu.setText("Total Menu: " + modelTabel.getRowCount());
    }

    // Mengosongkan input dan mengembalikan tombol ke mode tambah
    private void kosongkanInput() {
        idDipilih = 0;
        txtNamaMenu.setText("");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        txtHarga.setText("");
        if (cmbStatus.getItemCount() > 0) {
            cmbStatus.setSelectedIndex(0);
        }
        tblMenu.clearSelection();

        btnTambah.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        txtNamaMenu.requestFocus();
    }

    // Mengecek apakah nama menu dan harga valid
    private boolean cekInputValid() {
        String nama = txtNamaMenu.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama menu tidak boleh kosong.");
            txtNamaMenu.requestFocus();
            return false;
        }

        String teksHarga = txtHarga.getText().trim();
        int harga = FormatRupiah.keAngka(teksHarga);
        if (teksHarga.isEmpty() || harga <= 0) {
            JOptionPane.showMessageDialog(this, "Harga harus diisi angka lebih dari 0.");
            txtHarga.requestFocus();
            return false;
        }

        return true;
    }

    // Membungkus nilai dari form input menjadi objek Menu
    private Menu ambilDataForm(int id) {
        Menu m = new Menu();
        m.setId(id);
        m.setNamaMenu(txtNamaMenu.getText().trim());
        m.setKategori(cmbKategori.getSelectedItem() != null ? cmbKategori.getSelectedItem().toString() : "makanan");
        m.setHarga(FormatRupiah.keAngka(txtHarga.getText().trim()));
        m.setStatus(cmbStatus.getSelectedItem() != null ? cmbStatus.getSelectedItem().toString() : "tersedia");
        return m;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        lblNamaMenu = new javax.swing.JLabel();
        lblKategori = new javax.swing.JLabel();
        lblHarga = new javax.swing.JLabel();
        txtNamaMenu = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        jSeparator1 = new javax.swing.JSeparator();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        txtHarga = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jSeparator2 = new javax.swing.JSeparator();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMenu = new javax.swing.JTable();
        lblTotalMenu = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        lblJudul.setText("Kelola Menu");

        lblNamaMenu.setText("Nama Menu:");

        lblKategori.setText("Kategori:");

        lblHarga.setText("Harga (Rp):");

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "makanan", "minuman", "dessert" }));

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        txtHarga.addActionListener(this::txtHargaActionPerformed);

        lblStatus.setText("Status:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "tersedia", "habis" }));
        cmbStatus.addActionListener(this::cmbStatusActionPerformed);

        tblMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Nama Menu", "Kategori", "Harga", "Status"
            }
        ));
        jScrollPane2.setViewportView(tblMenu);

        lblTotalMenu.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblTotalMenu.setText("Total Menu: 4");

        jButton1.setText("Keluar");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator2)
            .addComponent(jSeparator1)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addComponent(lblJudul, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNamaMenu)
                            .addComponent(txtNamaMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKategori)
                            .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblHarga)
                            .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblStatus)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnTambah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnBersihkan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton1))))
                    .addComponent(lblTotalMenu))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNamaMenu)
                    .addComponent(lblKategori)
                    .addComponent(lblHarga)
                    .addComponent(lblStatus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNamaMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersihkan)
                    .addComponent(txtHarga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addGap(18, 18, 18)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalMenu)
                .addGap(0, 19, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtHargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHargaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHargaActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new KelolaMenu().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JButton jButton1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblNamaMenu;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotalMenu;
    private javax.swing.JTable tblMenu;
    private javax.swing.JTextField txtHarga;
    private javax.swing.JTextField txtNamaMenu;
    // End of variables declaration//GEN-END:variables
}

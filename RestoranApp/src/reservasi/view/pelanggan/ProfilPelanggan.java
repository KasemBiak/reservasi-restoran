/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package reservasi.view.pelanggan;

import java.util.Arrays;
import javax.swing.JOptionPane;
import reservasi.dao.UserDAO;
import reservasi.model.User;
import reservasi.util.Sesi;

/**
 *
 * @author ricor
 */
public class ProfilPelanggan extends javax.swing.JFrame {

    private final UserDAO userDAO = new UserDAO();
    private User penggunaAktif;
    private char karakterSensorAwal;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ProfilPelanggan.class.getName());

    /**
     * Creates new form ProfilPelanggan
     */
    public ProfilPelanggan() {
        initComponents();
        inisialisasiForm();
    }

    private void inisialisasiForm() {
        setTitle("Profil Saya");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        karakterSensorAwal = txtUbahPassword.getEchoChar();
        pasangEvent();
        muatDataProfil();
    }

    private void pasangEvent() {
        jButton1.addActionListener(evt -> simpanProfil());
        jButton2.addActionListener(evt -> dispose());
        chkLihatPassword.addActionListener(evt -> toggleLihatPassword());
    }

    private void toggleLihatPassword() {
        if (chkLihatPassword.isSelected()) {
            txtUbahPassword.setEchoChar((char) 0);
        } else {
            txtUbahPassword.setEchoChar(karakterSensorAwal);
        }
    }

    private void muatDataProfil() {
        penggunaAktif = Sesi.penggunaAktif;
        if (penggunaAktif == null) {
            lblUsername.setText("-");
            lblRole.setText("-");
            txtUsername.setText("");
            txtNama.setText("");
            txtUbahPassword.setText("");
            txtNoHp.setText("");
            chkLihatPassword.setSelected(false);
            txtUbahPassword.setEchoChar(karakterSensorAwal);
            jButton1.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Sesi pengguna tidak ditemukan. Silakan login ulang.");
            return;
        }

        jButton1.setEnabled(true);
        String usernameTampil = penggunaAktif.getUsername() != null ? penggunaAktif.getUsername() : "";
        String passwordTampil = penggunaAktif.getPassword() != null ? penggunaAktif.getPassword() : "";
        lblUsername.setText(usernameTampil.isEmpty() ? "-" : usernameTampil);
        lblRole.setText(penggunaAktif.getRole() != null ? penggunaAktif.getRole() : "-");
        txtUsername.setText(usernameTampil);
        txtNama.setText(penggunaAktif.getNama() != null ? penggunaAktif.getNama() : "");
        txtUbahPassword.setText(passwordTampil);
        txtNoHp.setText(penggunaAktif.getNoHp() != null ? penggunaAktif.getNoHp() : "");
        chkLihatPassword.setSelected(false);
        txtUbahPassword.setEchoChar(karakterSensorAwal);
    }

    private void simpanProfil() {
        if (penggunaAktif == null || penggunaAktif.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Sesi pengguna tidak ditemukan. Silakan login ulang.");
            return;
        }

        String usernameBaru = txtUsername.getText().trim();
        String namaBaru = txtNama.getText().trim();
        String noHpBaru = txtNoHp.getText().trim();

        char[] rawPassword = txtUbahPassword.getPassword();
        String passwordInput = new String(rawPassword).trim();
        Arrays.fill(rawPassword, '\0');

        if (usernameBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong.");
            txtUsername.requestFocus();
            return;
        }

        if (!usernameBaru.matches("[a-zA-Z0-9._]{3,30}")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username minimal 3 karakter (hanya huruf, angka, titik, atau underscore)."
            );
            txtUsername.requestFocus();
            return;
        }

        if (namaBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong.");
            txtNama.requestFocus();
            return;
        }

        String passwordLama = penggunaAktif.getPassword() != null ? penggunaAktif.getPassword() : "";
        String passwordFinal;
        if (passwordInput.isEmpty()) {
            passwordFinal = passwordLama;
        } else {
            if (!passwordInput.equals(passwordLama) && passwordInput.length() < 6) {
                JOptionPane.showMessageDialog(this, "Password baru minimal 6 karakter.");
                txtUbahPassword.requestFocus();
                return;
            }
            passwordFinal = passwordInput;
        }

        if (noHpBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No. HP tidak boleh kosong.");
            txtNoHp.requestFocus();
            return;
        }

        if (!noHpBaru.matches("[0-9+\\-\\s]{8,20}")) {
            JOptionPane.showMessageDialog(this, "Format No. HP tidak valid.");
            txtNoHp.requestFocus();
            return;
        }

        User dataUpdate = new User();
        dataUpdate.setId(penggunaAktif.getId());
        dataUpdate.setUsername(usernameBaru);
        dataUpdate.setNama(namaBaru);
        dataUpdate.setPassword(passwordFinal);
        dataUpdate.setNoHp(noHpBaru);
        dataUpdate.setRole(penggunaAktif.getRole());

        boolean berhasil = userDAO.update(dataUpdate);
        if (!berhasil) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memperbarui profil (pastikan username belum digunakan akun lain).",
                    "Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        penggunaAktif.setUsername(usernameBaru);
        penggunaAktif.setNama(namaBaru);
        penggunaAktif.setPassword(passwordFinal);
        penggunaAktif.setNoHp(noHpBaru);
        lblUsername.setText(usernameBaru);
        txtUbahPassword.setText(passwordFinal);
        chkLihatPassword.setSelected(false);
        txtUbahPassword.setEchoChar(karakterSensorAwal);
        if (Sesi.penggunaAktif != null && Sesi.penggunaAktif.getId() == penggunaAktif.getId()) {
            Sesi.penggunaAktif.setUsername(usernameBaru);
            Sesi.penggunaAktif.setNama(namaBaru);
            Sesi.penggunaAktif.setPassword(passwordFinal);
            Sesi.penggunaAktif.setNoHp(noHpBaru);
        }

        JOptionPane.showMessageDialog(
                this,
                "Profil berhasil diperbarui!",
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
        );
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
        jLabel3 = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtUbahPassword = new javax.swing.JPasswordField();
        chkLihatPassword = new javax.swing.JCheckBox();
        jLabel5 = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(400, 400));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Profil Saya");

        jLabel2.setText("Username:");

        jLabel3.setText("Role:");

        lblUsername.setText("-");

        lblRole.setText("-");

        jLabel4.setText("Nama Lengkap:");

        txtNama.addActionListener(this::txtNamaActionPerformed);

        jLabel6.setText("Username:");

        txtUsername.addActionListener(this::txtUsernameActionPerformed);

        jLabel7.setText("Ubah Password:");

        txtUbahPassword.addActionListener(this::txtUbahPasswordActionPerformed);

        chkLihatPassword.setText("Lihat Password");
        chkLihatPassword.addActionListener(this::chkLihatPasswordActionPerformed);

        jLabel5.setText("No. HP:");

        jButton1.setText("Simpan");

        jButton2.setText("Keluar");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(39, 39, 39)
                        .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(108, 108, 108)
                        .addComponent(jButton1)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(jLabel5))
                        .addGap(9, 9, 9)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtUbahPassword)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(chkLihatPassword)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(txtNoHp))))
                .addContainerGap(60, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(17, 17, 17)
                        .addComponent(jLabel6)
                        .addGap(37, 37, 37))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtUbahPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkLihatPassword)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addContainerGap(52, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblUsername)
                            .addComponent(lblRole)))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(lblUsername))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(lblRole))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void txtNamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaActionPerformed

    private void chkLihatPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkLihatPasswordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkLihatPasswordActionPerformed

    private void txtUbahPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUbahPasswordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUbahPasswordActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new ProfilPelanggan().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox chkLihatPassword;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JPasswordField txtUbahPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}

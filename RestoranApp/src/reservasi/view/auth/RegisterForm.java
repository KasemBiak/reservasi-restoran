/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package reservasi.view.auth;

import java.util.Arrays;
import javax.swing.JOptionPane;
import reservasi.dao.UserDAO;
import reservasi.model.User;

/**
 *
 * @author ricor
 */
public class RegisterForm extends javax.swing.JFrame {

    // DAO untuk menyimpan data pelanggan baru ke tabel users
    private final UserDAO userDAO = new UserDAO();
    private char defaultEchoChar;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RegisterForm.class.getName());

    /**
     * Creates new form RegisterForm
     */
    public RegisterForm() {
        initComponents();

        // Simpan karakter sensor bawaan password field (fallback '•' jika 0)
        defaultEchoChar = (lblPassword.getEchoChar() != 0) ? lblPassword.getEchoChar() : '•';

        // Pusatkan jendela dan tutup form ini saja saat tombol close ditekan
        setLocationRelativeTo(null);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        // Pasang event listener tombol lalu kosongkan field awal
        pasangEvent();
        kosongkanForm();
    }

    // Menghubungkan event klik tombol dan checkbox tanpa mengubah initComponents()
    private void pasangEvent() {
        btnDaftar.addActionListener(evt -> btnDaftarActionPerformed(evt));
        btnBatal.addActionListener(evt -> btnBatalActionPerformed(evt));
        jCheckBox1.addActionListener(evt -> perbaruiTampilanPassword());
    }

    // Mengubah tampilan karakter password sesuai status checkbox Lihat Password
    private void perbaruiTampilanPassword() {
        if (jCheckBox1.isSelected()) {
            lblPassword.setEchoChar((char) 0);
        } else {
            lblPassword.setEchoChar(defaultEchoChar);
        }
    }

    // Event handler tombol Daftar
    private void btnDaftarActionPerformed(java.awt.event.ActionEvent evt) {
        if (!cekInputValid()) {
            return;
        }

        User pelangganBaru = ambilDataForm();
        if (userDAO.usernameSudahAda(pelangganBaru.getUsername())) {
            JOptionPane.showMessageDialog(this, "Username sudah digunakan. Silakan pilih username lain.");
            txtUsername.requestFocus();
            return;
        }

        if (userDAO.insert(pelangganBaru)) {
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil! Silakan login menggunakan akun baru.");
            kosongkanForm();
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Pendaftaran gagal. Silakan coba lagi.");
        }
    }

    // Event handler tombol Batal
    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {
        kosongkanForm();
        this.dispose();
    }

    // Mengosongkan semua input pada form pendaftaran
    private void kosongkanForm() {
        txtNama.setText("");
        txtUsername.setText("");
        lblPassword.setText("");
        lblPassword.setEchoChar(defaultEchoChar);
        if (jCheckBox1 != null) {
            jCheckBox1.setSelected(false);
        }
        txtNoHP.setText("");
        txtNama.requestFocus();
    }

    // Mengecek kelengkapan input dan format no. HP sebelum disimpan
    private boolean cekInputValid() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong.");
            txtNama.requestFocus();
            return false;
        }

        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong.");
            txtUsername.requestFocus();
            return false;
        }

        char[] rawPassword = lblPassword.getPassword();
        int panjangPassword = rawPassword.length;
        Arrays.fill(rawPassword, '\0');
        if (panjangPassword == 0) {
            JOptionPane.showMessageDialog(this, "Password tidak boleh kosong.");
            lblPassword.requestFocus();
            return false;
        }

        String noHp = txtNoHP.getText().trim();
        if (noHp.isEmpty() || !noHp.matches("[0-9]{8,15}")) {
            JOptionPane.showMessageDialog(this, "No. HP wajib diisi angka saja (8-15 digit).");
            txtNoHP.requestFocus();
            return false;
        }

        return true;
    }

    // Membungkus data input menjadi objek User dengan role pelanggan
    private User ambilDataForm() {
        char[] rawPassword = lblPassword.getPassword();
        String password = new String(rawPassword);
        Arrays.fill(rawPassword, '\0');

        User u = new User();
        u.setNama(txtNama.getText().trim());
        u.setUsername(txtUsername.getText().trim());
        u.setPassword(password);
        u.setNoHp(txtNoHP.getText().trim());
        u.setRole("pelanggan");
        return u;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lnlNama = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JPasswordField();
        txtNoHP = new javax.swing.JTextField();
        btnBatal = new javax.swing.JButton();
        btnDaftar = new javax.swing.JButton();
        jCheckBox1 = new javax.swing.JCheckBox();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(400, 470));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("REGISTER");

        lnlNama.setText("Nama Lengkap:");

        lblUsername.setText("Username:");

        jLabel3.setText("Password:");

        jLabel4.setText("No. HP:");

        btnBatal.setText("Batal");

        btnDaftar.setText("Register");

        jCheckBox1.setText("Lihat Password");
        jCheckBox1.addActionListener(this::jCheckBox1ActionPerformed);

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addComponent(btnBatal)
                        .addGap(18, 18, 18)
                        .addComponent(btnDaftar)
                        .addContainerGap(58, Short.MAX_VALUE))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlFormLayout.createSequentialGroup()
                                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lnlNama)
                                    .addComponent(lblUsername)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4))
                                .addGap(18, 18, 18)
                                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtNoHP)
                                    .addComponent(txtNama)
                                    .addComponent(txtUsername)
                                    .addComponent(lblPassword)
                                    .addGroup(pnlFormLayout.createSequentialGroup()
                                        .addComponent(jCheckBox1)
                                        .addGap(0, 0, Short.MAX_VALUE)))))
                        .addContainerGap())))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lnlNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(lblPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jCheckBox1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNoHP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(30, 30, 30)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBatal)
                    .addComponent(btnDaftar))
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(59, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        perbaruiTampilanPassword();
    }//GEN-LAST:event_jCheckBox1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new RegisterForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnDaftar;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPasswordField lblPassword;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JLabel lnlNama;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNoHP;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}

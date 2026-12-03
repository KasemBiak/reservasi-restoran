package reservasi;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import reservasi.view.auth.LoginForm;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            aturLookAndFeel();
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }

    private static void aturLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("Gagal mengatur Look and Feel: " + ex.getMessage());
        }
    }
}

package reservasi.config; // Package khusus konfigurasi koneksi database

import java.sql.Connection; // Objek representasi koneksi ke database
import java.sql.DriverManager; // Kelas utama JDBC untuk membuka koneksi database
import java.sql.SQLException; // Menangani error terkait operasi SQL/koneksi

public class Koneksi {

    private static final String URL = "jdbc:mysql://localhost:3306/reservasi_restoran"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASS = "";   // sesuaikan dengan MySQL masing-masing

    private static Connection conn; // Menyimpan koneksi agar bisa dipakai ulang (pola singleton)

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver MySQL tidak ditemukan: " + e.getMessage());
        }
    }

    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL, USER, PASS);
            }
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            conn = null;
        }
        return conn;
    }
}

package reservasi.config; // Package khusus konfigurasi koneksi database

import java.sql.Connection; // Objek representasi koneksi ke database
import java.sql.DriverManager; // Kelas utama JDBC untuk membuka koneksi database
import java.sql.SQLException; // Menangani error terkait operasi SQL/koneksi

public class Koneksi {

    private static final String URL  = "jdbc:mysql://localhost:3306/reservasi_restoran"; // Alamat JDBC, port 3306, dan nama DB
    private static final String USER = "root"; // Username default MySQL lokal
    private static final String PASS = "";   // sesuaikan dengan MySQL masing-masing

    private static Connection conn; // Menyimpan koneksi agar bisa dipakai ulang (pola singleton)

    public static Connection getConnection() { // Method static agar bisa dipanggil tanpa buat objek Koneksi
        try { // Blok pengaman jika terjadi error saat membuka/cek koneksi
            if (conn == null || conn.isClosed()) { // Buat koneksi baru hanya jika belum ada atau sudah tertutup
                conn = DriverManager.getConnection(URL, USER, PASS); // Membuka koneksi ke database MySQL
            }
        } catch (SQLException e) { // Menangkap error bila gagal terhubung ke database
            System.out.println("Koneksi gagal: " + e.getMessage()); // Menampilkan pesan error di Output/Console
        }
        return conn; // Mengembalikan objek Connection ke pemanggil (kelas DAO)
    }
}
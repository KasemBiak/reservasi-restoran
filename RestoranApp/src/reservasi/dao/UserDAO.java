package reservasi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.User;

public class UserDAO {

    // Cek login berdasarkan username dan password
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.login error: Koneksi database gagal.");
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("UserDAO.login error: " + e.getMessage());
        }
        return null;
    }

    // Ambil daftar user berdasarkan role ('admin' atau 'pelanggan')
    public List<User> getByRole(String role) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.getByRole error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("UserDAO.getByRole error: " + e.getMessage());
        }
        return list;
    }

    // Tambah user baru
    public boolean insert(User u) {
        String sql = "INSERT INTO users (nama, username, password, no_hp, role) VALUES (?, ?, ?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.insert error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNama());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getNoHp());
            ps.setString(5, u.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("UserDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    // Ubah username, nama, password, dan no_hp berdasarkan id
    public boolean update(User u) {
        String sql = "UPDATE users SET username = ?, nama = ?, password = ?, no_hp = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.update error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNama());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getNoHp());
            ps.setInt(5, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("UserDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // Hapus user berdasarkan id
    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.delete error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("UserDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    // Cek apakah username sudah dipakai (dipakai saat tambah admin atau registrasi)
    public boolean usernameSudahAda(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.usernameSudahAda error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("UserDAO.usernameSudahAda error: " + e.getMessage());
            return false;
        }
    }

    // Ambil satu user berdasarkan id, null jika tidak ada
    public User ambilBerdasarkanId(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("UserDAO.ambilBerdasarkanId error: Koneksi database gagal.");
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("UserDAO.ambilBerdasarkanId error: " + e.getMessage());
        }
        return null;
    }

    // Admin menghapus admin lain. Return: null jika berhasil, selain itu berisi pesan kesalahan.
    public String hapusAdmin(int idTarget, int idPelaksana) {
        if (idTarget == idPelaksana) {
            return "Kamu tidak bisa menghapus akunmu sendiri.";
        }
        User target = ambilBerdasarkanId(idTarget);
        if (target == null) {
            return "Data admin tidak ditemukan.";
        }
        if (!"admin".equalsIgnoreCase(target.getRole())) {
            return "Akun yang dipilih bukan admin.";
        }
        if (getByRole("admin").size() <= 1) {
            return "Minimal harus ada satu akun admin yang aktif.";
        }
        return delete(idTarget) ? null : "Gagal menghapus admin.";
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("no_hp"),
                rs.getString("role")
        );
    }
}

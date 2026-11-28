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

    // LOGIN: return User kalau cocok, null kalau gagal
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        Connection conn = Koneksi.getConnection();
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

    // READ: user berdasarkan role ("admin" / "member")
    public List<User> getByRole(String role) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id";
        Connection conn = Koneksi.getConnection();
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

    // CREATE (register member / tambah admin)
    public boolean insert(User u) {
        String sql = "INSERT INTO users (nama, username, password, no_hp, role) VALUES (?, ?, ?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNama());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getNoHp());
            ps.setString(5, u.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("UserDAO.insert error: " + e.getMessage()); // mis. username sudah dipakai
            return false;
        }
    }

    // UPDATE data pribadi
    public boolean update(User u) {
        String sql = "UPDATE users SET nama = ?, password = ?, no_hp = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNama());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getNoHp());
            ps.setInt(4, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("UserDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // DELETE (admin menghapus admin lain)
    public boolean delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("UserDAO.delete error: " + e.getMessage());
            return false;
        }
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
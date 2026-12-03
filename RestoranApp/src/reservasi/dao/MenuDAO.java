package reservasi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.Menu;

public class MenuDAO {

    // READ: semua menu
    public List<Menu> getAll() {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM menu ORDER BY id";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MenuDAO.getAll error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("MenuDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    // READ: satu menu berdasarkan id
    public Menu getById(int id) {
        if (id <= 0) {
            return null;
        }
        String sql = "SELECT * FROM menu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MenuDAO.getById error: Koneksi database gagal.");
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
            System.out.println("MenuDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    // CREATE
    public boolean insert(Menu m) {
        if (m == null || m.getNamaMenu() == null || m.getNamaMenu().trim().isEmpty()
                || m.getKategori() == null || m.getKategori().trim().isEmpty() || m.getHarga() < 0) {
            System.out.println("MenuDAO.insert error: Data menu tidak valid.");
            return false;
        }
        String status = (m.getStatus() == null || m.getStatus().trim().isEmpty()) ? "tersedia" : m.getStatus().trim();
        String sql = "INSERT INTO menu (nama_menu, kategori, harga, status) VALUES (?, ?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MenuDAO.insert error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu().trim());
            ps.setString(2, m.getKategori().trim());
            ps.setInt(3, m.getHarga());
            ps.setString(4, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MenuDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    // UPDATE
    public boolean update(Menu m) {
        if (m == null || m.getId() <= 0 || m.getNamaMenu() == null || m.getNamaMenu().trim().isEmpty()
                || m.getKategori() == null || m.getKategori().trim().isEmpty() || m.getHarga() < 0) {
            System.out.println("MenuDAO.update error: Data menu tidak valid.");
            return false;
        }
        String status = (m.getStatus() == null || m.getStatus().trim().isEmpty()) ? "tersedia" : m.getStatus().trim();
        String sql = "UPDATE menu SET nama_menu = ?, kategori = ?, harga = ?, status = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MenuDAO.update error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu().trim());
            ps.setString(2, m.getKategori().trim());
            ps.setInt(3, m.getHarga());
            ps.setString(4, status);
            ps.setInt(5, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MenuDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean delete(int id) {
        if (id <= 0) {
            return false;
        }
        String sql = "DELETE FROM menu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MenuDAO.delete error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // gagal biasanya karena menu sudah dipakai di detail_reservasi (foreign key)
            System.out.println("MenuDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    // Ubah satu baris ResultSet menjadi objek Menu
    private Menu mapRow(ResultSet rs) throws SQLException {
        return new Menu(
                rs.getInt("id"),
                rs.getString("nama_menu"),
                rs.getString("kategori"),
                rs.getInt("harga"),
                rs.getString("status")
        );
    }
}

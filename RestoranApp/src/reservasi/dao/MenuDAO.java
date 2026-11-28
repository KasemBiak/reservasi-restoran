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
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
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
        String sql = "SELECT * FROM menu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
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
        String sql = "INSERT INTO menu (nama_menu, kategori, harga, status) VALUES (?, ?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu());
            ps.setString(2, m.getKategori());
            ps.setInt(3, m.getHarga());
            ps.setString(4, m.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MenuDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    // UPDATE
    public boolean update(Menu m) {
        String sql = "UPDATE menu SET nama_menu = ?, kategori = ?, harga = ?, status = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMenu());
            ps.setString(2, m.getKategori());
            ps.setInt(3, m.getHarga());
            ps.setString(4, m.getStatus());
            ps.setInt(5, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MenuDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean delete(int id) {
        String sql = "DELETE FROM menu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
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
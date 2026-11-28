package reservasi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.Meja;

public class MejaDAO {

    // READ: semua meja
    public List<Meja> getAll() {
        List<Meja> list = new ArrayList<>();
        String sql = "SELECT * FROM meja ORDER BY nomor_meja";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("MejaDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    // READ: satu meja
    public Meja getById(int id) {
        String sql = "SELECT * FROM meja WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("MejaDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    // CREATE
    public boolean insert(Meja m) {
        String sql = "INSERT INTO meja (nomor_meja, kapasitas, status) VALUES (?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNomorMeja());
            ps.setInt(2, m.getKapasitas());
            ps.setString(3, m.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MejaDAO.insert error: " + e.getMessage()); // mis. nomor meja sudah ada
            return false;
        }
    }

    // UPDATE (termasuk mengatur kapasitas dan status aktif/nonaktif)
    public boolean update(Meja m) {
        String sql = "UPDATE meja SET nomor_meja = ?, kapasitas = ?, status = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNomorMeja());
            ps.setInt(2, m.getKapasitas());
            ps.setString(3, m.getStatus());
            ps.setInt(4, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MejaDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean delete(int id) {
        String sql = "DELETE FROM meja WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // gagal kalau meja sudah pernah dipakai di reservasi (foreign key)
            System.out.println("MejaDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    private Meja mapRow(ResultSet rs) throws SQLException {
        return new Meja(
            rs.getInt("id"),
            rs.getString("nomor_meja"),
            rs.getInt("kapasitas"),
            rs.getString("status")
        );
    }
}
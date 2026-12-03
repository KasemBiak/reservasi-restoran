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

    public List<Meja> getAll() {
        List<Meja> list = new ArrayList<>();
        String sql = "SELECT * FROM meja ORDER BY id";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MejaDAO.getAll error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("MejaDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public Meja getById(int id) {
        if (id <= 0) {
            return null;
        }
        String sql = "SELECT * FROM meja WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MejaDAO.getById error: Koneksi database gagal.");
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
            System.out.println("MejaDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(Meja m) {
        if (m == null || m.getNomorMeja() == null || m.getNomorMeja().trim().isEmpty() || m.getKapasitas() <= 0) {
            System.out.println("MejaDAO.insert error: Data meja tidak valid.");
            return false;
        }
        String status = (m.getStatus() == null || m.getStatus().trim().isEmpty()) ? "aktif" : m.getStatus().trim();
        String sql = "INSERT INTO meja (nomor_meja, kapasitas, status) VALUES (?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MejaDAO.insert error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNomorMeja().trim());
            ps.setInt(2, m.getKapasitas());
            ps.setString(3, status);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MejaDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Meja m) {
        if (m == null || m.getId() <= 0 || m.getNomorMeja() == null || m.getNomorMeja().trim().isEmpty() || m.getKapasitas() <= 0) {
            System.out.println("MejaDAO.update error: Data meja tidak valid.");
            return false;
        }
        String status = (m.getStatus() == null || m.getStatus().trim().isEmpty()) ? "aktif" : m.getStatus().trim();
        String sql = "UPDATE meja SET nomor_meja = ?, kapasitas = ?, status = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MejaDAO.update error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNomorMeja().trim());
            ps.setInt(2, m.getKapasitas());
            ps.setString(3, status);
            ps.setInt(4, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("MejaDAO.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        if (id <= 0) {
            return false;
        }
        String sql = "DELETE FROM meja WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("MejaDAO.delete error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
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

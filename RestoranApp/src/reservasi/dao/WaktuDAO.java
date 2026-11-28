package reservasi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.Waktu;

public class WaktuDAO {

    // READ: semua sesi
    public List<Waktu> getAll() {
        List<Waktu> list = new ArrayList<>();
        String sql = "SELECT * FROM slot_waktu ORDER BY jam_mulai";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("WaktuDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    // READ: satu sesi
    public Waktu getById(int id) {
        String sql = "SELECT * FROM slot_waktu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("WaktuDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    // CREATE (jam dalam format "HH:mm:ss", contoh "11:00:00")
    public boolean insert(Waktu w) {
        String sql = "INSERT INTO slot_waktu (nama_sesi, jam_mulai, jam_selesai, biaya) VALUES (?, ?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, w.getNamaSesi());
            ps.setString(2, w.getJamMulai());
            ps.setString(3, w.getJamSelesai());
            ps.setInt(4, w.getBiaya());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("WaktuDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    // UPDATE (waktu dan harga/biaya)
    public boolean update(Waktu w) {
        String sql = "UPDATE slot_waktu SET nama_sesi = ?, jam_mulai = ?, jam_selesai = ?, biaya = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, w.getNamaSesi());
            ps.setString(2, w.getJamMulai());
            ps.setString(3, w.getJamSelesai());
            ps.setInt(4, w.getBiaya());
            ps.setInt(5, w.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("WaktuDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean delete(int id) {
        String sql = "DELETE FROM slot_waktu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // gagal kalau sesi sudah pernah dipakai di reservasi (foreign key)
            System.out.println("WaktuDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    private Waktu mapRow(ResultSet rs) throws SQLException {
        return new Waktu(
            rs.getInt("id"),
            rs.getString("nama_sesi"),
            rs.getString("jam_mulai"),
            rs.getString("jam_selesai"),
            rs.getInt("biaya")
        );
    }
}
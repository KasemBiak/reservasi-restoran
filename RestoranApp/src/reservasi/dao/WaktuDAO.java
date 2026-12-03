package reservasi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.Waktu;

public class WaktuDAO {

    public List<Waktu> getAll() {
        List<Waktu> list = new ArrayList<>();
        String sql = "SELECT * FROM slot_waktu ORDER BY id";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("WaktuDAO.getAll error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("WaktuDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    public Waktu getById(int id) {
        if (id <= 0) {
            return null;
        }
        String sql = "SELECT * FROM slot_waktu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("WaktuDAO.getById error: Koneksi database gagal.");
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
            System.out.println("WaktuDAO.getById error: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(Waktu w) {
        if (!validasiWaktu(w, false)) {
            System.out.println("WaktuDAO.insert error: Data slot waktu tidak valid.");
            return false;
        }
        String sql = "INSERT INTO slot_waktu (nama_sesi, jam_mulai, jam_selesai, biaya) VALUES (?, ?, ?, ?)";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("WaktuDAO.insert error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Time mulai = Time.valueOf(normalisasiJam(w.getJamMulai()));
            Time selesai = Time.valueOf(normalisasiJam(w.getJamSelesai()));
            if (!selesai.after(mulai)) {
                System.out.println("WaktuDAO.insert error: Jam selesai harus lebih besar dari jam mulai.");
                return false;
            }
            ps.setString(1, w.getNamaSesi().trim());
            ps.setTime(2, mulai);
            ps.setTime(3, selesai);
            ps.setInt(4, w.getBiaya());
            return ps.executeUpdate() > 0;
        } catch (IllegalArgumentException | SQLException e) {
            System.out.println("WaktuDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Waktu w) {
        if (!validasiWaktu(w, true)) {
            System.out.println("WaktuDAO.update error: Data slot waktu tidak valid.");
            return false;
        }
        String sql = "UPDATE slot_waktu SET nama_sesi = ?, jam_mulai = ?, jam_selesai = ?, biaya = ? WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("WaktuDAO.update error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Time mulai = Time.valueOf(normalisasiJam(w.getJamMulai()));
            Time selesai = Time.valueOf(normalisasiJam(w.getJamSelesai()));
            if (!selesai.after(mulai)) {
                System.out.println("WaktuDAO.update error: Jam selesai harus lebih besar dari jam mulai.");
                return false;
            }
            ps.setString(1, w.getNamaSesi().trim());
            ps.setTime(2, mulai);
            ps.setTime(3, selesai);
            ps.setInt(4, w.getBiaya());
            ps.setInt(5, w.getId());
            return ps.executeUpdate() > 0;
        } catch (IllegalArgumentException | SQLException e) {
            System.out.println("WaktuDAO.update error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        if (id <= 0) {
            return false;
        }
        String sql = "DELETE FROM slot_waktu WHERE id = ?";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("WaktuDAO.delete error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("WaktuDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    private boolean validasiWaktu(Waktu w, boolean cekId) {
        if (w == null) {
            return false;
        }
        if (cekId && w.getId() <= 0) {
            return false;
        }
        if (w.getNamaSesi() == null || w.getNamaSesi().trim().isEmpty()) {
            return false;
        }
        if (w.getJamMulai() == null || w.getJamMulai().trim().isEmpty()
                || w.getJamSelesai() == null || w.getJamSelesai().trim().isEmpty()) {
            return false;
        }
        return w.getBiaya() >= 0;
    }

    private String normalisasiJam(String jam) {
        String bersih = jam.trim();
        return (bersih.length() == 5) ? bersih + ":00" : bersih;
    }

    private Waktu mapRow(ResultSet rs) throws SQLException {
        Time mulai = rs.getTime("jam_mulai");
        Time selesai = rs.getTime("jam_selesai");
        return new Waktu(
                rs.getInt("id"),
                rs.getString("nama_sesi"),
                mulai != null ? mulai.toString() : "",
                selesai != null ? selesai.toString() : "",
                rs.getInt("biaya")
        );
    }
}

package reservasi.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.Meja;
import reservasi.model.Reservasi;

public class ReservasiDAO {

    // Query dasar dengan JOIN supaya tabel GUI bisa menampilkan nama pelanggan, nomor meja, dan sesi
    private static final String SELECT_JOIN =
        "SELECT r.*, u.nama AS nama_pelanggan, m.nomor_meja, s.nama_sesi " +
        "FROM reservasi r " +
        "JOIN users u ON r.user_id = u.id " +
        "JOIN meja m ON r.meja_id = m.id " +
        "JOIN slot_waktu s ON r.slot_id = s.id ";

    // CEK KETERSEDIAAN: meja aktif yang belum dipesan pada tanggal + sesi tertentu
    public List<Meja> getMejaTersedia(Date tanggal, int slotId) {
        List<Meja> list = new ArrayList<>();
        String sql = "SELECT * FROM meja WHERE status = 'aktif' AND id NOT IN (" +
                     "  SELECT meja_id FROM reservasi " +
                     "  WHERE tanggal = ? AND slot_id = ? AND status = 'aktif') " +
                     "ORDER BY nomor_meja";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tanggal);
            ps.setInt(2, slotId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Meja(
                        rs.getInt("id"),
                        rs.getString("nomor_meja"),
                        rs.getInt("kapasitas"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.getMejaTersedia error: " + e.getMessage());
        }
        return list;
    }

    // CREATE (pelanggan membuat pesanan)
    public boolean insert(Reservasi r) {
        String sql = "INSERT INTO reservasi (user_id, meja_id, slot_id, tanggal, status, total_harga) " +
                     "VALUES (?, ?, ?, ?, 'aktif', ?)";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getUserId());
            ps.setInt(2, r.getMejaId());
            ps.setInt(3, r.getSlotId());
            ps.setDate(4, r.getTanggal());
            ps.setInt(5, r.getTotalHarga());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.insert error: " + e.getMessage());
            return false;
        }
    }

    // READ: pesanan milik satu pelanggan (daftar pesanan + riwayat)
    public List<Reservasi> getByUser(int userId) {
        List<Reservasi> list = new ArrayList<>();
        String sql = SELECT_JOIN + "WHERE r.user_id = ? ORDER BY r.tanggal DESC, r.id DESC";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.getByUser error: " + e.getMessage());
        }
        return list;
    }

    // READ: semua reservasi (admin: jadwal + rekap transaksi pelanggan)
    public List<Reservasi> getAll() {
        List<Reservasi> list = new ArrayList<>();
        String sql = SELECT_JOIN + "ORDER BY r.tanggal DESC, r.id DESC";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.getAll error: " + e.getMessage());
        }
        return list;
    }

    // UPDATE jadwal pesanan (ganti meja / sesi / tanggal)
    public boolean updateJadwal(int id, int mejaId, int slotId, Date tanggal, int totalHarga) {
        String sql = "UPDATE reservasi SET meja_id = ?, slot_id = ?, tanggal = ?, total_harga = ? " +
                     "WHERE id = ? AND status = 'aktif'";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mejaId);
            ps.setInt(2, slotId);
            ps.setDate(3, tanggal);
            ps.setInt(4, totalHarga);
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.updateJadwal error: " + e.getMessage());
            return false;
        }
    }

    // DELETE logis: membatalkan pesanan (NO REFUND), data tetap ada untuk riwayat
    public boolean batalkan(int id) {
        String sql = "UPDATE reservasi SET status = 'dibatalkan' WHERE id = ? AND status = 'aktif'";
        Connection conn = Koneksi.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.batalkan error: " + e.getMessage());
            return false;
        }
    }

    private Reservasi mapRow(ResultSet rs) throws SQLException {
        Reservasi r = new Reservasi(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getInt("meja_id"),
            rs.getInt("slot_id"),
            rs.getDate("tanggal"),
            rs.getString("status"),
            rs.getInt("total_harga")
        );
        r.setNamaPelanggan(rs.getString("nama_pelanggan"));
        r.setNomorMeja(rs.getString("nomor_meja"));
        r.setNamaSesi(rs.getString("nama_sesi"));
        return r;
    }
}
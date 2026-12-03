package reservasi.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.DetailReservasi;
import reservasi.model.Meja;
import reservasi.model.Reservasi;

public class ReservasiDAO {

    // Query dasar untuk membaca reservasi beserta nama pelanggan, nomor meja, dan nama sesi
    private static final String SQL_JOIN = "SELECT r.*, u.nama AS nama_pelanggan, m.nomor_meja, s.nama_sesi "
            + "FROM reservasi r "
            + "JOIN users u ON r.user_id = u.id "
            + "JOIN meja m ON r.meja_id = m.id "
            + "JOIN slot_waktu s ON r.slot_id = s.id ";

    // =====================================================
    // KETERSEDIAAN MEJA
    // =====================================================
    // Meja aktif yang belum dipakai reservasi 'aktif' pada tanggal dan sesi tertentu
    public List<Meja> ambilMejaTersedia(Date tanggal, int slotId) {
        return ambilMejaTersedia(tanggal, slotId, 0);
    }

    // kecualiReservasiId = reservasi yang sedang diubah jadwalnya, supaya mejanya sendiri tetap dianggap kosong
    public List<Meja> ambilMejaTersedia(Date tanggal, int slotId, int kecualiReservasiId) {
        List<Meja> list = new ArrayList<>();
        if (tanggal == null || slotId <= 0) {
            return list;
        }
        String sql = "SELECT m.* FROM meja m "
                + "WHERE m.status = 'aktif' "
                + "AND m.id NOT IN ("
                + "    SELECT r.meja_id FROM reservasi r "
                + "    WHERE r.tanggal = ? AND r.slot_id = ? AND r.status = 'aktif' AND r.id <> ?"
                + ") "
                + "ORDER BY m.id";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("ReservasiDAO.ambilMejaTersedia error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tanggal);
            ps.setInt(2, slotId);
            ps.setInt(3, kecualiReservasiId);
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
            System.out.println("ReservasiDAO.ambilMejaTersedia error: " + e.getMessage());
        }
        return list;
    }

    // Cek satu meja: true jika meja aktif dan tidak bentrok dengan reservasi aktif lain
    private boolean mejaMasihKosong(Connection conn, int mejaId, Date tanggal, int slotId, int kecualiReservasiId)
            throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM meja WHERE id = ? AND status = 'aktif') AS meja_aktif, "
                + "(SELECT COUNT(*) FROM reservasi WHERE meja_id = ? AND tanggal = ? AND slot_id = ? "
                + "    AND status = 'aktif' AND id <> ?) AS bentrok";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mejaId);
            ps.setInt(2, mejaId);
            ps.setDate(3, tanggal);
            ps.setInt(4, slotId);
            ps.setInt(5, kecualiReservasiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("meja_aktif") > 0 && rs.getInt("bentrok") == 0;
            }
        }
    }

    // =====================================================
    // CREATE
    // =====================================================
    // Simpan reservasi baru + menu pre-order (opsional) dalam satu transaksi.
    // Total harga dihitung di sini: biaya sesi + jumlah x harga tiap menu.
    // Return: null jika berhasil, selain itu berisi pesan kesalahan.
    public String simpanReservasi(Reservasi r, List<DetailReservasi> daftarDetail) {
        if (r == null || r.getTanggal() == null || r.getMejaId() <= 0 || r.getSlotId() <= 0 || r.getUserId() <= 0) {
            return "Data reservasi belum lengkap.";
        }
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            return "Tidak bisa terhubung ke database.";
        }
        if (daftarDetail == null) {
            daftarDetail = new ArrayList<>();
        }
        try {
            conn.setAutoCommit(false);

            if (!mejaMasihKosong(conn, r.getMejaId(), r.getTanggal(), r.getSlotId(), 0)) {
                conn.rollback();
                return "Meja sudah dipesan orang lain pada tanggal dan sesi tersebut.";
            }

            int biayaSesi = ambilBiayaSesi(conn, r.getSlotId());
            if (biayaSesi < 0) {
                conn.rollback();
                return "Sesi waktu tidak ditemukan.";
            }

            int total = biayaSesi;
            for (DetailReservasi d : daftarDetail) {
                if (d == null || d.getJumlah() <= 0) {
                    conn.rollback();
                    return "Jumlah menu harus lebih dari 0.";
                }
                int harga = ambilHargaMenuTersedia(conn, d.getMenuId());
                if (harga < 0) {
                    conn.rollback();
                    return "Ada menu yang sudah tidak tersedia. Silakan muat ulang halaman.";
                }
                d.setSubtotal(harga * d.getJumlah());
                total += d.getSubtotal();
            }

            String sqlReservasi = "INSERT INTO reservasi (user_id, meja_id, slot_id, tanggal, status, total_harga) "
                    + "VALUES (?, ?, ?, ?, 'aktif', ?)";
            int idBaru;
            try (PreparedStatement ps = conn.prepareStatement(sqlReservasi, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, r.getUserId());
                ps.setInt(2, r.getMejaId());
                ps.setInt(3, r.getSlotId());
                ps.setDate(4, r.getTanggal());
                ps.setInt(5, total);
                ps.executeUpdate();
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (!kunci.next()) {
                        conn.rollback();
                        return "Gagal menyimpan reservasi.";
                    }
                    idBaru = kunci.getInt(1);
                }
            }

            String sqlDetail = "INSERT INTO detail_reservasi (reservasi_id, menu_id, jumlah, subtotal) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                for (DetailReservasi d : daftarDetail) {
                    ps.setInt(1, idBaru);
                    ps.setInt(2, d.getMenuId());
                    ps.setInt(3, d.getJumlah());
                    ps.setInt(4, d.getSubtotal());
                    ps.executeUpdate();
                }
            }

            conn.commit();
            r.setId(idBaru);
            r.setTotalHarga(total);
            return null;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println("ReservasiDAO.simpanReservasi rollback error: " + ex.getMessage());
            }
            System.out.println("ReservasiDAO.simpanReservasi error: " + e.getMessage());
            return "Gagal menyimpan reservasi: " + e.getMessage();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("ReservasiDAO.simpanReservasi autocommit error: " + e.getMessage());
            }
        }
    }

    // =====================================================
    // READ
    // =====================================================
    // Riwayat reservasi milik satu pelanggan
    public List<Reservasi> ambilBerdasarkanUser(int userId) {
        return ambilDenganJoin("WHERE r.user_id = ? ", userId);
    }

    // Semua reservasi (rekap admin)
    public List<Reservasi> ambilSemua() {
        return ambilDenganJoin("");
    }

    // Semua reservasi dengan status tertentu: 'aktif', 'dibatalkan', atau 'selesai'
    public List<Reservasi> ambilBerdasarkanStatus(String status) {
        return ambilDenganJoin("WHERE r.status = ? ", status);
    }

    // Satu reservasi berdasarkan id, null jika tidak ada
    public Reservasi ambilBerdasarkanId(int id) {
        List<Reservasi> hasil = ambilDenganJoin("WHERE r.id = ? ", id);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    private List<Reservasi> ambilDenganJoin(String kondisi, Object... parameter) {
        List<Reservasi> list = new ArrayList<>();
        String sql = SQL_JOIN + kondisi + "ORDER BY r.id DESC";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("ReservasiDAO.ambilDenganJoin error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(petakanBaris(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.ambilDenganJoin error: " + e.getMessage());
        }
        return list;
    }

    // =====================================================
    // UPDATE
    // =====================================================
    // Pelanggan mengubah jadwal pesanannya (tanggal, sesi, meja).
    // Total harga dihitung ulang: biaya sesi baru + total menu pre-order.
    // Return: null jika berhasil, selain itu berisi pesan kesalahan.
    public String ubahJadwal(int id, int userId, int mejaId, int slotId, Date tanggal) {
        if (tanggal == null || mejaId <= 0 || slotId <= 0) {
            return "Tanggal, meja, dan sesi waktu wajib dipilih.";
        }
        Reservasi lama = ambilBerdasarkanId(id);
        if (lama == null) {
            return "Data reservasi tidak ditemukan.";
        }
        if (lama.getUserId() != userId) {
            return "Reservasi ini bukan milik kamu.";
        }
        if (!"aktif".equalsIgnoreCase(lama.getStatus())) {
            return "Hanya pesanan berstatus aktif yang bisa diubah.";
        }

        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            return "Tidak bisa terhubung ke database.";
        }
        try {
            if (!mejaMasihKosong(conn, mejaId, tanggal, slotId, id)) {
                return "Meja sudah dipesan orang lain pada tanggal dan sesi tersebut.";
            }

            int biayaSesi = ambilBiayaSesi(conn, slotId);
            if (biayaSesi < 0) {
                return "Sesi waktu tidak ditemukan.";
            }
            int totalBaru = biayaSesi + hitungTotalMenu(conn, id);

            String sql = "UPDATE reservasi SET meja_id = ?, slot_id = ?, tanggal = ?, total_harga = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, mejaId);
                ps.setInt(2, slotId);
                ps.setDate(3, tanggal);
                ps.setInt(4, totalBaru);
                ps.setInt(5, id);
                return ps.executeUpdate() > 0 ? null : "Gagal mengubah jadwal.";
            }
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.ubahJadwal error: " + e.getMessage());
            return "Gagal mengubah jadwal: " + e.getMessage();
        }
    }

    // Admin menandai reservasi aktif sebagai selesai
    public boolean tandaiSelesai(int id) {
        String sql = "UPDATE reservasi SET status = 'selesai' WHERE id = ? AND status = 'aktif'";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("ReservasiDAO.tandaiSelesai error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.tandaiSelesai error: " + e.getMessage());
            return false;
        }
    }

    // =====================================================
    // DELETE (membatalkan pesanan, tanpa refund)
    // =====================================================
    // Hanya pemilik pesanan yang boleh membatalkan, dan hanya yang masih 'aktif'.
    // Baris tidak dihapus, statusnya diubah menjadi 'dibatalkan' supaya riwayat tetap ada.
    public boolean batalkan(int id, int userId) {
        String sql = "UPDATE reservasi SET status = 'dibatalkan' WHERE id = ? AND user_id = ? AND status = 'aktif'";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("ReservasiDAO.batalkan error: Koneksi database gagal.");
            return false;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("ReservasiDAO.batalkan error: " + e.getMessage());
            return false;
        }
    }

    // =====================================================
    // HELPER
    // =====================================================
    // Biaya sesi, -1 jika sesi tidak ditemukan
    private int ambilBiayaSesi(Connection conn, int slotId) throws SQLException {
        String sql = "SELECT biaya FROM slot_waktu WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("biaya") : -1;
            }
        }
    }

    // Harga menu yang berstatus 'tersedia', -1 jika menu tidak ada atau sudah habis
    private int ambilHargaMenuTersedia(Connection conn, int menuId) throws SQLException {
        String sql = "SELECT harga FROM menu WHERE id = ? AND status = 'tersedia'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("harga") : -1;
            }
        }
    }

    // Total subtotal menu pre-order pada satu reservasi
    private int hitungTotalMenu(Connection conn, int reservasiId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(subtotal), 0) AS total FROM detail_reservasi WHERE reservasi_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservasiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    private Reservasi petakanBaris(ResultSet rs) throws SQLException {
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

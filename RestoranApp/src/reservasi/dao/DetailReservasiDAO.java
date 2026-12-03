/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reservasi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import reservasi.config.Koneksi;
import reservasi.model.DetailReservasi;

/**
 *
 * @author ricor
 */
public class DetailReservasiDAO {

    // READ: daftar menu yang dipesan pada satu reservasi (beserta nama dan harga menu)
    public List<DetailReservasi> ambilBerdasarkanReservasi(int reservasiId) {
        List<DetailReservasi> list = new ArrayList<>();
        if (reservasiId <= 0) {
            return list;
        }
        String sql = "SELECT d.*, m.nama_menu, m.harga "
                + "FROM detail_reservasi d "
                + "JOIN menu m ON d.menu_id = m.id "
                + "WHERE d.reservasi_id = ? "
                + "ORDER BY d.id";
        Connection conn = Koneksi.getConnection();
        if (conn == null) {
            System.out.println("DetailReservasiDAO.ambilBerdasarkanReservasi error: Koneksi database gagal.");
            return list;
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservasiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailReservasi d = new DetailReservasi();
                    d.setId(rs.getInt("id"));
                    d.setReservasiId(rs.getInt("reservasi_id"));
                    d.setMenuId(rs.getInt("menu_id"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setSubtotal(rs.getInt("subtotal"));
                    d.setNamaMenu(rs.getString("nama_menu"));
                    d.setHargaSatuan(rs.getInt("harga"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            System.out.println("DetailReservasiDAO.ambilBerdasarkanReservasi error: " + e.getMessage());
        }
        return list;
    }
}

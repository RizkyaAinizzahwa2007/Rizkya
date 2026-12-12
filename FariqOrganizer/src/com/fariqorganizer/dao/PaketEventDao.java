package com.fariqorganizer.dao;

import com.fariqorganizer.model.PaketEvent;
import com.fariqorganizer.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaketEventDao {

    public List<PaketEvent> findAll() throws SQLException {
        return search("");
    }

    public List<PaketEvent> search(String keyword) throws SQLException {
        String sql = "SELECT id_paket, nama_paket, deskripsi, harga_dasar "
                   + "FROM tbl_paket_event "
                   + "WHERE nama_paket LIKE ? OR deskripsi LIKE ? "
                   + "ORDER BY id_paket ASC";
        List<PaketEvent> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PaketEvent(
                            rs.getInt("id_paket"),
                            rs.getString("nama_paket"),
                            rs.getString("deskripsi"),
                            rs.getBigDecimal("harga_dasar")
                    ));
                }
            }
        }
        return list;
    }

    public void insert(PaketEvent p) throws SQLException {
        String sql = "INSERT INTO tbl_paket_event (nama_paket, deskripsi, harga_dasar) VALUES (?, ?, ?)";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPaket());
            ps.setString(2, p.getDeskripsi());
            ps.setBigDecimal(3, p.getHargaDasar());
            ps.executeUpdate();
        }
    }

    public void update(PaketEvent p) throws SQLException {
        String sql = "UPDATE tbl_paket_event SET nama_paket = ?, deskripsi = ?, harga_dasar = ? WHERE id_paket = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPaket());
            ps.setString(2, p.getDeskripsi());
            ps.setBigDecimal(3, p.getHargaDasar());
            ps.setInt(4, p.getIdPaket());
            ps.executeUpdate();
        }
    }

    public void delete(int idPaket) throws SQLException {
        String sql = "DELETE FROM tbl_paket_event WHERE id_paket = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPaket);
            ps.executeUpdate();
        }
    }
}

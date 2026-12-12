package com.fariqorganizer.dao;

import com.fariqorganizer.model.Klien;
import com.fariqorganizer.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KlienDao {

    public List<Klien> findAll() throws SQLException {
        return search("");
    }

    public List<Klien> search(String keyword) throws SQLException {
        String sql = "SELECT id_klien, nama_klien, instansi, no_telepon, email, alamat "
                   + "FROM tbl_klien "
                   + "WHERE nama_klien LIKE ? OR instansi LIKE ? OR no_telepon LIKE ? "
                   + "ORDER BY id_klien ASC";
        List<Klien> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Klien(
                            rs.getInt("id_klien"),
                            rs.getString("nama_klien"),
                            rs.getString("instansi"),
                            rs.getString("no_telepon"),
                            rs.getString("email"),
                            rs.getString("alamat")
                    ));
                }
            }
        }
        return list;
    }

    public void insert(Klien k) throws SQLException {
        String sql = "INSERT INTO tbl_klien (nama_klien, instansi, no_telepon, email, alamat) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKlien());
            ps.setString(2, k.getInstansi());
            ps.setString(3, k.getNoTelepon());
            ps.setString(4, k.getEmail());
            ps.setString(5, k.getAlamat());
            ps.executeUpdate();
        }
    }

    public void update(Klien k) throws SQLException {
        String sql = "UPDATE tbl_klien SET nama_klien = ?, instansi = ?, no_telepon = ?, email = ?, alamat = ? "
                   + "WHERE id_klien = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKlien());
            ps.setString(2, k.getInstansi());
            ps.setString(3, k.getNoTelepon());
            ps.setString(4, k.getEmail());
            ps.setString(5, k.getAlamat());
            ps.setInt(6, k.getIdKlien());
            ps.executeUpdate();
        }
    }

    public void delete(int idKlien) throws SQLException {
        String sql = "DELETE FROM tbl_klien WHERE id_klien = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idKlien);
            ps.executeUpdate();
        }
    }
}

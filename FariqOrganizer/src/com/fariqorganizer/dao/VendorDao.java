package com.fariqorganizer.dao;

import com.fariqorganizer.model.Vendor;
import com.fariqorganizer.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VendorDao {

    public List<Vendor> findAll() throws SQLException {
        return search("");
    }

    public List<Vendor> findActive() throws SQLException {
        String sql = "SELECT id_vendor, nama_vendor, kategori, kontak, alamat, status_aktif "
                   + "FROM tbl_vendor WHERE status_aktif = 1 ORDER BY nama_vendor ASC";
        List<Vendor> list = new ArrayList<>();
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Vendor> search(String keyword) throws SQLException {
        String sql = "SELECT id_vendor, nama_vendor, kategori, kontak, alamat, status_aktif "
                   + "FROM tbl_vendor "
                   + "WHERE nama_vendor LIKE ? OR kategori LIKE ? OR kontak LIKE ? "
                   + "ORDER BY id_vendor ASC";
        List<Vendor> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void insert(Vendor v) throws SQLException {
        String sql = "INSERT INTO tbl_vendor (nama_vendor, kategori, kontak, alamat, status_aktif) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getNamaVendor());
            ps.setString(2, v.getKategori());
            ps.setString(3, v.getKontak());
            ps.setString(4, v.getAlamat());
            ps.setInt(5, v.isStatusAktif() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void update(Vendor v) throws SQLException {
        String sql = "UPDATE tbl_vendor SET nama_vendor = ?, kategori = ?, kontak = ?, alamat = ?, status_aktif = ? "
                   + "WHERE id_vendor = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getNamaVendor());
            ps.setString(2, v.getKategori());
            ps.setString(3, v.getKontak());
            ps.setString(4, v.getAlamat());
            ps.setInt(5, v.isStatusAktif() ? 1 : 0);
            ps.setInt(6, v.getIdVendor());
            ps.executeUpdate();
        }
    }

    public void nonaktifkan(int idVendor) throws SQLException {
        String sql = "UPDATE tbl_vendor SET status_aktif = 0 WHERE id_vendor = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVendor);
            ps.executeUpdate();
        }
    }

    private Vendor mapRow(ResultSet rs) throws SQLException {
        return new Vendor(
                rs.getInt("id_vendor"),
                rs.getString("nama_vendor"),
                rs.getString("kategori"),
                rs.getString("kontak"),
                rs.getString("alamat"),
                rs.getInt("status_aktif") == 1
        );
    }
}

package com.fariqorganizer.dao;

import com.fariqorganizer.model.Pengguna;
import com.fariqorganizer.util.KoneksiDB;
import com.fariqorganizer.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PenggunaDao {

    /**
     * Memverifikasi username dan kata sandi (hash BCrypt) untuk login.
     */
    public Pengguna login(String username, String plainPassword) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran, status_aktif "
                   + "FROM tbl_pengguna WHERE username = ? AND status_aktif = 1";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, hash)) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    public List<Pengguna> findAll() throws SQLException {
        return search("");
    }

    public List<Pengguna> search(String keyword) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran, status_aktif "
                   + "FROM tbl_pengguna "
                   + "WHERE username LIKE ? OR nama_lengkap LIKE ? OR peran LIKE ? "
                   + "ORDER BY id_pengguna ASC";
        List<Pengguna> list = new ArrayList<>();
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

    public void insert(Pengguna p, String plainPassword) throws SQLException {
        String sql = "INSERT INTO tbl_pengguna (username, password_hash, nama_lengkap, peran, status_aktif) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getUsername());
            ps.setString(2, PasswordUtil.hashPassword(plainPassword));
            ps.setString(3, p.getNamaLengkap());
            ps.setString(4, p.getPeran());
            ps.setInt(5, p.isStatusAktif() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void update(Pengguna p, String newPlainPassword) throws SQLException {
        boolean gantiPassword = newPlainPassword != null && !newPlainPassword.trim().isEmpty();
        String sql = gantiPassword
                ? "UPDATE tbl_pengguna SET username = ?, password_hash = ?, nama_lengkap = ?, peran = ?, status_aktif = ? WHERE id_pengguna = ?"
                : "UPDATE tbl_pengguna SET username = ?, nama_lengkap = ?, peran = ?, status_aktif = ? WHERE id_pengguna = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, p.getUsername());
            if (gantiPassword) {
                ps.setString(idx++, PasswordUtil.hashPassword(newPlainPassword));
            }
            ps.setString(idx++, p.getNamaLengkap());
            ps.setString(idx++, p.getPeran());
            ps.setInt(idx++, p.isStatusAktif() ? 1 : 0);
            ps.setInt(idx, p.getIdPengguna());
            ps.executeUpdate();
        }
    }

    public void nonaktifkan(int idPengguna) throws SQLException {
        String sql = "UPDATE tbl_pengguna SET status_aktif = 0 WHERE id_pengguna = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.executeUpdate();
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        return new Pengguna(
                rs.getInt("id_pengguna"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("nama_lengkap"),
                rs.getString("peran"),
                rs.getInt("status_aktif") == 1
        );
    }
}

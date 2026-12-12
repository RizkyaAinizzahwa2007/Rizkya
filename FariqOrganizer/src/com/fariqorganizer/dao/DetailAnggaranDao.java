package com.fariqorganizer.dao;

import com.fariqorganizer.model.DetailAnggaran;
import com.fariqorganizer.util.KoneksiDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk modul transaksi Master-Detail Rincian Anggaran Project Event.
 * Menggunakan transaksi basis data eksplisit (setAutoCommit(false), commit, rollback).
 */
public class DetailAnggaranDao {

    public List<DetailAnggaran> findByProject(int idProject) throws SQLException {
        String sql = "SELECT d.*, v.nama_vendor "
                   + "FROM tbl_detail_anggaran d "
                   + "LEFT JOIN tbl_vendor v ON d.id_vendor = v.id_vendor "
                   + "WHERE d.id_project = ? "
                   + "ORDER BY d.id_detail ASC";
        List<DetailAnggaran> list = new ArrayList<>();
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProject);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailAnggaran d = new DetailAnggaran();
                    d.setIdDetail(rs.getInt("id_detail"));
                    d.setIdProject(rs.getInt("id_project"));
                    int idVendor = rs.getInt("id_vendor");
                    d.setIdVendor(rs.wasNull() ? null : idVendor);
                    d.setNamaVendor(rs.getString("nama_vendor"));
                    d.setNamaItem(rs.getString("nama_item"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setHargaSatuan(rs.getBigDecimal("harga_satuan"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    d.setStatusItem(rs.getString("status_item"));
                    int nilai = rs.getInt("nilai_vendor");
                    d.setNilaiVendor(rs.wasNull() ? null : nilai);
                    d.setCatatanEvaluasi(rs.getString("catatan_evaluasi"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    /**
     * Menyimpan seluruh daftar rincian anggaran dan memperbarui total_anggaran pada
     * tbl_project_event secara atomik dalam satu transaksi basis data.
     */
    public void simpanTransaksiAnggaran(int idProject, List<DetailAnggaran> items) throws SQLException {
        String sqlDelete = "DELETE FROM tbl_detail_anggaran WHERE id_project = ?";
        String sqlInsert = "INSERT INTO tbl_detail_anggaran "
                         + "(id_project, id_vendor, nama_item, jumlah, harga_satuan, subtotal, "
                         + "status_item, nilai_vendor, catatan_evaluasi) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateHeader = "UPDATE tbl_project_event SET total_anggaran = ? WHERE id_project = ?";

        Connection con = null;
        try {
            con = KoneksiDB.getConnection();
            con.setAutoCommit(false);

            // 1. Bersihkan detail lama milik project ini
            try (PreparedStatement psDel = con.prepareStatement(sqlDelete)) {
                psDel.setInt(1, idProject);
                psDel.executeUpdate();
            }

            // 2. Simpan seluruh detail anggaran menggunakan batch
            BigDecimal totalRincian = BigDecimal.ZERO;
            try (PreparedStatement psIns = con.prepareStatement(sqlInsert)) {
                for (DetailAnggaran item : items) {
                    BigDecimal subtotal = item.getHargaSatuan()
                            .multiply(BigDecimal.valueOf(item.getJumlah()));
                    item.setSubtotal(subtotal);
                    totalRincian = totalRincian.add(subtotal);

                    psIns.setInt(1, idProject);
                    if (item.getIdVendor() == null) {
                        psIns.setNull(2, Types.INTEGER);
                    } else {
                        psIns.setInt(2, item.getIdVendor());
                    }
                    psIns.setString(3, item.getNamaItem());
                    psIns.setInt(4, item.getJumlah());
                    psIns.setBigDecimal(5, item.getHargaSatuan());
                    psIns.setBigDecimal(6, subtotal);
                    psIns.setString(7, item.getStatusItem());
                    if (item.getNilaiVendor() == null) {
                        psIns.setNull(8, Types.TINYINT);
                    } else {
                        psIns.setInt(8, item.getNilaiVendor());
                    }
                    psIns.setString(9, item.getCatatanEvaluasi());
                    psIns.addBatch();
                }
                psIns.executeBatch();
            }

            // 3. Perbarui total_anggaran pada header tbl_project_event
            try (PreparedStatement psUpd = con.prepareStatement(sqlUpdateHeader)) {
                psUpd.setBigDecimal(1, totalRincian);
                psUpd.setInt(2, idProject);
                psUpd.executeUpdate();
            }

            con.commit();
        } catch (SQLException ex) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rbEx) {
                    ex.addSuppressed(rbEx);
                }
            }
            throw ex;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}

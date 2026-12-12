package com.fariqorganizer.dao;

import com.fariqorganizer.model.ProjectEvent;
import com.fariqorganizer.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProjectEventDao {

    public List<ProjectEvent> findAll() throws SQLException {
        return search("", "Semua");
    }

    public List<ProjectEvent> search(String keyword, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, k.nama_klien, pk.nama_paket "
              + "FROM tbl_project_event p "
              + "JOIN tbl_klien k ON p.id_klien = k.id_klien "
              + "JOIN tbl_paket_event pk ON p.id_paket = pk.id_paket "
              + "WHERE (p.kode_project LIKE ? OR p.nama_event LIKE ? OR k.nama_klien LIKE ?) ");
        boolean filterStatus = statusFilter != null && !"Semua".equalsIgnoreCase(statusFilter);
        if (filterStatus) {
            sql.append("AND p.status_project = ? ");
        }
        sql.append("ORDER BY p.tanggal_event DESC, p.id_project DESC");

        List<ProjectEvent> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            if (filterStatus) {
                ps.setString(4, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProjectEvent pe = new ProjectEvent();
                    pe.setIdProject(rs.getInt("id_project"));
                    pe.setKodeProject(rs.getString("kode_project"));
                    pe.setNamaEvent(rs.getString("nama_event"));
                    pe.setIdKlien(rs.getInt("id_klien"));
                    pe.setNamaKlien(rs.getString("nama_klien"));
                    pe.setIdPaket(rs.getInt("id_paket"));
                    pe.setNamaPaket(rs.getString("nama_paket"));
                    pe.setTanggalEvent(rs.getDate("tanggal_event"));
                    pe.setLokasiEvent(rs.getString("lokasi_event"));
                    pe.setAnggaranDisepakati(rs.getBigDecimal("anggaran_disepakati"));
                    pe.setTotalAnggaran(rs.getBigDecimal("total_anggaran"));
                    pe.setStatusProject(rs.getString("status_project"));
                    pe.setPersentaseProgres(rs.getInt("persentase_progres"));
                    pe.setIdPengguna(rs.getInt("id_pengguna"));
                    list.add(pe);
                }
            }
        }
        return list;
    }

    public void insert(ProjectEvent p) throws SQLException {
        String sql = "INSERT INTO tbl_project_event "
                   + "(kode_project, nama_event, id_klien, id_paket, tanggal_event, lokasi_event, "
                   + "anggaran_disepakati, total_anggaran, status_project, persentase_progres, id_pengguna) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?)";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getKodeProject());
            ps.setString(2, p.getNamaEvent());
            ps.setInt(3, p.getIdKlien());
            ps.setInt(4, p.getIdPaket());
            ps.setDate(5, p.getTanggalEvent());
            ps.setString(6, p.getLokasiEvent());
            ps.setBigDecimal(7, p.getAnggaranDisepakati());
            ps.setString(8, p.getStatusProject());
            ps.setInt(9, p.getPersentaseProgres());
            ps.setInt(10, p.getIdPengguna());
            ps.executeUpdate();
        }
    }

    public void update(ProjectEvent p) throws SQLException {
        String sql = "UPDATE tbl_project_event SET kode_project = ?, nama_event = ?, id_klien = ?, "
                   + "id_paket = ?, tanggal_event = ?, lokasi_event = ?, anggaran_disepakati = ?, "
                   + "status_project = ?, persentase_progres = ? WHERE id_project = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getKodeProject());
            ps.setString(2, p.getNamaEvent());
            ps.setInt(3, p.getIdKlien());
            ps.setInt(4, p.getIdPaket());
            ps.setDate(5, p.getTanggalEvent());
            ps.setString(6, p.getLokasiEvent());
            ps.setBigDecimal(7, p.getAnggaranDisepakati());
            ps.setString(8, p.getStatusProject());
            ps.setInt(9, p.getPersentaseProgres());
            ps.setInt(10, p.getIdProject());
            ps.executeUpdate();
        }
    }

    public void delete(int idProject) throws SQLException {
        String sql = "DELETE FROM tbl_project_event WHERE id_project = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProject);
            ps.executeUpdate();
        }
    }
}

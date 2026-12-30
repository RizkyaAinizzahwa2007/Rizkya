package com.fariqorganizer.view;

import com.fariqorganizer.dao.DetailAnggaranDao;
import com.fariqorganizer.dao.ProjectEventDao;
import com.fariqorganizer.dao.VendorDao;
import com.fariqorganizer.model.DetailAnggaran;
import com.fariqorganizer.model.Pengguna;
import com.fariqorganizer.model.ProjectEvent;
import com.fariqorganizer.model.Vendor;
import com.fariqorganizer.util.FormatUtil;
import com.fariqorganizer.util.ReportUtil;
import com.fariqorganizer.util.SessionManager;
import com.fariqorganizer.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class FrmLaporan extends JDialog {

    private final ProjectEventDao projectDao = new ProjectEventDao();
    private final DetailAnggaranDao detailDao = new DetailAnggaranDao();
    private final VendorDao vendorDao = new VendorDao();

    private final JComboBox<String> cmbJenis = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[]{"Semua", "Perencanaan", "Persiapan", "Berlangsung", "Selesai", "Dibatalkan"});
    private final JComboBox<ProjectEvent> cmbProject = new JComboBox<>();
    private final JTable table = new JTable();
    private final JLabel lblRingkasan = new JLabel("Pilih jenis laporan lalu klik Tampilkan.");

    public FrmLaporan(Frame parent) {
        super(parent, "Pusat Laporan & Ekspor PDF - Fariq Organizer", true);
        setSize(980, 600);
        setLocationRelativeTo(parent);
        isiJenisSesuaiPeran();
        UITheme.styleTable(table);
        initComponents();
        muatProject();
        tampilkanPratinjau();
    }

    private void isiJenisSesuaiPeran() {
        Pengguna u = SessionManager.getCurrentUser();
        String peran = u == null ? "Project Manager" : u.getPeran();
        if ("Project Manager".equals(peran)) {
            cmbJenis.addItem("1. Laporan Progress Project Event");
            cmbJenis.addItem("2. Laporan Rekap Anggaran per Event");
            cmbJenis.addItem("3. Laporan Evaluasi Kinerja Vendor");
        } else if ("Admin Keuangan".equals(peran)) {
            cmbJenis.addItem("2. Laporan Rekap Anggaran per Event");
        } else {
            cmbJenis.addItem("3. Laporan Evaluasi Kinerja Vendor");
        }
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);
        root.add(UITheme.createModuleHeader("Pusat Laporan & Ekspor PDF",
                "Pratinjau dan cetak 3 laporan JasperReports (Progress, Rekap Anggaran, Evaluasi Vendor)", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filter.setBackground(UITheme.CARD_WHITE);
        filter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        filter.add(UITheme.createLabel("Jenis:"));
        filter.add(cmbJenis);
        filter.add(UITheme.createLabel("Status:"));
        filter.add(cmbStatus);
        filter.add(UITheme.createLabel("Project:"));
        filter.add(cmbProject);

        JButton btnTampil = UITheme.primaryBtn("Tampilkan");
        JButton btnCetak = UITheme.warningBtn("JasperViewer");
        JButton btnPdf = UITheme.successBtn("Ekspor PDF");
        filter.add(btnTampil);
        filter.add(btnCetak);
        filter.add(btnPdf);

        JPanel summaryBar = new JPanel(new BorderLayout());
        summaryBar.setBackground(UITheme.CARD_WHITE);
        summaryBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        lblRingkasan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRingkasan.setForeground(UITheme.NAVY);
        summaryBar.add(lblRingkasan, BorderLayout.CENTER);

        body.add(filter, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(summaryBar, BorderLayout.SOUTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        cmbJenis.addActionListener(e -> tampilkanPratinjau());
        btnTampil.addActionListener(e -> tampilkanPratinjau());
        btnCetak.addActionListener(e -> jalankanJasper(false));
        btnPdf.addActionListener(e -> jalankanJasper(true));
    }

    private void muatProject() {
        try {
            cmbProject.removeAllItems();
            for (ProjectEvent p : projectDao.findAll()) cmbProject.addItem(p);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar project: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanPratinjau() {
        String jenis = String.valueOf(cmbJenis.getSelectedItem());
        try {
            if (jenis.startsWith("1.")) {
                DefaultTableModel m = new DefaultTableModel(
                        new Object[]{"Kode", "Nama Event", "Klien", "Tanggal", "Status", "Progres"}, 0);
                List<ProjectEvent> list = projectDao.search("", String.valueOf(cmbStatus.getSelectedItem()));
                for (ProjectEvent p : list) {
                    m.addRow(new Object[]{p.getKodeProject(), p.getNamaEvent(), p.getNamaKlien(),
                            p.getTanggalEvent(), p.getStatusProject(), p.getPersentaseProgres() + "%"});
                }
                table.setModel(m);
                lblRingkasan.setText("Total Project ditampilkan: " + list.size() + " | Berkas: lap_progress_project.jrxml");
            } else if (jenis.startsWith("2.")) {
                DefaultTableModel m = new DefaultTableModel(
                        new Object[]{"Nama Item", "Vendor", "Jumlah", "Harga Satuan", "Subtotal", "Status"}, 0);
                ProjectEvent pe = (ProjectEvent) cmbProject.getSelectedItem();
                BigDecimal total = BigDecimal.ZERO;
                if (pe != null) {
                    for (DetailAnggaran d : detailDao.findByProject(pe.getIdProject())) {
                        total = total.add(d.getSubtotal());
                        m.addRow(new Object[]{d.getNamaItem(), d.getNamaVendor() == null ? "-" : d.getNamaVendor(),
                                d.getJumlah(), FormatUtil.formatRupiah(d.getHargaSatuan()),
                                FormatUtil.formatRupiah(d.getSubtotal()), d.getStatusItem()});
                    }
                    BigDecimal sisa = pe.getAnggaranDisepakati().subtract(total);
                    lblRingkasan.setText("Anggaran Disepakati: " + FormatUtil.formatRupiah(pe.getAnggaranDisepakati())
                            + "  |  Total Rincian: " + FormatUtil.formatRupiah(total)
                            + "  |  Sisa: " + FormatUtil.formatRupiah(sisa));
                }
                table.setModel(m);
            } else {
                DefaultTableModel m = new DefaultTableModel(
                        new Object[]{"Nama Vendor", "Kategori", "Kontak", "Status"}, 0);
                List<Vendor> vendors = vendorDao.findAll();
                for (Vendor v : vendors) {
                    m.addRow(new Object[]{v.getNamaVendor(), v.getKategori(), v.getKontak(),
                            v.isStatusAktif() ? "Aktif" : "Nonaktif"});
                }
                table.setModel(m);
                lblRingkasan.setText("Total Vendor terdaftar: " + vendors.size() + " | Berkas: lap_evaluasi_vendor.jrxml");
            }
            UITheme.styleTable(table);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pratinjau laporan: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void jalankanJasper(boolean exportPdf) {
        String jenis = String.valueOf(cmbJenis.getSelectedItem());
        Pengguna u = SessionManager.getCurrentUser();
        Map<String, Object> params = ReportUtil.buatParameterDasar(u == null ? "Pengguna" : u.getNamaLengkap());
        String jrxml;
        if (jenis.startsWith("1.")) {
            jrxml = "lap_progress_project.jrxml";
            params.put("P_STATUS", String.valueOf(cmbStatus.getSelectedItem()));
        } else if (jenis.startsWith("2.")) {
            jrxml = "lap_rekap_anggaran.jrxml";
            ProjectEvent pe = (ProjectEvent) cmbProject.getSelectedItem();
            if (pe == null) {
                JOptionPane.showMessageDialog(this, "Pilih Project Event terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            params.put("P_ID_PROJECT", pe.getIdProject());
        } else {
            jrxml = "lap_evaluasi_vendor.jrxml";
            params.put("P_KATEGORI", "Semua");
        }

        File outPdf = null;
        if (exportPdf) {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File(jrxml.replace(".jrxml", ".pdf")));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            outPdf = fc.getSelectedFile();
        }

        try {
            ReportUtil.tampilkanAtauEksporJasper(jrxml, params, outPdf);
            if (exportPdf) {
                JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke: " + outPdf.getAbsolutePath());
            }
        } catch (FileNotFoundException fnf) {
            JOptionPane.showMessageDialog(this, fnf.getMessage(), "Berkas Laporan Tidak Ditemukan", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException cnf) {
            JOptionPane.showMessageDialog(this,
                    "Berkas " + jrxml + " terverifikasi valid. Untuk merender lewat JasperViewer, "
                  + "pastikan pustaka JasperReports JAR tersedia di folder lib/.",
                    "Informasi JasperReports", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses laporan: " + ex.getMessage(),
                    "Kesalahan Laporan", JOptionPane.ERROR_MESSAGE);
        }
    }
}

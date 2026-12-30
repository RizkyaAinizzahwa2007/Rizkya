package com.fariqorganizer.view;

import com.fariqorganizer.dao.KlienDao;
import com.fariqorganizer.dao.ProjectEventDao;
import com.fariqorganizer.dao.VendorDao;
import com.fariqorganizer.model.Pengguna;
import com.fariqorganizer.model.ProjectEvent;
import com.fariqorganizer.util.FormatUtil;
import com.fariqorganizer.util.SessionManager;
import com.fariqorganizer.util.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class FrmUtama extends JFrame {

    private final JMenuItem miPengguna = new JMenuItem("Data Pengguna");
    private final JMenuItem miKlien = new JMenuItem("Data Klien");
    private final JMenuItem miPaket = new JMenuItem("Data Paket Event");
    private final JMenuItem miVendor = new JMenuItem("Data Vendor");
    private final JMenuItem miProject = new JMenuItem("Project Event & Progres");
    private final JMenuItem miRincian = new JMenuItem("Rincian Anggaran & Penugasan Vendor");
    private final JMenuItem miLaporan = new JMenuItem("Pusat Laporan & Ekspor PDF");
    private final JMenuItem miLogout = new JMenuItem("Logout / Ganti Akun");
    private final JMenuItem miKeluar = new JMenuItem("Keluar Aplikasi");

    private final JButton btnPengguna = createMenuCard("Master Pengguna", "Kelola akun & peran pengguna");
    private final JButton btnKlien = createMenuCard("Master Klien", "Kelola daftar klien & instansi");
    private final JButton btnPaket = createMenuCard("Master Paket Event", "Kelola paket & harga dasar");
    private final JButton btnVendor = createMenuCard("Master Vendor", "Kelola mitra vendor & kategori");
    private final JButton btnProject = createMenuCard("Project Event", "Jadwal acara & progres 0-100%");
    private final JButton btnRincian = createMenuCard("Transaksi Rincian Anggaran", "Master-detail biaya & penilaian vendor");
    private final JButton btnLaporan = createMenuCard("Pusat Laporan & Ekspor PDF", "Progress, Rekap Anggaran & Evaluasi Vendor");
    private final JButton btnRefresh = createMenuCard("Segarkan Ringkasan", "Muat ulang statistik dashboard");

    private final JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 14, 0));

    public FrmUtama() {
        setTitle("Menu Utama - Aplikasi Manajemen Jasa Event Organizer (Fariq Organizer)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);
        initComponents();
        terapkanHakAkses();
        muatRingkasan();
    }

    private JButton createMenuCard(String title, String subtitle) {
        JButton b = new JButton("<html><div style='text-align:center;'><b>" + title
                + "</b><br><span style='font-size:10px;color:#64748B;'>" + subtitle + "</span></div></html>");
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setBackground(UITheme.CARD_WHITE);
        b.setForeground(UITheme.NAVY);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(14, 12, 14, 12)
        ));
        return b;
    }

    private void initComponents() {
        JMenuBar menuBar = new JMenuBar();
        JMenu mMaster = new JMenu("Data Master");
        mMaster.add(miPengguna);
        mMaster.add(miKlien);
        mMaster.add(miPaket);
        mMaster.add(miVendor);

        JMenu mTransaksi = new JMenu("Transaksi");
        mTransaksi.add(miProject);
        mTransaksi.add(miRincian);

        JMenu mLaporan = new JMenu("Laporan");
        mLaporan.add(miLaporan);

        JMenu mSesi = new JMenu("Sesi");
        mSesi.add(miLogout);
        mSesi.addSeparator();
        mSesi.add(miKeluar);

        menuBar.add(mMaster);
        menuBar.add(mTransaksi);
        menuBar.add(mLaporan);
        menuBar.add(mSesi);
        setJMenuBar(menuBar);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UITheme.BG_CANVAS);

        Pengguna user = SessionManager.getCurrentUser();
        String infoUser = user != null
                ? "Login sebagai: " + user.getNamaLengkap() + "   |   Peran: " + user.getPeran()
                : "Pengguna tidak dikenal";

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(UITheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel hLeft = new JPanel(new BorderLayout(0, 4));
        hLeft.setOpaque(false);
        JLabel lblTitle = new JLabel("Dashboard Fariq Organizer");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblUser = new JLabel(infoUser);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(new Color(203, 213, 225));
        hLeft.add(lblTitle, BorderLayout.NORTH);
        hLeft.add(lblUser, BorderLayout.SOUTH);

        JButton btnHeaderLogout = UITheme.warningBtn("Logout / Ganti Akun");
        btnHeaderLogout.addActionListener(e -> prosesLogout());
        header.add(hLeft, BorderLayout.CENTER);
        header.add(btnHeaderLogout, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        kpiPanel.setOpaque(false);
        center.add(kpiPanel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 14, 14));
        grid.setOpaque(false);
        grid.add(btnPengguna);
        grid.add(btnKlien);
        grid.add(btnPaket);
        grid.add(btnVendor);
        grid.add(btnProject);
        grid.add(btnRincian);
        grid.add(btnLaporan);
        grid.add(btnRefresh);
        center.add(grid, BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);

        JLabel footer = new JLabel("Aplikasi Manajemen Jasa Event Organizer • Fariq Organizer • Pemrograman Desktop (Tahap 3 - Produk Akhir)", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);

        miPengguna.addActionListener(e -> bukaDialog(new FrmPengguna(this)));
        btnPengguna.addActionListener(e -> bukaDialog(new FrmPengguna(this)));

        miKlien.addActionListener(e -> bukaDialog(new FrmKlien(this)));
        btnKlien.addActionListener(e -> bukaDialog(new FrmKlien(this)));

        miPaket.addActionListener(e -> bukaDialog(new FrmPaketEvent(this)));
        btnPaket.addActionListener(e -> bukaDialog(new FrmPaketEvent(this)));

        miVendor.addActionListener(e -> bukaDialog(new FrmVendor(this)));
        btnVendor.addActionListener(e -> bukaDialog(new FrmVendor(this)));

        miProject.addActionListener(e -> bukaDialog(new FrmProjectEvent(this)));
        btnProject.addActionListener(e -> bukaDialog(new FrmProjectEvent(this)));

        miRincian.addActionListener(e -> bukaDialog(new FrmRincianAnggaran(this)));
        btnRincian.addActionListener(e -> bukaDialog(new FrmRincianAnggaran(this)));

        miLaporan.addActionListener(e -> bukaDialog(new FrmLaporan(this)));
        btnLaporan.addActionListener(e -> bukaDialog(new FrmLaporan(this)));

        btnRefresh.addActionListener(e -> muatRingkasan());
        miLogout.addActionListener(e -> prosesLogout());
        miKeluar.addActionListener(e -> System.exit(0));
    }

    private void bukaDialog(java.awt.Dialog dlg) {
        dlg.setVisible(true);
        muatRingkasan();
    }

    private void prosesLogout() {
        int ok = JOptionPane.showConfirmDialog(this,
                "Kembali ke halaman Login untuk mengganti akun?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            new FrmLogin().setVisible(true);
            dispose();
        }
    }

    private void muatRingkasan() {
        kpiPanel.removeAll();
        try {
            int jmlKlien = new KlienDao().findAll().size();
            int jmlVendor = new VendorDao().findActive().size();
            List<ProjectEvent> projects = new ProjectEventDao().findAll();
            BigDecimal totalAnggaran = BigDecimal.ZERO;
            for (ProjectEvent p : projects) {
                totalAnggaran = totalAnggaran.add(p.getAnggaranDisepakati());
            }
            kpiPanel.add(UITheme.createKpiCard("Total Project Event", projects.size() + " Acara", UITheme.NAVY));
            kpiPanel.add(UITheme.createKpiCard("Total Klien Terdaftar", jmlKlien + " Klien", UITheme.PRIMARY));
            kpiPanel.add(UITheme.createKpiCard("Vendor Aktif", jmlVendor + " Mitra", UITheme.TEAL));
            kpiPanel.add(UITheme.createKpiCard("Total Nilai Proyek", FormatUtil.formatRupiah(totalAnggaran), UITheme.AMBER));
        } catch (Exception ex) {
            kpiPanel.add(UITheme.createKpiCard("Status Basis Data", "Tidak terhubung", UITheme.DANGER));
        }
        kpiPanel.revalidate();
        kpiPanel.repaint();
    }

    private void terapkanHakAkses() {
        Pengguna user = SessionManager.getCurrentUser();
        if (user == null) return;
        String peran = user.getPeran();
        boolean isPM = "Project Manager".equals(peran);
        boolean isKeuangan = "Admin Keuangan".equals(peran);
        boolean isVendor = "Koordinator Vendor".equals(peran);

        miPengguna.setEnabled(isPM);   btnPengguna.setEnabled(isPM);
        miKlien.setEnabled(isPM);      btnKlien.setEnabled(isPM);
        miPaket.setEnabled(isPM);      btnPaket.setEnabled(isPM);
        miProject.setEnabled(isPM);    btnProject.setEnabled(isPM);
        miVendor.setEnabled(isVendor); btnVendor.setEnabled(isVendor);
        miRincian.setEnabled(isKeuangan || isVendor);
        btnRincian.setEnabled(isKeuangan || isVendor);
        miLaporan.setEnabled(true);
        btnLaporan.setEnabled(true);
    }
}

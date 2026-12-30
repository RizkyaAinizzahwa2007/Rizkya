package com.fariqorganizer.view;

import com.fariqorganizer.model.Pengguna;
import com.fariqorganizer.util.SessionManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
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
    private final JMenuItem miLogout = new JMenuItem("Logout");
    private final JMenuItem miKeluar = new JMenuItem("Keluar Aplikasi");

    private final JButton btnPengguna = new JButton("Master Pengguna");
    private final JButton btnKlien = new JButton("Master Klien");
    private final JButton btnPaket = new JButton("Master Paket Event");
    private final JButton btnVendor = new JButton("Master Vendor");
    private final JButton btnProject = new JButton("Project Event");
    private final JButton btnRincian = new JButton("Transaksi Rincian Anggaran");

    public FrmUtama() {
        setTitle("Menu Utama - Aplikasi Manajemen Jasa Event Organizer (Fariq Organizer)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);
        initComponents();
        terapkanHakAkses();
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

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBackground(new Color(245, 247, 250));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        Pengguna user = SessionManager.getCurrentUser();
        String infoUser = user != null
                ? "Login sebagai: " + user.getNamaLengkap() + "  |  Peran: " + user.getPeran()
                : "Pengguna tidak dikenal";

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(27, 54, 93));
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel lblTitle = new JLabel("Dashboard Fariq Organizer");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblUser = new JLabel(infoUser);
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblUser.setForeground(new Color(214, 228, 248));

        header.add(lblTitle, BorderLayout.NORTH);
        header.add(lblUser, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);
        JButton[] buttons = {btnPengguna, btnKlien, btnPaket, btnVendor, btnProject, btnRincian};
        for (JButton b : buttons) {
            b.setFont(new Font("SansSerif", Font.BOLD, 14));
            b.setBackground(Color.WHITE);
            b.setForeground(new Color(27, 54, 93));
            b.setFocusPainted(false);
            grid.add(b);
        }
        root.add(grid, BorderLayout.CENTER);

        JLabel footer = new JLabel("Aplikasi Manajemen Jasa Event Organizer - Pemrograman Desktop (Tahap 3 - Produk Akhir)", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.ITALIC, 11));
        footer.setForeground(Color.GRAY);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);

        miPengguna.addActionListener(e -> new FrmPengguna(this).setVisible(true));
        btnPengguna.addActionListener(e -> new FrmPengguna(this).setVisible(true));

        miKlien.addActionListener(e -> new FrmKlien(this).setVisible(true));
        btnKlien.addActionListener(e -> new FrmKlien(this).setVisible(true));

        miPaket.addActionListener(e -> new FrmPaketEvent(this).setVisible(true));
        btnPaket.addActionListener(e -> new FrmPaketEvent(this).setVisible(true));

        miVendor.addActionListener(e -> new FrmVendor(this).setVisible(true));
        btnVendor.addActionListener(e -> new FrmVendor(this).setVisible(true));

        miProject.addActionListener(e -> new FrmProjectEvent(this).setVisible(true));
        btnProject.addActionListener(e -> new FrmProjectEvent(this).setVisible(true));

        miRincian.addActionListener(e -> new FrmRincianAnggaran(this).setVisible(true));
        btnRincian.addActionListener(e -> new FrmRincianAnggaran(this).setVisible(true));
        miLaporan.addActionListener(e -> new FrmLaporan(this).setVisible(true));

        miLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                SessionManager.logout();
                new FrmLogin().setVisible(true);
                dispose();
            }
        });

        miKeluar.addActionListener(e -> System.exit(0));
    }

    /**
     * Mengaktifkan atau menonaktifkan menu sesuai peran pengguna (KNF-02).
     */
    private void terapkanHakAkses() {
        Pengguna user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }
        String peran = user.getPeran();
        boolean isPM = "Project Manager".equals(peran);
        boolean isKeuangan = "Admin Keuangan".equals(peran);
        boolean isVendor = "Koordinator Vendor".equals(peran);

        miPengguna.setEnabled(isPM);
        btnPengguna.setEnabled(isPM);

        miKlien.setEnabled(isPM);
        btnKlien.setEnabled(isPM);

        miPaket.setEnabled(isPM);
        btnPaket.setEnabled(isPM);

        miProject.setEnabled(isPM);
        btnProject.setEnabled(isPM);

        miVendor.setEnabled(isVendor);
        btnVendor.setEnabled(isVendor);

        miRincian.setEnabled(isKeuangan || isVendor);
        btnRincian.setEnabled(isKeuangan || isVendor);
    }
}

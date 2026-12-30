package com.fariqorganizer.view;

import com.fariqorganizer.dao.KlienDao;
import com.fariqorganizer.dao.PaketEventDao;
import com.fariqorganizer.dao.ProjectEventDao;
import com.fariqorganizer.model.Klien;
import com.fariqorganizer.model.PaketEvent;
import com.fariqorganizer.model.ProjectEvent;
import com.fariqorganizer.util.FormatUtil;
import com.fariqorganizer.util.SessionManager;
import com.fariqorganizer.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class FrmProjectEvent extends JDialog {

    private final ProjectEventDao dao = new ProjectEventDao();
    private final KlienDao klienDao = new KlienDao();
    private final PaketEventDao paketDao = new PaketEventDao();

    private final JTextField txtKode = new JTextField(14);
    private final JTextField txtNamaEvent = new JTextField(22);
    private final JComboBox<Klien> cmbKlien = new JComboBox<>();
    private final JComboBox<PaketEvent> cmbPaket = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField("2026-12-20", 12);
    private final JTextField txtLokasi = new JTextField(22);
    private final JTextField txtAnggaran = new JTextField(14);
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[]{"Perencanaan", "Persiapan", "Berlangsung", "Selesai", "Dibatalkan"});
    private final JSpinner spnProgres = new JSpinner(new SpinnerNumberModel(0, 0, 100, 5));
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilterStatus = new JComboBox<>(
            new String[]{"Semua", "Perencanaan", "Persiapan", "Berlangsung", "Selesai", "Dibatalkan"});

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<ProjectEvent> currentList;
    private int selectedId = -1;

    public FrmProjectEvent(Frame parent) {
        super(parent, "Pengelolaan Project Event & Progres - Fariq Organizer", true);
        setSize(1020, 640);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"Kode", "Nama Event", "Klien", "Paket", "Tanggal", "Anggaran", "Total Rincian", "Status", "Progres"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        initComponents();
        muatCombo();
        muatData();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);
        root.add(UITheme.createModuleHeader("Pengelolaan Project Event & Progres",
                "Buat jadwal acara baru, hubungkan klien & paket, serta perbarui progres 0-100%", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        UITheme.styleField(txtKode);
        UITheme.styleField(txtNamaEvent);
        UITheme.styleField(txtTanggal);
        UITheme.styleField(txtLokasi);
        UITheme.styleField(txtAnggaran);
        UITheme.styleField(txtCari);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.14; form.add(UITheme.createLabel("Kode Project *"), g);
        g.gridx = 1; g.weightx = 0.36; form.add(txtKode, g);
        g.gridx = 2; g.weightx = 0.16; form.add(UITheme.createLabel("Nama Event *"), g);
        g.gridx = 3; g.weightx = 0.34; form.add(txtNamaEvent, g);

        g.gridx = 0; g.gridy = 1; form.add(UITheme.createLabel("Klien *"), g);
        g.gridx = 1; form.add(cmbKlien, g);
        g.gridx = 2; form.add(UITheme.createLabel("Paket Event *"), g);
        g.gridx = 3; form.add(cmbPaket, g);

        g.gridx = 0; g.gridy = 2; form.add(UITheme.createLabel("Tanggal (YYYY-MM-DD) *"), g);
        g.gridx = 1; form.add(txtTanggal, g);
        g.gridx = 2; form.add(UITheme.createLabel("Lokasi Event *"), g);
        g.gridx = 3; form.add(txtLokasi, g);

        g.gridx = 0; g.gridy = 3; form.add(UITheme.createLabel("Anggaran Disepakati *"), g);
        g.gridx = 1; form.add(txtAnggaran, g);
        g.gridx = 2; form.add(UITheme.createLabel("Status / Progres (%)"), g);
        JPanel statusProg = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        statusProg.setOpaque(false);
        statusProg.add(cmbStatus);
        statusProg.add(spnProgres);
        g.gridx = 3; form.add(statusProg, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        JButton btnTambah = UITheme.primaryBtn("Tambah");
        JButton btnUbah = UITheme.warningBtn("Ubah / Update Progres");
        JButton btnHapus = UITheme.dangerBtn("Hapus");
        JButton btnReset = UITheme.secondaryBtn("Reset");
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
        actions.add(btnReset);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        searchPanel.setOpaque(false);
        JButton btnCari = UITheme.successBtn("Cari");
        searchPanel.add(new JLabel("Status:"));
        searchPanel.add(cmbFilterStatus);
        searchPanel.add(new JLabel("Cari:"));
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.add(actions, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(form, BorderLayout.CENTER);
        north.add(topBar, BorderLayout.SOUTH);

        body.add(north, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        cmbPaket.addActionListener(e -> {
            PaketEvent pe = (PaketEvent) cmbPaket.getSelectedItem();
            if (pe != null && selectedId < 0) {
                txtAnggaran.setText(pe.getHargaDasar().toPlainString());
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && currentList != null && row < currentList.size()) {
                ProjectEvent p = currentList.get(row);
                selectedId = p.getIdProject();
                txtKode.setText(p.getKodeProject());
                txtNamaEvent.setText(p.getNamaEvent());
                txtTanggal.setText(p.getTanggalEvent().toString());
                txtLokasi.setText(p.getLokasiEvent());
                txtAnggaran.setText(p.getAnggaranDisepakati().toPlainString());
                cmbStatus.setSelectedItem(p.getStatusProject());
                spnProgres.setValue(p.getPersentaseProgres());
                selectKlienById(p.getIdKlien());
                selectPaketById(p.getIdPaket());
            }
        });

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
    }

    private void muatCombo() {
        try {
            cmbKlien.removeAllItems();
            for (Klien k : klienDao.findAll()) cmbKlien.addItem(k);
            cmbPaket.removeAllItems();
            for (PaketEvent pk : paketDao.findAll()) cmbPaket.addItem(pk);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data referensi: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void selectKlienById(int id) {
        for (int i = 0; i < cmbKlien.getItemCount(); i++) {
            if (cmbKlien.getItemAt(i).getIdKlien() == id) { cmbKlien.setSelectedIndex(i); break; }
        }
    }

    private void selectPaketById(int id) {
        for (int i = 0; i < cmbPaket.getItemCount(); i++) {
            if (cmbPaket.getItemAt(i).getIdPaket() == id) { cmbPaket.setSelectedIndex(i); break; }
        }
    }

    private void muatData() {
        tableModel.setRowCount(0);
        try {
            currentList = dao.search(txtCari.getText(), String.valueOf(cmbFilterStatus.getSelectedItem()));
            for (ProjectEvent p : currentList) {
                tableModel.addRow(new Object[]{
                        p.getKodeProject(), p.getNamaEvent(), p.getNamaKlien(), p.getNamaPaket(),
                        p.getTanggalEvent(), FormatUtil.formatRupiah(p.getAnggaranDisepakati()),
                        FormatUtil.formatRupiah(p.getTotalAnggaran()), p.getStatusProject(),
                        p.getPersentaseProgres() + "%"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat project event: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan(boolean isUpdate) {
        if (txtKode.getText().trim().isEmpty() || txtNamaEvent.getText().trim().isEmpty()
                || txtLokasi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode project, nama event, dan lokasi wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Date tgl;
        try {
            tgl = Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-20).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal anggaran;
        try {
            anggaran = new BigDecimal(txtAnggaran.getText().trim());
            if (anggaran.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Anggaran tidak boleh negatif.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Anggaran harus berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih project pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Klien k = (Klien) cmbKlien.getSelectedItem();
        PaketEvent pk = (PaketEvent) cmbPaket.getSelectedItem();
        ProjectEvent p = new ProjectEvent();
        p.setIdProject(selectedId);
        p.setKodeProject(txtKode.getText().trim());
        p.setNamaEvent(txtNamaEvent.getText().trim());
        p.setIdKlien(k.getIdKlien());
        p.setIdPaket(pk.getIdPaket());
        p.setTanggalEvent(tgl);
        p.setLokasiEvent(txtLokasi.getText().trim());
        p.setAnggaranDisepakati(anggaran);
        p.setStatusProject(String.valueOf(cmbStatus.getSelectedItem()));
        p.setPersentaseProgres((Integer) spnProgres.getValue());
        p.setIdPengguna(SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getIdPengguna() : 1);

        try {
            if (isUpdate) {
                dao.update(p);
                JOptionPane.showMessageDialog(this, "Project event berhasil diperbarui.");
            } else {
                dao.insert(p);
                JOptionPane.showMessageDialog(this, "Project event berhasil ditambahkan.");
            }
            resetForm();
            muatData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan project: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih project yang akan dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Menghapus project juga akan menghapus seluruh rincian anggarannya (ON DELETE CASCADE). Lanjutkan?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                dao.delete(selectedId);
                JOptionPane.showMessageDialog(this, "Project event berhasil dihapus.");
                resetForm();
                muatData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus project: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtKode.setText("");
        txtNamaEvent.setText("");
        txtLokasi.setText("");
        txtAnggaran.setText("");
        cmbStatus.setSelectedIndex(0);
        spnProgres.setValue(0);
        table.clearSelection();
    }
}

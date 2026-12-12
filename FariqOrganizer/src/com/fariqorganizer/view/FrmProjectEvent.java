package com.fariqorganizer.view;

import com.fariqorganizer.dao.KlienDao;
import com.fariqorganizer.dao.PaketEventDao;
import com.fariqorganizer.dao.ProjectEventDao;
import com.fariqorganizer.model.Klien;
import com.fariqorganizer.model.PaketEvent;
import com.fariqorganizer.model.ProjectEvent;
import com.fariqorganizer.util.FormatUtil;
import com.fariqorganizer.util.SessionManager;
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
        super(parent, "Pengelolaan Project Event & Progres", true);
        setSize(960, 580);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"Kode", "Nama Event", "Klien", "Paket", "Tanggal", "Anggaran", "Total Rincian", "Status", "Progres"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        initComponents();
        muatCombo();
        muatData();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Project Event"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Kode Project *"), g);
        g.gridx = 1; form.add(txtKode, g);
        g.gridx = 2; form.add(new JLabel("Nama Event *"), g);
        g.gridx = 3; form.add(txtNamaEvent, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Klien *"), g);
        g.gridx = 1; form.add(cmbKlien, g);
        g.gridx = 2; form.add(new JLabel("Paket Event *"), g);
        g.gridx = 3; form.add(cmbPaket, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Tanggal (YYYY-MM-DD) *"), g);
        g.gridx = 1; form.add(txtTanggal, g);
        g.gridx = 2; form.add(new JLabel("Lokasi Event *"), g);
        g.gridx = 3; form.add(txtLokasi, g);

        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Anggaran Disepakati *"), g);
        g.gridx = 1; form.add(txtAnggaran, g);
        g.gridx = 2; form.add(new JLabel("Status / Progres (%)"), g);
        JPanel statusProg = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        statusProg.add(cmbStatus);
        statusProg.add(spnProgres);
        g.gridx = 3; form.add(statusProg, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah / Update Progres");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
        actions.add(btnReset);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCari = new JButton("Cari");
        searchPanel.add(new JLabel("Status:"));
        searchPanel.add(cmbFilterStatus);
        searchPanel.add(new JLabel("Cari:"));
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(actions, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout(6, 6));
        north.add(form, BorderLayout.CENTER);
        north.add(topBar, BorderLayout.SOUTH);

        root.add(north, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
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
            if (cmbKlien.getItemAt(i).getIdKlien() == id) {
                cmbKlien.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectPaketById(int id) {
        for (int i = 0; i < cmbPaket.getItemCount(); i++) {
            if (cmbPaket.getItemAt(i).getIdPaket() == id) {
                cmbPaket.setSelectedIndex(i);
                break;
            }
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

package com.fariqorganizer.view;

import com.fariqorganizer.dao.KlienDao;
import com.fariqorganizer.model.Klien;
import com.fariqorganizer.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class FrmKlien extends JDialog {

    private final KlienDao dao = new KlienDao();
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtInstansi = new JTextField(20);
    private final JTextField txtTelepon = new JTextField(15);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtAlamat = new JTextField(25);
    private final JTextField txtCari = new JTextField(18);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public FrmKlien(Frame parent) {
        super(parent, "Master Data Klien - Fariq Organizer", true);
        setSize(920, 600);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Klien", "Instansi", "No. Telepon", "Email", "Alamat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        initComponents();
        muatData("");
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);
        root.add(UITheme.createModuleHeader("Master Data Klien",
                "Kelola data pelanggan perorangan, instansi, dan perusahaan", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        UITheme.styleField(txtNama);
        UITheme.styleField(txtInstansi);
        UITheme.styleField(txtTelepon);
        UITheme.styleField(txtEmail);
        UITheme.styleField(txtAlamat);
        UITheme.styleField(txtCari);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.14; form.add(UITheme.createLabel("Nama Klien *"), g);
        g.gridx = 1; g.weightx = 0.36; form.add(txtNama, g);
        g.gridx = 2; g.weightx = 0.14; form.add(UITheme.createLabel("Instansi"), g);
        g.gridx = 3; g.weightx = 0.36; form.add(txtInstansi, g);

        g.gridx = 0; g.gridy = 1; form.add(UITheme.createLabel("No. Telepon *"), g);
        g.gridx = 1; form.add(txtTelepon, g);
        g.gridx = 2; form.add(UITheme.createLabel("Email"), g);
        g.gridx = 3; form.add(txtEmail, g);

        g.gridx = 0; g.gridy = 2; form.add(UITheme.createLabel("Alamat"), g);
        g.gridx = 1; g.gridwidth = 3; form.add(txtAlamat, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        JButton btnTambah = UITheme.primaryBtn("Tambah");
        JButton btnUbah = UITheme.warningBtn("Ubah");
        JButton btnHapus = UITheme.dangerBtn("Hapus");
        JButton btnReset = UITheme.secondaryBtn("Reset");
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
        actions.add(btnReset);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        searchPanel.setOpaque(false);
        JButton btnCari = UITheme.successBtn("Cari");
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

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNama.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                txtInstansi.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                txtTelepon.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                txtEmail.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                txtAlamat.setText(String.valueOf(tableModel.getValueAt(row, 5)));
            }
        });

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
    }

    private void muatData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Klien> list = dao.search(keyword);
            for (Klien k : list) {
                tableModel.addRow(new Object[]{
                        k.getIdKlien(), k.getNamaKlien(), k.getInstansi(),
                        k.getNoTelepon(), k.getEmail(), k.getAlamat()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data klien: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validasi() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama klien wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        String telp = txtTelepon.getText().trim();
        if (telp.isEmpty() || !telp.matches("[0-9+\\-]{8,15}")) {
            JOptionPane.showMessageDialog(this, "No. telepon wajib berupa 8-15 digit angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void simpan(boolean isUpdate) {
        if (!validasi()) return;
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data klien pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Klien k = new Klien(selectedId, txtNama.getText().trim(), txtInstansi.getText().trim(),
                txtTelepon.getText().trim(), txtEmail.getText().trim(), txtAlamat.getText().trim());
        try {
            if (isUpdate) {
                dao.update(k);
                JOptionPane.showMessageDialog(this, "Data klien berhasil diperbarui.");
            } else {
                dao.insert(k);
                JOptionPane.showMessageDialog(this, "Data klien berhasil ditambahkan.");
            }
            resetForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data klien: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data klien yang akan dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data klien ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                dao.delete(selectedId);
                JOptionPane.showMessageDialog(this, "Data klien berhasil dihapus.");
                resetForm();
                muatData(txtCari.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Data klien tidak dapat dihapus (kemungkinan masih dipakai pada Project Event):\n" + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        txtInstansi.setText("");
        txtTelepon.setText("");
        txtEmail.setText("");
        txtAlamat.setText("");
        table.clearSelection();
    }
}

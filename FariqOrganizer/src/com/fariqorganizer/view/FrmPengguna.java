package com.fariqorganizer.view;

import com.fariqorganizer.dao.PenggunaDao;
import com.fariqorganizer.model.Pengguna;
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
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class FrmPengguna extends JDialog {

    private final PenggunaDao dao = new PenggunaDao();
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cmbPeran = new JComboBox<>(
            new String[]{"Project Manager", "Admin Keuangan", "Koordinator Vendor"});
    private final JCheckBox chkAktif = new JCheckBox("Akun Aktif", true);
    private final JTextField txtCari = new JTextField(16);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public FrmPengguna(Frame parent) {
        super(parent, "Master Data Pengguna - Fariq Organizer", true);
        setSize(900, 580);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Username", "Nama Lengkap", "Peran", "Status"}, 0) {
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
        root.add(UITheme.createModuleHeader("Master Data Pengguna",
                "Kelola akun, peran, dan kata sandi pengguna (hash BCrypt)", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        UITheme.styleField(txtUsername);
        UITheme.styleField(txtNama);
        UITheme.styleField(txtCari);
        chkAktif.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.15; form.add(UITheme.createLabel("Username *"), g);
        g.gridx = 1; g.weightx = 0.35; form.add(txtUsername, g);
        g.gridx = 2; g.weightx = 0.15; form.add(UITheme.createLabel("Kata Sandi *"), g);
        g.gridx = 3; g.weightx = 0.35; form.add(UITheme.createPasswordWithEye(txtPassword), g);

        g.gridx = 0; g.gridy = 1; form.add(UITheme.createLabel("Nama Lengkap *"), g);
        g.gridx = 1; form.add(txtNama, g);
        g.gridx = 2; form.add(UITheme.createLabel("Peran *"), g);
        g.gridx = 3; form.add(cmbPeran, g);

        g.gridx = 0; g.gridy = 2; form.add(UITheme.createLabel("Status"), g);
        g.gridx = 1; form.add(chkAktif, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.setOpaque(false);
        JButton btnTambah = UITheme.primaryBtn("Tambah");
        JButton btnUbah = UITheme.warningBtn("Ubah");
        JButton btnNonaktif = UITheme.dangerBtn("Nonaktifkan");
        JButton btnReset = UITheme.secondaryBtn("Reset");
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnNonaktif);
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
                txtUsername.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                txtNama.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                cmbPeran.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 3)));
                chkAktif.setSelected("Aktif".equals(tableModel.getValueAt(row, 4)));
                txtPassword.setText("");
            }
        });

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnNonaktif.addActionListener(e -> nonaktifkan());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
    }

    private void muatData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Pengguna> list = dao.search(keyword);
            for (Pengguna p : list) {
                tableModel.addRow(new Object[]{
                        p.getIdPengguna(), p.getUsername(), p.getNamaLengkap(),
                        p.getPeran(), p.isStatusAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pengguna: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan(boolean isUpdate) {
        String username = txtUsername.getText().trim();
        String nama = txtNama.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan nama lengkap wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isUpdate && password.length() < 5) {
            JOptionPane.showMessageDialog(this, "Kata sandi wajib diisi minimal 5 karakter.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengguna pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pengguna p = new Pengguna(selectedId, username, null, nama,
                String.valueOf(cmbPeran.getSelectedItem()), chkAktif.isSelected());
        try {
            if (isUpdate) {
                dao.update(p, password);
                JOptionPane.showMessageDialog(this, "Data pengguna berhasil diperbarui.");
            } else {
                dao.insert(p, password);
                JOptionPane.showMessageDialog(this, "Pengguna baru berhasil ditambahkan (kata sandi di-hash BCrypt).");
            }
            resetForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pengguna: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nonaktifkan() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengguna terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            dao.nonaktifkan(selectedId);
            JOptionPane.showMessageDialog(this, "Pengguna berhasil dinonaktifkan.");
            resetForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menonaktifkan pengguna: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtUsername.setText("");
        txtPassword.setText("");
        txtNama.setText("");
        cmbPeran.setSelectedIndex(0);
        chkAktif.setSelected(true);
        table.clearSelection();
    }
}

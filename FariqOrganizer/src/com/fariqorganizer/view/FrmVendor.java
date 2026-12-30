package com.fariqorganizer.view;

import com.fariqorganizer.dao.VendorDao;
import com.fariqorganizer.model.Vendor;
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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class FrmVendor extends JDialog {

    private final VendorDao dao = new VendorDao();
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cmbKategori = new JComboBox<>(
            new String[]{"Katering", "Dekorasi", "Tata Suara", "Dokumentasi", "Perlengkapan", "Venue", "Lainnya"});
    private final JTextField txtKontak = new JTextField(16);
    private final JTextField txtAlamat = new JTextField(25);
    private final JCheckBox chkAktif = new JCheckBox("Vendor Aktif", true);
    private final JTextField txtCari = new JTextField(16);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public FrmVendor(Frame parent) {
        super(parent, "Master Data Vendor - Fariq Organizer", true);
        setSize(920, 580);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Vendor", "Kategori", "Kontak", "Alamat", "Status"}, 0) {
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
        root.add(UITheme.createModuleHeader("Master Data Vendor",
                "Kelola mitra vendor katering, dekorasi, tata suara, dokumentasi, dan perlengkapan", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        UITheme.styleField(txtNama);
        UITheme.styleField(txtKontak);
        UITheme.styleField(txtAlamat);
        UITheme.styleField(txtCari);
        chkAktif.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.14; form.add(UITheme.createLabel("Nama Vendor *"), g);
        g.gridx = 1; g.weightx = 0.36; form.add(txtNama, g);
        g.gridx = 2; g.weightx = 0.14; form.add(UITheme.createLabel("Kategori *"), g);
        g.gridx = 3; g.weightx = 0.36; form.add(cmbKategori, g);

        g.gridx = 0; g.gridy = 1; form.add(UITheme.createLabel("Kontak *"), g);
        g.gridx = 1; form.add(txtKontak, g);
        g.gridx = 2; form.add(UITheme.createLabel("Status"), g);
        g.gridx = 3; form.add(chkAktif, g);

        g.gridx = 0; g.gridy = 2; form.add(UITheme.createLabel("Alamat"), g);
        g.gridx = 1; g.gridwidth = 3; form.add(txtAlamat, g);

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
                txtNama.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                cmbKategori.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 2)));
                txtKontak.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                txtAlamat.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                chkAktif.setSelected("Aktif".equals(tableModel.getValueAt(row, 5)));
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
            List<Vendor> list = dao.search(keyword);
            for (Vendor v : list) {
                tableModel.addRow(new Object[]{
                        v.getIdVendor(), v.getNamaVendor(), v.getKategori(),
                        v.getKontak(), v.getAlamat(), v.isStatusAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat vendor: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan(boolean isUpdate) {
        if (txtNama.getText().trim().isEmpty() || txtKontak.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama vendor dan kontak wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih vendor pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Vendor v = new Vendor(selectedId, txtNama.getText().trim(),
                String.valueOf(cmbKategori.getSelectedItem()), txtKontak.getText().trim(),
                txtAlamat.getText().trim(), chkAktif.isSelected());
        try {
            if (isUpdate) {
                dao.update(v);
                JOptionPane.showMessageDialog(this, "Data vendor berhasil diperbarui.");
            } else {
                dao.insert(v);
                JOptionPane.showMessageDialog(this, "Data vendor berhasil ditambahkan.");
            }
            resetForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan vendor: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nonaktifkan() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih vendor terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            dao.nonaktifkan(selectedId);
            JOptionPane.showMessageDialog(this, "Vendor berhasil dinonaktifkan.");
            resetForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menonaktifkan vendor: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        txtKontak.setText("");
        txtAlamat.setText("");
        chkAktif.setSelected(true);
        table.clearSelection();
    }
}

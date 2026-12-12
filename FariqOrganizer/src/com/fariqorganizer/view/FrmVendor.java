package com.fariqorganizer.view;

import com.fariqorganizer.dao.VendorDao;
import com.fariqorganizer.model.Vendor;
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
    private final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    private final JTextField txtCari = new JTextField(16);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public FrmVendor(Frame parent) {
        super(parent, "Master Data Vendor", true);
        setSize(820, 520);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Vendor", "Kategori", "Kontak", "Alamat", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        initComponents();
        muatData("");
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Data Vendor"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Nama Vendor *"), g);
        g.gridx = 1; form.add(txtNama, g);
        g.gridx = 2; form.add(new JLabel("Kategori *"), g);
        g.gridx = 3; form.add(cmbKategori, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Kontak *"), g);
        g.gridx = 1; form.add(txtKontak, g);
        g.gridx = 2; form.add(new JLabel("Status"), g);
        g.gridx = 3; form.add(chkAktif, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Alamat"), g);
        g.gridx = 1; g.gridwidth = 3; form.add(txtAlamat, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnNonaktif = new JButton("Nonaktifkan");
        JButton btnReset = new JButton("Reset");
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnNonaktif);
        actions.add(btnReset);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCari = new JButton("Cari");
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

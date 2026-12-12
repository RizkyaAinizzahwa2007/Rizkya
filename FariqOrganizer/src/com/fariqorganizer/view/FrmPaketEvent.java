package com.fariqorganizer.view;

import com.fariqorganizer.dao.PaketEventDao;
import com.fariqorganizer.model.PaketEvent;
import com.fariqorganizer.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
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

public class FrmPaketEvent extends JDialog {

    private final PaketEventDao dao = new PaketEventDao();
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtHarga = new JTextField(16);
    private final JTextField txtDeskripsi = new JTextField(30);
    private final JTextField txtCari = new JTextField(16);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;
    private List<PaketEvent> currentList;

    public FrmPaketEvent(Frame parent) {
        super(parent, "Master Data Paket Event", true);
        setSize(800, 500);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Paket", "Deskripsi", "Harga Dasar"}, 0) {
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
        form.setBorder(BorderFactory.createTitledBorder("Form Paket Event"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Nama Paket *"), g);
        g.gridx = 1; form.add(txtNama, g);
        g.gridx = 2; form.add(new JLabel("Harga Dasar (Rp) *"), g);
        g.gridx = 3; form.add(txtHarga, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Deskripsi"), g);
        g.gridx = 1; g.gridwidth = 3; form.add(txtDeskripsi, g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        actions.add(btnTambah);
        actions.add(btnUbah);
        actions.add(btnHapus);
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
            if (row >= 0 && currentList != null && row < currentList.size()) {
                PaketEvent p = currentList.get(row);
                selectedId = p.getIdPaket();
                txtNama.setText(p.getNamaPaket());
                txtDeskripsi.setText(p.getDeskripsi());
                txtHarga.setText(p.getHargaDasar().toPlainString());
            }
        });

        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> muatData(txtCari.getText()));
    }

    private void muatData(String keyword) {
        tableModel.setRowCount(0);
        try {
            currentList = dao.search(keyword);
            for (PaketEvent p : currentList) {
                tableModel.addRow(new Object[]{
                        p.getIdPaket(), p.getNamaPaket(), p.getDeskripsi(),
                        FormatUtil.formatRupiah(p.getHargaDasar())
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat paket event: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan(boolean isUpdate) {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama paket wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal harga;
        try {
            harga = new BigDecimal(txtHarga.getText().trim());
            if (harga.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Harga dasar tidak boleh bernilai negatif.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dasar harus berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isUpdate && selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih paket pada tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PaketEvent p = new PaketEvent(selectedId, nama, txtDeskripsi.getText().trim(), harga);
        try {
            if (isUpdate) {
                dao.update(p);
                JOptionPane.showMessageDialog(this, "Paket event berhasil diperbarui.");
            } else {
                dao.insert(p);
                JOptionPane.showMessageDialog(this, "Paket event berhasil ditambahkan.");
            }
            resetForm();
            muatData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan paket: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih paket yang akan dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus paket ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                dao.delete(selectedId);
                JOptionPane.showMessageDialog(this, "Paket event berhasil dihapus.");
                resetForm();
                muatData(txtCari.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Paket tidak dapat dihapus (sedang dipakai project):\n" + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = -1;
        txtNama.setText("");
        txtHarga.setText("");
        txtDeskripsi.setText("");
        table.clearSelection();
    }
}

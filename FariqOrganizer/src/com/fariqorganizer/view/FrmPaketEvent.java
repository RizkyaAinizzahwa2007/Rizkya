package com.fariqorganizer.view;

import com.fariqorganizer.dao.PaketEventDao;
import com.fariqorganizer.model.PaketEvent;
import com.fariqorganizer.util.FormatUtil;
import com.fariqorganizer.util.UITheme;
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
        super(parent, "Master Data Paket Event - Fariq Organizer", true);
        setSize(900, 560);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Paket", "Deskripsi", "Harga Dasar"}, 0) {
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
        root.add(UITheme.createModuleHeader("Master Data Paket Event",
                "Kelola katalog paket layanan acara beserta harga dasarnya", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        UITheme.styleField(txtNama);
        UITheme.styleField(txtHarga);
        UITheme.styleField(txtDeskripsi);
        UITheme.styleField(txtCari);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.15; form.add(UITheme.createLabel("Nama Paket *"), g);
        g.gridx = 1; g.weightx = 0.35; form.add(txtNama, g);
        g.gridx = 2; g.weightx = 0.18; form.add(UITheme.createLabel("Harga Dasar (Rp) *"), g);
        g.gridx = 3; g.weightx = 0.32; form.add(txtHarga, g);

        g.gridx = 0; g.gridy = 1; form.add(UITheme.createLabel("Deskripsi"), g);
        g.gridx = 1; g.gridwidth = 3; form.add(txtDeskripsi, g);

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
        txtCari.addActionListener(e -> muatData(txtCari.getText()));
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

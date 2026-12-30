package com.fariqorganizer.view;

import com.fariqorganizer.dao.DetailAnggaranDao;
import com.fariqorganizer.dao.ProjectEventDao;
import com.fariqorganizer.dao.VendorDao;
import com.fariqorganizer.model.DetailAnggaran;
import com.fariqorganizer.model.ProjectEvent;
import com.fariqorganizer.model.Vendor;
import com.fariqorganizer.util.FormatUtil;
import com.fariqorganizer.util.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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

public class FrmRincianAnggaran extends JDialog {

    private final ProjectEventDao projectDao = new ProjectEventDao();
    private final VendorDao vendorDao = new VendorDao();
    private final DetailAnggaranDao detailDao = new DetailAnggaranDao();

    private final JComboBox<ProjectEvent> cmbProject = new JComboBox<>();
    private final JComboBox<Object> cmbVendor = new JComboBox<>();
    private final JTextField txtNamaItem = new JTextField(20);
    private final JTextField txtJumlah = new JTextField("1", 6);
    private final JTextField txtHarga = new JTextField(12);
    private final JComboBox<String> cmbStatusItem = new JComboBox<>(
            new String[]{"Belum Dipesan", "Dipesan", "Selesai"});
    private final JComboBox<String> cmbNilaiVendor = new JComboBox<>(
            new String[]{"Belum Dinilai", "1", "2", "3", "4", "5"});
    private final JTextField txtCatatan = new JTextField(22);

    private final JLabel lblAnggaranDisepakati = new JLabel("Rp0");
    private final JLabel lblTotalRincian = new JLabel("Rp0");
    private final JLabel lblSisaAnggaran = new JLabel("Rp0");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<DetailAnggaran> draftItems = new ArrayList<>();

    public FrmRincianAnggaran(Frame parent) {
        super(parent, "Transaksi Rincian Anggaran & Penugasan Vendor - Fariq Organizer", true);
        setSize(1040, 680);
        setLocationRelativeTo(parent);

        tableModel = new DefaultTableModel(
                new Object[]{"Nama Item", "Vendor", "Jumlah", "Harga Satuan", "Subtotal", "Status Item", "Nilai (1-5)", "Catatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        initComponents();
        muatReferensi();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);
        root.add(UITheme.createModuleHeader("Transaksi Rincian Anggaran & Penugasan Vendor",
                "Penyusunan biaya acara master-detail dengan hitung otomatis & transaksi commit/rollback", this), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        headerPanel.setBackground(UITheme.CARD_WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        headerPanel.add(UITheme.createLabel("1. Pilih Project Event:"));
        headerPanel.add(cmbProject);

        JPanel itemPanel = new JPanel(new GridBagLayout());
        itemPanel.setBackground(UITheme.CARD_WHITE);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        UITheme.styleField(txtNamaItem);
        UITheme.styleField(txtJumlah);
        UITheme.styleField(txtHarga);
        UITheme.styleField(txtCatatan);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; g.weightx = 0.14; itemPanel.add(UITheme.createLabel("Nama Item *"), g);
        g.gridx = 1; g.weightx = 0.36; itemPanel.add(txtNamaItem, g);
        g.gridx = 2; g.weightx = 0.15; itemPanel.add(UITheme.createLabel("Vendor (Opsional)"), g);
        g.gridx = 3; g.weightx = 0.35; itemPanel.add(cmbVendor, g);

        g.gridx = 0; g.gridy = 1; itemPanel.add(UITheme.createLabel("Jumlah (>=1) *"), g);
        g.gridx = 1; itemPanel.add(txtJumlah, g);
        g.gridx = 2; itemPanel.add(UITheme.createLabel("Harga Satuan (Rp) *"), g);
        g.gridx = 3; itemPanel.add(txtHarga, g);

        g.gridx = 0; g.gridy = 2; itemPanel.add(UITheme.createLabel("Status Item"), g);
        g.gridx = 1; itemPanel.add(cmbStatusItem, g);
        g.gridx = 2; itemPanel.add(UITheme.createLabel("Nilai Vendor (1-5)"), g);
        g.gridx = 3; itemPanel.add(cmbNilaiVendor, g);

        g.gridx = 0; g.gridy = 3; itemPanel.add(UITheme.createLabel("Catatan Evaluasi"), g);
        g.gridx = 1; g.gridwidth = 3; itemPanel.add(txtCatatan, g);

        JPanel itemActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        itemActions.setOpaque(false);
        JButton btnTambahItem = UITheme.primaryBtn("Tambah Item");
        JButton btnUbahItem = UITheme.warningBtn("Ubah Item Terpilih");
        JButton btnHapusItem = UITheme.dangerBtn("Hapus Item Terpilih");
        itemActions.add(btnTambahItem);
        itemActions.add(btnUbahItem);
        itemActions.add(btnHapusItem);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(headerPanel, BorderLayout.NORTH);
        north.add(itemPanel, BorderLayout.CENTER);
        north.add(itemActions, BorderLayout.SOUTH);

        JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.add(buatKotakRingkasan("Anggaran Disepakati", lblAnggaranDisepakati, UITheme.NAVY));
        summary.add(buatKotakRingkasan("Total Rincian", lblTotalRincian, UITheme.PRIMARY));
        summary.add(buatKotakRingkasan("Sisa Anggaran", lblSisaAnggaran, UITheme.TEAL));

        JButton btnSimpanTransaksi = UITheme.successBtn("Simpan Transaksi (Commit)");
        btnSimpanTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel south = new JPanel(new BorderLayout(12, 0));
        south.setOpaque(false);
        south.add(summary, BorderLayout.CENTER);
        south.add(btnSimpanTransaksi, BorderLayout.EAST);

        body.add(north, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        cmbProject.addActionListener(e -> muatDetailProject());
        btnTambahItem.addActionListener(e -> tambahAtauUbahItem(false));
        btnUbahItem.addActionListener(e -> tambahAtauUbahItem(true));
        btnHapusItem.addActionListener(e -> hapusItemTerpilih());
        btnSimpanTransaksi.addActionListener(e -> simpanTransaksi());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && row < draftItems.size()) {
                DetailAnggaran d = draftItems.get(row);
                txtNamaItem.setText(d.getNamaItem());
                txtJumlah.setText(String.valueOf(d.getJumlah()));
                txtHarga.setText(d.getHargaSatuan().toPlainString());
                cmbStatusItem.setSelectedItem(d.getStatusItem());
                cmbNilaiVendor.setSelectedItem(d.getNilaiVendor() == null ? "Belum Dinilai" : String.valueOf(d.getNilaiVendor()));
                txtCatatan.setText(d.getCatatanEvaluasi() == null ? "" : d.getCatatanEvaluasi());
                pilihVendorCombo(d.getIdVendor());
            }
        });
    }

    private JPanel buatKotakRingkasan(String judul, JLabel nilai, Color warna) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setBackground(UITheme.CARD_WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, warna),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12))));
        JLabel l = new JLabel(judul);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(UITheme.TEXT_MUTED);
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 15));
        nilai.setForeground(warna);
        p.add(l, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private void muatReferensi() {
        try {
            cmbVendor.removeAllItems();
            cmbVendor.addItem("-- Tanpa Vendor --");
            for (Vendor v : vendorDao.findActive()) cmbVendor.addItem(v);
            cmbProject.removeAllItems();
            for (ProjectEvent pe : projectDao.findAll()) cmbProject.addItem(pe);
            muatDetailProject();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data referensi: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihVendorCombo(Integer idVendor) {
        if (idVendor == null) { cmbVendor.setSelectedIndex(0); return; }
        for (int i = 1; i < cmbVendor.getItemCount(); i++) {
            Vendor v = (Vendor) cmbVendor.getItemAt(i);
            if (v.getIdVendor() == idVendor) { cmbVendor.setSelectedIndex(i); return; }
        }
        cmbVendor.setSelectedIndex(0);
    }

    private void muatDetailProject() {
        ProjectEvent pe = (ProjectEvent) cmbProject.getSelectedItem();
        draftItems.clear();
        if (pe == null) { refreshTabelDanRingkasan(); return; }
        try {
            draftItems.addAll(detailDao.findByProject(pe.getIdProject()));
            refreshTabelDanRingkasan();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat rincian anggaran: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahAtauUbahItem(boolean isUpdate) {
        String namaItem = txtNamaItem.getText().trim();
        if (namaItem.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama item wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah < 1) {
                JOptionPane.showMessageDialog(this, "Jumlah item minimal 1.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa bilangan bulat >= 1.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal harga;
        try {
            harga = new BigDecimal(txtHarga.getText().trim());
            if (harga.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Harga satuan tidak boleh bernilai negatif.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga satuan harus berupa angka yang valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (isUpdate && selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris item pada tabel untuk diubah.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DetailAnggaran d = isUpdate ? draftItems.get(selectedRow) : new DetailAnggaran();
        d.setNamaItem(namaItem);
        d.setJumlah(jumlah);
        d.setHargaSatuan(harga);
        d.setSubtotal(harga.multiply(BigDecimal.valueOf(jumlah)));
        d.setStatusItem(String.valueOf(cmbStatusItem.getSelectedItem()));

        Object vObj = cmbVendor.getSelectedItem();
        if (vObj instanceof Vendor) {
            Vendor v = (Vendor) vObj;
            d.setIdVendor(v.getIdVendor());
            d.setNamaVendor(v.getNamaVendor());
        } else {
            d.setIdVendor(null);
            d.setNamaVendor("-");
        }

        String nilaiStr = String.valueOf(cmbNilaiVendor.getSelectedItem());
        d.setNilaiVendor("Belum Dinilai".equals(nilaiStr) ? null : Integer.parseInt(nilaiStr));
        d.setCatatanEvaluasi(txtCatatan.getText().trim());

        if (!isUpdate) draftItems.add(d);
        refreshTabelDanRingkasan();
        txtNamaItem.setText("");
        txtJumlah.setText("1");
        txtHarga.setText("");
        txtCatatan.setText("");
    }

    private void hapusItemTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris item yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus item terpilih dari daftar?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            draftItems.remove(row);
            refreshTabelDanRingkasan();
        }
    }

    private void refreshTabelDanRingkasan() {
        tableModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (DetailAnggaran d : draftItems) {
            BigDecimal sub = d.getHargaSatuan().multiply(BigDecimal.valueOf(d.getJumlah()));
            d.setSubtotal(sub);
            total = total.add(sub);
            tableModel.addRow(new Object[]{
                    d.getNamaItem(),
                    d.getNamaVendor() == null ? "-" : d.getNamaVendor(),
                    d.getJumlah(),
                    FormatUtil.formatRupiah(d.getHargaSatuan()),
                    FormatUtil.formatRupiah(sub),
                    d.getStatusItem(),
                    d.getNilaiVendor() == null ? "-" : d.getNilaiVendor(),
                    d.getCatatanEvaluasi() == null ? "" : d.getCatatanEvaluasi()
            });
        }
        ProjectEvent pe = (ProjectEvent) cmbProject.getSelectedItem();
        BigDecimal disepakati = pe != null ? pe.getAnggaranDisepakati() : BigDecimal.ZERO;
        BigDecimal sisa = disepakati.subtract(total);

        lblAnggaranDisepakati.setText(FormatUtil.formatRupiah(disepakati));
        lblTotalRincian.setText(FormatUtil.formatRupiah(total));
        lblSisaAnggaran.setText(FormatUtil.formatRupiah(sisa));
        lblSisaAnggaran.setForeground(sisa.compareTo(BigDecimal.ZERO) < 0 ? UITheme.DANGER : UITheme.TEAL);
    }

    private void simpanTransaksi() {
        ProjectEvent pe = (ProjectEvent) cmbProject.getSelectedItem();
        if (pe == null) {
            JOptionPane.showMessageDialog(this, "Pilih project event terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DetailAnggaran d : draftItems) {
            total = total.add(d.getHargaSatuan().multiply(BigDecimal.valueOf(d.getJumlah())));
        }
        if (total.compareTo(pe.getAnggaranDisepakati()) > 0) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Peringatan: Total rincian melebihi anggaran yang disepakati (sisa anggaran negatif).\nTetap simpan transaksi?",
                    "Peringatan Selisih Anggaran", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;
        }

        try {
            detailDao.simpanTransaksiAnggaran(pe.getIdProject(), draftItems);
            pe.setTotalAnggaran(total);
            JOptionPane.showMessageDialog(this,
                    "Transaksi rincian anggaran berhasil disimpan (commit) dan total anggaran project diperbarui.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Transaksi gagal dan telah dibatalkan (rollback):\n" + ex.getMessage(),
                    "Kesalahan Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package com.fariqorganizer.view;

import com.fariqorganizer.dao.PenggunaDao;
import com.fariqorganizer.model.Pengguna;
import com.fariqorganizer.util.SessionManager;
import com.fariqorganizer.util.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class FrmLogin extends JFrame {

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = UITheme.primaryBtn("Masuk");
    private final JButton btnKeluar = UITheme.secondaryBtn("Keluar");
    private final PenggunaDao penggunaDao = new PenggunaDao();

    public FrmLogin() {
        setTitle("Login - Aplikasi Manajemen Jasa Event Organizer (Fariq Organizer)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(490, 390);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(UITheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel lblJudul = new JLabel("FARIQ ORGANIZER", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Aplikasi Manajemen Jasa Event Organizer", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));

        header.add(lblJudul, BorderLayout.CENTER);
        header.add(lblSub, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel cardWrap = new JPanel(new BorderLayout());
        cardWrap.setBackground(UITheme.BG_CANVAS);
        cardWrap.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CARD_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_SOFT, 1),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        UITheme.styleField(txtUsername);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblWelcome = new JLabel("Silakan masuk menggunakan akun terdaftar");
        lblWelcome.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblWelcome.setForeground(UITheme.TEXT_MUTED);
        form.add(lblWelcome, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.28;
        form.add(UITheme.createLabel("Username"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.72;
        form.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.28;
        form.add(UITheme.createLabel("Kata Sandi"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.72;
        form.add(UITheme.createPasswordWithEye(txtPassword), gbc);

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnLogin.setPreferredSize(new Dimension(130, 36));
        btnKeluar.setPreferredSize(new Dimension(110, 36));
        btnPanel.add(btnLogin);
        btnPanel.add(btnKeluar);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 2, 6);
        form.add(btnPanel, gbc);

        cardWrap.add(form, BorderLayout.CENTER);
        root.add(cardWrap, BorderLayout.CENTER);
        setContentPane(root);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        btnKeluar.addActionListener(e -> System.exit(0));
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan kata sandi wajib diisi.",
                    "Validasi Masukan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Pengguna user = penggunaDao.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Username atau kata sandi salah, atau akun tidak aktif.",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }
            SessionManager.setCurrentUser(user);
            new FrmUtama().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke basis data:\n" + ex.getMessage(),
                    "Kesalahan Koneksi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package com.fariqorganizer.view;

import com.fariqorganizer.dao.PenggunaDao;
import com.fariqorganizer.model.Pengguna;
import com.fariqorganizer.util.SessionManager;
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
    private final JButton btnLogin = new JButton("Masuk");
    private final JButton btnKeluar = new JButton("Keluar");
    private final PenggunaDao penggunaDao = new PenggunaDao();

    public FrmLogin() {
        setTitle("Login - Aplikasi Manajemen Event Organizer (Fariq Organizer)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 320);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(27, 54, 93));
        header.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lblJudul = new JLabel("FARIQ ORGANIZER", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Aplikasi Manajemen Jasa Event Organizer", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(210, 224, 245));

        header.add(lblJudul, BorderLayout.CENTER);
        header.add(lblSub, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 15, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        form.add(new JLabel("Username"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        form.add(new JLabel("Kata Sandi"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(txtPassword, gbc);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnLogin.setPreferredSize(new Dimension(110, 34));
        btnLogin.setBackground(new Color(27, 54, 93));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnKeluar.setPreferredSize(new Dimension(100, 34));

        btnPanel.add(btnLogin);
        btnPanel.add(btnKeluar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 4, 6);
        form.add(btnPanel, gbc);

        root.add(form, BorderLayout.CENTER);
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

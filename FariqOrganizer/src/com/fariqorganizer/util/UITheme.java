package com.fariqorganizer.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Tema visual terpadu (warna, tipografi, header, tombol, tabel, dan toggle sandi)
 * untuk seluruh antarmuka aplikasi Fariq Organizer.
 */
public class UITheme {

    public static final Color NAVY = new Color(27, 54, 93);
    public static final Color NAVY_DARK = new Color(18, 38, 68);
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color TEAL = new Color(15, 118, 110);
    public static final Color AMBER = new Color(217, 119, 6);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color BG_CANVAS = new Color(241, 245, 249);
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color BORDER_SOFT = new Color(203, 213, 225);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color ZEBRA = new Color(248, 250, 252);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BTN = new Font("Segoe UI", Font.BOLD, 12);

    /**
     * Header seragam untuk setiap form modul dengan tombol "Kembali ke Menu Utama".
     */
    public static JPanel createModuleHeader(String title, String subtitle, Window windowToClose) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel left = new JPanel(new BorderLayout(0, 3));
        left.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_SUBTITLE);
        lblSub.setForeground(new Color(203, 213, 225));
        left.add(lblTitle, BorderLayout.NORTH);
        left.add(lblSub, BorderLayout.SOUTH);

        JButton btnBack = createButton("← Kembali ke Menu Utama", new Color(51, 86, 136), Color.WHITE);
        btnBack.addActionListener(e -> windowToClose.dispose());

        header.add(left, BorderLayout.CENTER);
        header.add(btnBack, BorderLayout.EAST);
        return header;
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(FONT_BTN);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        return b;
    }

    public static JButton primaryBtn(String text)   { return createButton(text, PRIMARY, Color.WHITE); }
    public static JButton successBtn(String text)   { return createButton(text, TEAL, Color.WHITE); }
    public static JButton warningBtn(String text)   { return createButton(text, AMBER, Color.WHITE); }
    public static JButton dangerBtn(String text)    { return createButton(text, DANGER, Color.WHITE); }
    public static JButton secondaryBtn(String text) { return createButton(text, new Color(226, 232, 240), TEXT_DARK); }

    public static void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 30));
    }

    /**
     * Membuat panel input kata sandi lengkap dengan tombol mata (Tampilkan/Sembunyikan).
     */
    public static JPanel createPasswordWithEye(JPasswordField passwordField) {
        styleField(passwordField);
        final char defaultEcho = passwordField.getEchoChar() == 0 ? '\u2022' : passwordField.getEchoChar();
        passwordField.setEchoChar(defaultEcho);

        JButton btnEye = new JButton("Lihat");
        btnEye.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEye.setFocusPainted(false);
        btnEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEye.setBackground(new Color(226, 232, 240));
        btnEye.setForeground(NAVY);
        btnEye.setPreferredSize(new Dimension(82, 30));
        btnEye.setToolTipText("Tampilkan atau sembunyikan kata sandi");

        btnEye.addActionListener(e -> {
            if (passwordField.getEchoChar() == 0) {
                passwordField.setEchoChar(defaultEcho);
                btnEye.setText("Lihat");
            } else {
                passwordField.setEchoChar((char) 0);
                btnEye.setText("Tutup");
            }
        });

        JPanel panel = new JPanel(new BorderLayout(4, 0));
        panel.setOpaque(false);
        panel.add(passwordField, BorderLayout.CENTER);
        panel.add(btnEye, BorderLayout.EAST);
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(NAVY_DARK);
        table.setIntercellSpacing(new Dimension(8, 4));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA);
                    c.setForeground(TEXT_DARK);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return c;
            }
        });
    }

    public static JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JPanel createKpiCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_SOFT, 1),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)
                )
        ));
        JLabel lblT = new JLabel(title);
        lblT.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblT.setForeground(TEXT_MUTED);
        JLabel lblV = new JLabel(value);
        lblV.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblV.setForeground(accent);
        card.add(lblT, BorderLayout.NORTH);
        card.add(lblV, BorderLayout.CENTER);
        return card;
    }
}

package com.fariqorganizer.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Kelas utilitas koneksi basis data MySQL yang membaca konfigurasi dari berkas db.properties.
 */
public class KoneksiDB {

    private static final String CONFIG_FILE = "db.properties";
    private static Properties props;

    private static Properties loadProperties() throws IOException {
        if (props == null) {
            props = new Properties();
            try (InputStream in = new FileInputStream(CONFIG_FILE)) {
                props.load(in);
            } catch (IOException ex) {
                // Fallback: baca dari classpath jika tidak ditemukan di direktori kerja
                try (InputStream cp = KoneksiDB.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                    if (cp == null) {
                        throw new IOException("Berkas konfigurasi " + CONFIG_FILE + " tidak ditemukan.", ex);
                    }
                    props.load(cp);
                }
            }
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Properties p = loadProperties();
            String host = p.getProperty("db.host", "localhost");
            String port = p.getProperty("db.port", "3306");
            String name = p.getProperty("db.name", "db_fariq_organizer");
            String user = p.getProperty("db.user", "root");
            String pass = p.getProperty("db.password", "");

            String url = "jdbc:mysql://" + host + ":" + port + "/" + name
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
            return DriverManager.getConnection(url, user, pass);
        } catch (IOException ex) {
            throw new SQLException("Gagal membaca berkas konfigurasi basis data: " + ex.getMessage(), ex);
        }
    }
}

package com.fariqorganizer.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitas hashing dan verifikasi kata sandi menggunakan algoritma BCrypt.
 */
public class PasswordUtil {

    private static final int WORKLOAD = 10;

    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORKLOAD));
    }

    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || !hashedPassword.startsWith("$2")) {
            return false;
        }
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}

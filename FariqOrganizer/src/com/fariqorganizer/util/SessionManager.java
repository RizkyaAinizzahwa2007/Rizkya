package com.fariqorganizer.util;

import com.fariqorganizer.model.Pengguna;

/**
 * Menyimpan sesi pengguna yang sedang aktif pada aplikasi.
 */
public class SessionManager {

    private static Pengguna currentUser;

    public static void setCurrentUser(Pengguna user) {
        currentUser = user;
    }

    public static Pengguna getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}

package com.fariqorganizer.model;

public class Pengguna {
    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String peran;
    private boolean statusAktif;

    public Pengguna() {}

    public Pengguna(int idPengguna, String username, String passwordHash, String namaLengkap, String peran, boolean statusAktif) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.peran = peran;
        this.statusAktif = statusAktif;
    }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }

    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }

    @Override
    public String toString() {
        return namaLengkap + " (" + peran + ")";
    }
}

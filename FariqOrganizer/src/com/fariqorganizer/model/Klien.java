package com.fariqorganizer.model;

public class Klien {
    private int idKlien;
    private String namaKlien;
    private String instansi;
    private String noTelepon;
    private String email;
    private String alamat;

    public Klien() {}

    public Klien(int idKlien, String namaKlien, String instansi, String noTelepon, String email, String alamat) {
        this.idKlien = idKlien;
        this.namaKlien = namaKlien;
        this.instansi = instansi;
        this.noTelepon = noTelepon;
        this.email = email;
        this.alamat = alamat;
    }

    public int getIdKlien() { return idKlien; }
    public void setIdKlien(int idKlien) { this.idKlien = idKlien; }

    public String getNamaKlien() { return namaKlien; }
    public void setNamaKlien(String namaKlien) { this.namaKlien = namaKlien; }

    public String getInstansi() { return instansi; }
    public void setInstansi(String instansi) { this.instansi = instansi; }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    @Override
    public String toString() {
        return namaKlien + (instansi != null && !instansi.isEmpty() ? " - " + instansi : "");
    }
}

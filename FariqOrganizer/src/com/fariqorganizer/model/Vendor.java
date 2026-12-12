package com.fariqorganizer.model;

public class Vendor {
    private int idVendor;
    private String namaVendor;
    private String kategori;
    private String kontak;
    private String alamat;
    private boolean statusAktif;

    public Vendor() {}

    public Vendor(int idVendor, String namaVendor, String kategori, String kontak, String alamat, boolean statusAktif) {
        this.idVendor = idVendor;
        this.namaVendor = namaVendor;
        this.kategori = kategori;
        this.kontak = kontak;
        this.alamat = alamat;
        this.statusAktif = statusAktif;
    }

    public int getIdVendor() { return idVendor; }
    public void setIdVendor(int idVendor) { this.idVendor = idVendor; }

    public String getNamaVendor() { return namaVendor; }
    public void setNamaVendor(String namaVendor) { this.namaVendor = namaVendor; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getKontak() { return kontak; }
    public void setKontak(String kontak) { this.kontak = kontak; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }

    @Override
    public String toString() {
        return namaVendor + " (" + kategori + ")";
    }
}

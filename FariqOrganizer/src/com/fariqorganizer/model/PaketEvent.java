package com.fariqorganizer.model;

import java.math.BigDecimal;

public class PaketEvent {
    private int idPaket;
    private String namaPaket;
    private String deskripsi;
    private BigDecimal hargaDasar;

    public PaketEvent() {}

    public PaketEvent(int idPaket, String namaPaket, String deskripsi, BigDecimal hargaDasar) {
        this.idPaket = idPaket;
        this.namaPaket = namaPaket;
        this.deskripsi = deskripsi;
        this.hargaDasar = hargaDasar;
    }

    public int getIdPaket() { return idPaket; }
    public void setIdPaket(int idPaket) { this.idPaket = idPaket; }

    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public BigDecimal getHargaDasar() { return hargaDasar; }
    public void setHargaDasar(BigDecimal hargaDasar) { this.hargaDasar = hargaDasar; }

    @Override
    public String toString() {
        return namaPaket;
    }
}

package com.fariqorganizer.model;

import java.math.BigDecimal;
import java.sql.Date;

public class ProjectEvent {
    private int idProject;
    private String kodeProject;
    private String namaEvent;
    private int idKlien;
    private String namaKlien;
    private int idPaket;
    private String namaPaket;
    private Date tanggalEvent;
    private String lokasiEvent;
    private BigDecimal anggaranDisepakati;
    private BigDecimal totalAnggaran;
    private String statusProject;
    private int persentaseProgres;
    private int idPengguna;

    public ProjectEvent() {
        this.anggaranDisepakati = BigDecimal.ZERO;
        this.totalAnggaran = BigDecimal.ZERO;
    }

    public int getIdProject() { return idProject; }
    public void setIdProject(int idProject) { this.idProject = idProject; }

    public String getKodeProject() { return kodeProject; }
    public void setKodeProject(String kodeProject) { this.kodeProject = kodeProject; }

    public String getNamaEvent() { return namaEvent; }
    public void setNamaEvent(String namaEvent) { this.namaEvent = namaEvent; }

    public int getIdKlien() { return idKlien; }
    public void setIdKlien(int idKlien) { this.idKlien = idKlien; }

    public String getNamaKlien() { return namaKlien; }
    public void setNamaKlien(String namaKlien) { this.namaKlien = namaKlien; }

    public int getIdPaket() { return idPaket; }
    public void setIdPaket(int idPaket) { this.idPaket = idPaket; }

    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }

    public Date getTanggalEvent() { return tanggalEvent; }
    public void setTanggalEvent(Date tanggalEvent) { this.tanggalEvent = tanggalEvent; }

    public String getLokasiEvent() { return lokasiEvent; }
    public void setLokasiEvent(String lokasiEvent) { this.lokasiEvent = lokasiEvent; }

    public BigDecimal getAnggaranDisepakati() { return anggaranDisepakati; }
    public void setAnggaranDisepakati(BigDecimal anggaranDisepakati) { this.anggaranDisepakati = anggaranDisepakati; }

    public BigDecimal getTotalAnggaran() { return totalAnggaran; }
    public void setTotalAnggaran(BigDecimal totalAnggaran) { this.totalAnggaran = totalAnggaran; }

    public String getStatusProject() { return statusProject; }
    public void setStatusProject(String statusProject) { this.statusProject = statusProject; }

    public int getPersentaseProgres() { return persentaseProgres; }
    public void setPersentaseProgres(int persentaseProgres) { this.persentaseProgres = persentaseProgres; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }

    @Override
    public String toString() {
        return kodeProject + " - " + namaEvent;
    }
}

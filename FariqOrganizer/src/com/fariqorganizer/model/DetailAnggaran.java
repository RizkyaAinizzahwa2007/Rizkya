package com.fariqorganizer.model;

import java.math.BigDecimal;

public class DetailAnggaran {
    private int idDetail;
    private int idProject;
    private Integer idVendor;
    private String namaVendor;
    private String namaItem;
    private int jumlah;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;
    private String statusItem;
    private Integer nilaiVendor;
    private String catatanEvaluasi;

    public DetailAnggaran() {
        this.hargaSatuan = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
        this.statusItem = "Belum Dipesan";
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }

    public int getIdProject() { return idProject; }
    public void setIdProject(int idProject) { this.idProject = idProject; }

    public Integer getIdVendor() { return idVendor; }
    public void setIdVendor(Integer idVendor) { this.idVendor = idVendor; }

    public String getNamaVendor() { return namaVendor; }
    public void setNamaVendor(String namaVendor) { this.namaVendor = namaVendor; }

    public String getNamaItem() { return namaItem; }
    public void setNamaItem(String namaItem) { this.namaItem = namaItem; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public void setHargaSatuan(BigDecimal hargaSatuan) { this.hargaSatuan = hargaSatuan; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public String getStatusItem() { return statusItem; }
    public void setStatusItem(String statusItem) { this.statusItem = statusItem; }

    public Integer getNilaiVendor() { return nilaiVendor; }
    public void setNilaiVendor(Integer nilaiVendor) { this.nilaiVendor = nilaiVendor; }

    public String getCatatanEvaluasi() { return catatanEvaluasi; }
    public void setCatatanEvaluasi(String catatanEvaluasi) { this.catatanEvaluasi = catatanEvaluasi; }
}

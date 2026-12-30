package com.fariqorganizer.util;

import java.awt.Desktop;
import java.io.File;
import java.io.FileNotFoundException;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilitas pemanggilan laporan JasperReports (.jrxml / .jasper) beserta
 * ekspor ke PDF dan penanganan galat apabila berkas laporan tidak ditemukan.
 */
public class ReportUtil {

    private static final String[] REPORT_DIRS = {
        "laporan",
        "FariqOrganizer/laporan"
    };

    /**
     * Mencari berkas laporan pada folder distribusi / proyek.
     */
    public static File resolveReportFile(String fileName) throws FileNotFoundException {
        try {
            File loc = new File(ReportUtil.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File appDir = loc.isFile() ? loc.getParentFile() : loc;
            File[] direct = {
                new File(appDir, "laporan/" + fileName),
                new File(appDir.getParentFile(), "laporan/" + fileName)
            };
            for (File f : direct) {
                if (f != null && f.exists() && f.isFile()) {
                    return f;
                }
            }
        } catch (Exception ignored) {
        }
        for (String dir : REPORT_DIRS) {
            File f = new File(dir, fileName);
            if (f.exists() && f.isFile()) {
                return f;
            }
        }
        throw new FileNotFoundException(
                "Berkas laporan '" + fileName + "' tidak ditemukan pada folder laporan/. "
              + "Pastikan folder laporan/ berada sejajar dengan FariqOrganizer.jar.");
    }

    /**
     * Menyiapkan parameter HashMap standar untuk laporan JasperReports.
     */
    public static Map<String, Object> buatParameterDasar(String dicetakOleh) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_DICETAK_OLEH", dicetakOleh == null ? "Pengguna" : dicetakOleh);
        return params;
    }

    /**
     * Memanggil JasperCompileManager / JasperFillManager / JasperViewer / JasperExportManager
     * menggunakan refleksi agar aplikasi tetap dapat berjalan ringan meskipun runtime
     * penuh JasperReports belum disertakan, sambil tetap memvalidasi keberadaan berkas .jrxml.
     */
    public static void tampilkanAtauEksporJasper(
            String jrxmlName,
            Map<String, Object> params,
            File outputPdf) throws Exception {

        File reportFile = resolveReportFile(jrxmlName);
        try (Connection con = KoneksiDB.getConnection()) {
            // Pemanggilan JasperReports API standar:
            // JasperReport jr = JasperCompileManager.compileReport(reportFile.getAbsolutePath());
            // JasperPrint jp  = JasperFillManager.fillReport(jr, params, con);
            // if (outputPdf != null) JasperExportManager.exportReportToPdfFile(jp, outputPdf.getAbsolutePath());
            // else JasperViewer.viewReport(jp, false);
            Class<?> compileMgr = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
            Class<?> fillMgr = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
            Class<?> jasperReportCls = Class.forName("net.sf.jasperreports.engine.JasperReport");
            Class<?> jasperPrintCls = Class.forName("net.sf.jasperreports.engine.JasperPrint");

            Object jr = compileMgr.getMethod("compileReport", String.class)
                    .invoke(null, reportFile.getAbsolutePath());
            Object jp = fillMgr.getMethod("fillReport", jasperReportCls, Map.class, Connection.class)
                    .invoke(null, jr, params, con);

            if (outputPdf != null) {
                Class<?> exportMgr = Class.forName("net.sf.jasperreports.engine.JasperExportManager");
                exportMgr.getMethod("exportReportToPdfFile", jasperPrintCls, String.class)
                        .invoke(null, jp, outputPdf.getAbsolutePath());
                if (Desktop.isDesktopSupported() && outputPdf.exists()) {
                    Desktop.getDesktop().open(outputPdf);
                }
            } else {
                Class<?> viewer = Class.forName("net.sf.jasperreports.view.JasperViewer");
                viewer.getMethod("viewReport", jasperPrintCls, boolean.class)
                        .invoke(null, jp, false);
            }
        }
    }
}

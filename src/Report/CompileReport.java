/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Report;

import net.sf.jasperreports.engine.JasperCompileManager;

/**
 *
 * @author ASUS
 */
public class CompileReport {
    public static void main(String[] args) {
        try {
            String jrxmlPath = "src/Report/reportKaryawan.jrxml";
            String jasperPath = "src/Report/reportKaryawan.jasper";
            String jrxmlPekerjaan = "src/Report/reportPekerjaan.jrxml";
            String jasperPekerjaan = "src/Report/reportPekerjaan.jasper";
            
            JasperCompileManager.compileReportToFile(jrxmlPath, jasperPath);
            System.out.println("✅ Berhasil compile: " + jasperPath);
            
            JasperCompileManager.compileReportToFile(jrxmlPekerjaan, jasperPekerjaan);
            System.out.println("✅ Berhasil compile: " + jasperPekerjaan);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.sql.Connection;
import javax.swing.JOptionPane;
import model.Pekerjaan;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import view.FormLihatPekerjaan;
import view.FormUtama;

/**
 *
 * @author ASUS
 */
public class PekerjaanController {

    private final Pekerjaan pekerjaan = new Pekerjaan();
    private FormLihatPekerjaan formLihatPekerjaan;

    public void simpan(javax.swing.JTextField kodePekerjaanTextField,
            javax.swing.JTextField namaPekerjaanTextField,
            javax.swing.JComboBox jumlahTugasComboBox) {

        if (!kodePekerjaanTextField.getText().equals("")) {
            pekerjaan.setKodePekerjaan(kodePekerjaanTextField.getText());
            pekerjaan.setNamaPekerjaan(namaPekerjaanTextField.getText());
            pekerjaan.setJumlahTugas(Integer.parseInt(
                    jumlahTugasComboBox.getSelectedItem().toString()
            ));

            if (pekerjaan.simpan()) {
                FormUtama.formPekerjaan.setKodePekerjaan("");
                FormUtama.formPekerjaan.setNamaPekerjaan("");
                FormUtama.formPekerjaan.setJumlahTugas(1);
                
                JOptionPane.showMessageDialog(
                null,
                "Data pekerjaan berhasil disimpan!",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
            } else {
                if (pekerjaan.getPesan().length() > 0) {
                    JOptionPane.showMessageDialog(null,
                            pekerjaan.getPesan(),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    "Kode pekerjaan tidak boleh kosong",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void hapus(javax.swing.JTextField kodePekerjaanTextField) {
        if (!kodePekerjaanTextField.getText().equals("")) {
            if (pekerjaan.hapus(kodePekerjaanTextField.getText())) {
                FormUtama.formPekerjaan.setKodePekerjaan("");
                FormUtama.formPekerjaan.setNamaPekerjaan("");
                FormUtama.formPekerjaan.setJumlahTugas(1);
            } else {
                JOptionPane.showMessageDialog(null,
                        pekerjaan.getPesan(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    "Kode pekerjaan tidak boleh kosong",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cari(javax.swing.JTextField kodePekerjaanTextField) {
        if (!kodePekerjaanTextField.getText().equals("")) {
            if (pekerjaan.baca(kodePekerjaanTextField.getText())) {
                FormUtama.formPekerjaan.setNamaPekerjaan(
                        pekerjaan.getNamaPekerjaan()
                );
                FormUtama.formPekerjaan.setJumlahTugas(
                        pekerjaan.getJumlahTugas()
                );
            } else {
                FormUtama.formPekerjaan.setNamaPekerjaan("");
                FormUtama.formPekerjaan.setJumlahTugas(1);
                JOptionPane.showMessageDialog(null,
                        pekerjaan.getPesan(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    "Kode pekerjaan tidak boleh kosong",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void tampilkanDaftar() {
        formLihatPekerjaan = new FormLihatPekerjaan(null, true);

        if (pekerjaan.bacaData()) {
            formLihatPekerjaan.tampilkanData(pekerjaan.getList());
            formLihatPekerjaan.setVisible(true);

            if (!formLihatPekerjaan.getkodePekerjaanDipilih().equals("")) {
                FormUtama.formPekerjaan.setKodePekerjaan(
                        formLihatPekerjaan.getkodePekerjaanDipilih()
                );

                if (pekerjaan.baca(
                        formLihatPekerjaan.getkodePekerjaanDipilih())) {
                    FormUtama.formPekerjaan.setNamaPekerjaan(
                            pekerjaan.getNamaPekerjaan()
                    );
                    FormUtama.formPekerjaan.setJumlahTugas(
                            pekerjaan.getJumlahTugas()
                    );
                } else {
                    FormUtama.formPekerjaan.setNamaPekerjaan("");
                    FormUtama.formPekerjaan.setJumlahTugas(1);
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, pekerjaan.getPesan());
        }
    }
    
      public void reportPekerjaan() {
        try {
            model.Koneksi koneksi = new model.Koneksi();
            Connection conn = koneksi.getConnection();
            String path = "src/Report/reportPekerjaan.jasper";
            JasperPrint jp = JasperFillManager.fillReport(path, null, conn);
            JasperViewer.viewReport(jp, false);
            JOptionPane.showConfirmDialog(null, "Laporan Gaji berhasil di tampilkan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal menampilkan laporan gaji : " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

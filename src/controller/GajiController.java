/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import javax.swing.JOptionPane;
import model.Gaji;
import model.Karyawan;
import model.Koneksi;
import model.Pekerjaan;
import view.FormLihatKaryawan;
import view.FormLihatPekerjaan;
import view.FormUtama;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author ASUS
 */
public class GajiController {

    private final Gaji gaji = new Gaji();
    private final Karyawan karyawan = new Karyawan();
    private final Pekerjaan pekerjaan = new Pekerjaan();
    private FormLihatKaryawan formLihatKaryawan;
    private FormLihatPekerjaan formLihatPekerjaan;

    public void cari(javax.swing.JTextField ktpTextField) {
        if (!ktpTextField.getText().equals("")) {
            if (karyawan.baca(ktpTextField.getText())) {
                FormUtama.formGaji.setKtp(karyawan.getKtp());
                FormUtama.formGaji.setNama(karyawan.getNama());
                FormUtama.formGaji.setRuang(
                        Integer.toString(karyawan.getRuang())
                );
                FormUtama.formGaji.clearGajiTable();

                if (gaji.baca(ktpTextField.getText())) {
                    Object[][] listGaji = gaji.getListGaji();
                    FormUtama.formGaji.clearGajiTable();

                    if (listGaji.length > 0) {
                        for (int i = 0; i < listGaji.length; i++) {
                            if (!((String) listGaji[i][0]).equals("")) {
                                String namaPekerjaan = "";
                                if (pekerjaan.baca((String) listGaji[i][0])) {
                                    namaPekerjaan = pekerjaan.getNamaPekerjaan();
                                }
                                FormUtama.formGaji.setTambahGaji(new Object[]{
                                    listGaji[i][0],
                                    namaPekerjaan,
                                    listGaji[i][1],
                                    listGaji[i][2],
                                    listGaji[i][3]
                                });
                            }
                        }
                    }
                } else {
                    FormUtama.formGaji.setTambahGaji(new Object[]{});
                }
            } else {
                FormUtama.formGaji.setKtp("");
                FormUtama.formGaji.setNama("");
                FormUtama.formGaji.setRuang("");
                FormUtama.formGaji.clearGajiTable();
                FormUtama.formGaji.setTambahGaji(new Object[]{});
                JOptionPane.showMessageDialog(null,
                        karyawan.getPesan(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    "KTP tidak boleh kosong\n",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void tampilkanFormLihatKaryawan() {
        formLihatKaryawan = new FormLihatKaryawan(null, true);

        if (karyawan.bacaData()) {
            formLihatKaryawan.tampilkanData(karyawan.getList());
            formLihatKaryawan.setVisible(true);

            if (!formLihatKaryawan.getKtpDipilih().equals("")) {
                if (karyawan.baca(formLihatKaryawan.getKtpDipilih())) {
                    FormUtama.formGaji.setKtp(karyawan.getKtp());
                    FormUtama.formGaji.setNama(karyawan.getNama());
                    FormUtama.formGaji.setRuang(
                            Integer.toString(karyawan.getRuang())
                    );
                    FormUtama.formGaji.clearGajiTable();

                    int jumlahGaji = 0;
                    if (gaji.baca(formLihatKaryawan.getKtpDipilih())) {
                        Object[][] listGaji = gaji.getListGaji();
                        FormUtama.formGaji.clearGajiTable();

                        if (listGaji.length > 0) {
                            for (int i = 0; i < listGaji.length; i++) {
                                if (!((String) listGaji[i][0]).equals("")) {
                                    String namaPekerjaan = "";
                                    if (pekerjaan.baca((String) listGaji[i][0])) {
                                        namaPekerjaan = pekerjaan.getNamaPekerjaan();
                                    }
                                    FormUtama.formGaji.setTambahGaji(new Object[]{
                                        listGaji[i][0],
                                        namaPekerjaan,
                                        listGaji[i][1],
                                        listGaji[i][2],
                                        listGaji[i][3]
                                    });
                                    jumlahGaji++;
                                }
                            }
                        }
                    }

                    if (jumlahGaji == 0) {
                        FormUtama.formGaji.setTambahGaji(new Object[]{});
                    }
                } else {
                    JOptionPane.showMessageDialog(null, karyawan.getPesan());
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, karyawan.getPesan());
        }
    }

    public void tampilkanFormLihatPekerjaan() {
        formLihatPekerjaan = new FormLihatPekerjaan(null, true);

        if (pekerjaan.bacaData()) {
            formLihatPekerjaan.tampilkanData(pekerjaan.getList());
            formLihatPekerjaan.setVisible(true);

            if (!formLihatPekerjaan.getkodePekerjaanDipilih().equals("")) {
                // Proses data pekerjaan yang dipilih
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    pekerjaan.getPesan(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void simpan(javax.swing.JTextField ktp,
            javax.swing.JTable gajiTable) {
        if (!ktp.getText().equals("")) {
            gaji.setKtp(ktp.getText());
            Object[][] listGaji = new Object[gajiTable.getRowCount()][4];

            for (int i = 0; i < gajiTable.getRowCount(); i++) {
                listGaji[i][0] = gajiTable.getValueAt(i, 0);
                listGaji[i][1] = gajiTable.getValueAt(i, 2);
                listGaji[i][2] = gajiTable.getValueAt(i, 3);
                listGaji[i][3] = gajiTable.getValueAt(i, 4);
            }

            gaji.setListGaji(listGaji);

            if (gaji.simpan()) {
                FormUtama.formGaji.setKtp("");
                FormUtama.formGaji.setNama("");
                FormUtama.formGaji.setRuang("");
                FormUtama.formGaji.clearGajiTable();
                FormUtama.formGaji.setTambahGaji(new Object[]{});
            } else {
                JOptionPane.showMessageDialog(null, gaji.getPesan());
            }
        } else {
            JOptionPane.showMessageDialog(null,
                    "KTP tidak boleh kosong\n",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cetakLaporan(javax.swing.JComboBox ruangComboBox) {
        int ruang = 0;
        if (ruangComboBox.getSelectedIndex() > 0) {
            ruang = Integer.parseInt(
                    ruangComboBox.getSelectedItem().toString()
            );
        }
        gaji.cetakLaporan(ruang);
    }

    public Object[] cariPekerjaan(String kodePekerjaan) {
        Object[] data = null;
        Connection connection;
        Koneksi koneksi = new Koneksi();

        if ((connection = koneksi.getConnection()) != null) {
            try {
                String sql = "SELECT namapekerjaan, jumlahtugas FROM tbpekerjaan WHERE kodepekerjaan=?";
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, kodePekerjaan);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    data = new Object[]{
                        rs.getString("namapekerjaan"),
                        rs.getInt("jumlahtugas")
                    };
                }

                rs.close();
                ps.close();
                connection.close();

            } catch (SQLException ex) {
                System.out.println("Error cariPekerjaan: " + ex.getMessage());
            }
        }

        return data;
    }

    public void reportGaji() {
        try {
            model.Koneksi koneksi = new model.Koneksi();
            Connection conn = koneksi.getConnection();
            String path = "src/Report/reportGaji.jasper";
            JasperPrint jp = JasperFillManager.fillReport(path, null, conn);
            JasperViewer.viewReport(jp, false);
            JOptionPane.showConfirmDialog(null, "Laporan Gaji berhasil di tampilkan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal menampilkan laporan gaji : " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    
    
 

    

}

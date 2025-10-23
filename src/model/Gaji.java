/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import java.util.HashMap;

/**
 *
 * @author ASUS
 */
public class Gaji {

    private String ktp;
    private String pesan;
    private Object[][] listGaji;

    private final Koneksi koneksi = new Koneksi();

    public String getKtp() {
        return ktp;
    }

    public void setKtp(String ktp) {
        this.ktp = ktp;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public Object[][] getListGaji() {
        return listGaji;
    }

    public void setListGaji(Object[][] listGaji) {
        this.listGaji = listGaji;
    }

    //Method simpan
    public boolean simpan() {
        boolean adaKesalahan = true;
        Connection connection;
        int jumlahSimpan = 0;

        if ((connection = koneksi.getConnection()) != null) {
            String SQLStatemen;
            PreparedStatement preparedStatement;

            try {
                // Hapus data lama dengan KTP yang sama
                SQLStatemen = "DELETE FROM tbgaji WHERE ktp=?";
                preparedStatement = connection.prepareStatement(SQLStatemen);
                preparedStatement.setString(1, ktp);
                preparedStatement.executeUpdate();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            for (Object[] recGaji : listGaji) {
                try {
                    // Ambil kode pekerjaan
                    String kodePekerjaan = recGaji[0].toString();

                    // Ambil data dari tbpekerjaan
                    String sqlPekerjaan = "SELECT jumlahtugas FROM tbpekerjaan WHERE kodepekerjaan=?";
                    PreparedStatement ps = connection.prepareStatement(sqlPekerjaan);
                    ps.setString(1, kodePekerjaan);
                    ResultSet rs = ps.executeQuery();

                    double gajiKotor = 0;
                    double tunjangan = 0;
                    double gajiBersih = 0;

                    if (rs.next()) {
                        int jumlahTugas = rs.getInt("jumlahtugas");

                        // 💰 Rumus perhitungan otomatis (bisa kamu ubah sesuai kebutuhan)
                        gajiKotor = jumlahTugas * 500000; // contoh: 500rb per tugas
                        tunjangan = gajiKotor * 0.1;      // 10% tunjangan
                        gajiBersih = (gajiKotor + tunjangan) - (gajiKotor * 0.05); // potongan 5%
                    }

                    rs.close();
                    ps.close();

                    // Simpan hasil hitung ke tabel gaji
                    SQLStatemen = "INSERT INTO tbgaji (ktp, kodepekerjaan, gajibersih, gajikotor, tunjangan) VALUES (?,?,?,?,?)";
                    preparedStatement = connection.prepareStatement(SQLStatemen);
                    preparedStatement.setString(1, ktp);
                    preparedStatement.setString(2, kodePekerjaan);
                    preparedStatement.setDouble(3, gajiBersih);
                    preparedStatement.setDouble(4, gajiKotor);
                    preparedStatement.setDouble(5, tunjangan);

                    jumlahSimpan += preparedStatement.executeUpdate();
                    preparedStatement.close();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            if (jumlahSimpan > 0) {
                adaKesalahan = false;
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n"
                    + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Method baca
    public boolean baca(String ktp) {
        boolean adaKesalahan = false;
        Connection connection;

        this.ktp = ktp;
        listGaji = null;

        if ((connection = koneksi.getConnection()) != null) {
            String SQLStatemen;
            PreparedStatement preparedStatement;
            ResultSet rset;

            try {
                SQLStatemen = "SELECT * FROM tbgaji WHERE ktp=?";
                preparedStatement = connection.prepareStatement(SQLStatemen, ResultSet.TYPE_SCROLL_INSENSITIVE,
                ResultSet.CONCUR_READ_ONLY);
                preparedStatement.setString(1, ktp);
                rset = preparedStatement.executeQuery();
                rset.next();
                rset.last();

                listGaji = new Object[rset.getRow()][4];
                rset.first();
                int i = 0;

                do {
                    if (!rset.getString("kodepekerjaan").equals("")) {
                        listGaji[i] = new Object[]{
                            rset.getString("kodepekerjaan"),
                            rset.getObject("gajibersih"),
                            rset.getObject("gajikotor"),
                            rset.getObject("tunjangan")
                        };
                    }
                    i++;
                } while (rset.next());

                if (listGaji.length > 0) {
                    adaKesalahan = false;
                }

                preparedStatement.close();
                rset.close();
                connection.close();

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membaca data gaji karyawan\n"
                        + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n"
                    + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // Method cetakLaporan
    public boolean cetakLaporan(int ruang) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            String SQLStatement;
            Statement statement;
            ResultSet resultSet = null;

            try {
                SQLStatement
                        = "SELECT "
                        + "tbkaryawan.`ktp` AS tbkaryawan_ktp, "
                        + "tbkaryawan.`nama` AS tbkaryawan_nama, "
                        + "tbkaryawan.`ruang` AS tbkaryawan_ruang, "
                        + "tbpekerjaan.`kodepekerjaan` AS tbpekerjaan_kodepekerjaan, "
                        + "tbpekerjaan.`namapekerjaan` AS tbpekerjaan_namapekerjaan, "
                        + "tbpekerjaan.`jumlahtugas` AS tbpekerjaan_jumlahtugas, "
                        + "tbgaji.`ktp` AS tbgaji_ktp, "
                        + "tbgaji.`kodepekerjaan` AS tbgaji_kodepekerjaan, "
                        + "tbgaji.`gajibersih` AS tbgaji_gajibersih, "
                        + "tbgaji.`gajikotor` AS tbgaji_gajikotor, "
                        + "tbgaji.`tunjangan` AS tbgaji_tunjangan, "
                        + "ROUND((tbgaji.`gajibersih` + tbgaji.`gajikotor` + "
                        + "tbgaji.`tunjangan`) / 3, 2) AS tbgaji_gajipokok, "
                        + "(IF((tbgaji.`gajibersih` + tbgaji.`gajikotor` + "
                        + "tbgaji.`tunjangan`) / 3 >= 5000000, 'A', "
                        + "IF((tbgaji.`gajibersih` + tbgaji.`gajikotor` + "
                        + "tbgaji.`tunjangan`) / 3 >= 4000000, 'B', "
                        + "IF((tbgaji.`gajibersih` + tbgaji.`gajikotor` + "
                        + "tbgaji.`tunjangan`) / 3 >= 3000000, 'C', "
                        + "IF((tbgaji.`gajibersih` + tbgaji.`gajikotor` + "
                        + "tbgaji.`tunjangan`) / 3 >= 2000000, 'D', 'E'))))) "
                        + "AS tbgaji_gajihuruf, "
                        + "(IF((tbgaji.`gajibersih` + tbgaji.`gajikotor` + "
                        + "tbgaji.`tunjangan`) / 3 >= 1000000, 'UMR', 'Tidak UMR')) "
                        + "AS tbgaji_status "
                        + "FROM `tbkaryawan` tbkaryawan "
                        + "INNER JOIN `tbgaji` tbgaji "
                        + "ON tbkaryawan.`ktp` = tbgaji.`ktp` "
                        + "INNER JOIN `tbpekerjaan` tbpekerjaan "
                        + "ON tbgaji.`kodepekerjaan` = tbpekerjaan.`kodepekerjaan` ";

                if (ruang != 0) {
                    SQLStatement += "WHERE tbkaryawan.`ruang` = " + ruang + " ";
                }

                SQLStatement
                        += "ORDER BY "
                        + "tbkaryawan.`ruang` ASC, "
                        + "tbkaryawan.`nama` ASC, "
                        + "tbkaryawan.`ktp` ASC";

                statement = connection.createStatement();
                resultSet = statement.executeQuery(SQLStatement);

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Tidak dapat membaca data\n" + ex;
            }

            if (resultSet != null) {
                try {
                    JasperDesign disain = JRXmlLoader.load(
                            "src/reports/GajiReport.jrxml"
                    );
                    JasperReport gajiLaporan
                            = JasperCompileManager.compileReport(disain);
                    JRResultSetDataSource resultSetDataSource
                            = new JRResultSetDataSource(resultSet);

                    JasperPrint cetak = JasperFillManager.fillReport(
                            gajiLaporan,
                            new HashMap<>(),
                            resultSetDataSource
                    );
                    JasperViewer.viewReport(cetak, false);

                } catch (JRException ex) {
                    adaKesalahan = true;
                    pesan = "Tidak dapat mencetak laporan\n" + ex;
                }
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server\n"
                    + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }
}

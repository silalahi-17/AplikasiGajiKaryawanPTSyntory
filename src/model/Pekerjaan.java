/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import view.PesanDialog;

/**
 *
 * @author ASUS
 */
public class Pekerjaan {

    private String kodePekerjaan;
    private String namaPekerjaan;
    private int jumlahTugas;
    private String pesan;
    private Object[][] list;

    private final Koneksi koneksi = new Koneksi();
    private final PesanDialog pesanDialog = new PesanDialog();

    // Getter & Setter
    public String getKodePekerjaan() {
        return kodePekerjaan;
    }

    public void setKodePekerjaan(String kodePekerjaan) {
        this.kodePekerjaan = kodePekerjaan;
    }

    public String getNamaPekerjaan() {
        return namaPekerjaan;
    }

    public void setNamaPekerjaan(String namaPekerjaan) {
        this.namaPekerjaan = namaPekerjaan;
    }

    public int getJumlahTugas() {
        return jumlahTugas;
    }

    public void setJumlahTugas(int jumlahTugas) {
        this.jumlahTugas = jumlahTugas;
    }

    public String getPesan() {
        return pesan;
    }

    public void setPesan(String pesan) {
        this.pesan = pesan;
    }

    public Object[][] getList() {
        return list;
    }

    public void setList(Object[][] list) {
        this.list = list;
    }

    // ==========================
    // === METHOD SIMPAN ========
    // ==========================
    public boolean simpan() {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            try {
                // Cek apakah data sudah ada
                String sqlCek = "SELECT kodepekerjaan FROM tbpekerjaan WHERE kodepekerjaan = ?";
                PreparedStatement psCek = connection.prepareStatement(sqlCek);
                psCek.setString(1, kodePekerjaan);
                ResultSet rs = psCek.executeQuery();

                if (rs.next()) {
                    // Data sudah ada → konfirmasi update
                    int pilihan = pesanDialog.tampilkanPilihan(
                            "Kode pekerjaan sudah ada.\nApakah data ingin diperbarui?",
                            "Konfirmasi",
                            new Object[]{"Ya", "Tidak"});

                    if (pilihan == 0) { // jika user pilih Ya
                        String sqlUpdate = "UPDATE tbpekerjaan SET namapekerjaan = ?, jumlahtugas = ? "
                                + "WHERE kodepekerjaan = ?";
                        PreparedStatement psUpdate = connection.prepareStatement(sqlUpdate);
                        psUpdate.setString(1, namaPekerjaan);
                        psUpdate.setInt(2, jumlahTugas);
                        psUpdate.setString(3, kodePekerjaan);

                        int hasil = psUpdate.executeUpdate();
                        if (hasil < 1) {
                            adaKesalahan = true;
                            pesan = "Gagal memperbarui data pekerjaan.";
                        }
                        psUpdate.close();
                    }
                } else {
                    // Data baru → simpan
                    String sqlInsert = "INSERT INTO tbpekerjaan (kodepekerjaan, namapekerjaan, jumlahtugas) "
                            + "VALUES (?, ?, ?)";
                    PreparedStatement psInsert = connection.prepareStatement(sqlInsert);
                    psInsert.setString(1, kodePekerjaan);
                    psInsert.setString(2, namaPekerjaan);
                    psInsert.setInt(3, jumlahTugas);

                    int hasil = psInsert.executeUpdate();
                    if (hasil < 1) {
                        adaKesalahan = true;
                        pesan = "Gagal menyimpan data pekerjaan.";
                    }
                    psInsert.close();
                }

                rs.close();
                psCek.close();
                connection.close();

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Terjadi kesalahan saat menyimpan ke tabel tbpekerjaan:\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server:\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // ==========================
    // === METHOD BACA ==========
    // ==========================
    public boolean baca(String kodePekerjaan) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            try {
                String sql = "SELECT * FROM tbpekerjaan WHERE kodepekerjaan = ?";
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, kodePekerjaan);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    this.kodePekerjaan = rs.getString("kodepekerjaan");
                    this.namaPekerjaan = rs.getString("namapekerjaan");
                    this.jumlahTugas = rs.getInt("jumlahtugas");
                } else {
                    adaKesalahan = true;
                    pesan = "Kode pekerjaan \"" + kodePekerjaan + "\" tidak ditemukan.";
                }

                rs.close();
                ps.close();
                connection.close();

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Gagal membaca data pekerjaan:\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server:\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // ==========================
    // === METHOD BACA DATA ====
    // ==========================
    public boolean bacaData() {
        boolean adaKesalahan = false;
        Connection connection;

        list = new Object[0][0];

        if ((connection = koneksi.getConnection()) != null) {
            try {
                String sql = "SELECT kodepekerjaan, namapekerjaan FROM tbpekerjaan";
                Statement sta = connection.createStatement(
                        ResultSet.TYPE_SCROLL_INSENSITIVE,
                        ResultSet.CONCUR_READ_ONLY
                );
                ResultSet rs = sta.executeQuery(sql);

                rs.last();
                int jumlahBaris = rs.getRow();
                list = new Object[jumlahBaris][2];

                if (jumlahBaris > 0) {
                    rs.beforeFirst();
                    int i = 0;
                    while (rs.next()) {
                        list[i][0] = rs.getString("kodepekerjaan");
                        list[i][1] = rs.getString("namapekerjaan");
                        i++;
                    }
                }

                rs.close();
                sta.close();
                connection.close();

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Gagal membaca tabel tbpekerjaan:\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server:\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }

    // ==========================
    // === METHOD HAPUS =========
    // ==========================
    public boolean hapus(String kodePekerjaan) {
        boolean adaKesalahan = false;
        Connection connection;

        if ((connection = koneksi.getConnection()) != null) {
            try {
                String sql = "DELETE FROM tbpekerjaan WHERE kodepekerjaan = ?";
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, kodePekerjaan);

                int hasil = ps.executeUpdate();
                if (hasil < 1) {
                    adaKesalahan = true;
                    pesan = "Data pekerjaan dengan kode \"" + kodePekerjaan + "\" tidak ditemukan.";
                }

                ps.close();
                connection.close();

            } catch (SQLException ex) {
                adaKesalahan = true;
                pesan = "Gagal menghapus data pekerjaan:\n" + ex.getMessage();
            }
        } else {
            adaKesalahan = true;
            pesan = "Tidak dapat melakukan koneksi ke server:\n" + koneksi.getPesanKesalahan();
        }

        return !adaKesalahan;
    }
}
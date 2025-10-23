/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import model.Enkripsi;
import model.Karyawan;
import view.FormLogin;

/**
 *
 * @author ASUS
 */
public class LoginController {

    public static boolean validasi(JTextField userIdTextField, JPasswordField passwordField) {
        Karyawan karyawan = new Karyawan();
        Enkripsi enkripsi = new Enkripsi();
        boolean valid = false;
        boolean userIdSalah = false;

        // Pastikan user ID tidak kosong
        if (userIdTextField.getText().isEmpty() || passwordField.getPassword().length == 0) {
            JOptionPane.showMessageDialog(null, 
                "User ID dan Password tidak boleh kosong", 
                "Kesalahan", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Cek apakah user ditemukan
        if (karyawan.baca(userIdTextField.getText())) {
            try {
                String hashedInputPassword = enkripsi.hashMD5(
                        new String(passwordField.getPassword())
                );

                if (karyawan.getPassword().equalsIgnoreCase(hashedInputPassword)) {
                    valid = true;
                    FormLogin.tipe = "Karyawan";
                } else {
                    userIdSalah = true;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            if (karyawan.getPesan() != null && 
                karyawan.getPesan().length() >= 3 && 
                karyawan.getPesan().substring(0, 3).equalsIgnoreCase("KTP")) {
                userIdSalah = true;
            }
        }

        // Jika login gagal
        if (!valid) {
            if (userIdSalah) {
                JOptionPane.showMessageDialog(null,
                        "User ID atau Password salah",
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                        karyawan.getPesan(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        return valid;
    }
}

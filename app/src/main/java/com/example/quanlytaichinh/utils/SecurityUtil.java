package com.example.quanlytaichinh.utils;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;

// Mã hóa mật khẩu bằng SHA-256 + mã muối (ứng với 2 cột mat_khau_ma_hoa và ma_muoi)
public class SecurityUtil {

    // Tạo mã muối ngẫu nhiên
    public static String taoMaMuoi() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    // Băm mật khẩu: SHA-256(maMuoi + matKhau)
    public static String maHoaMatKhau(String matKhau, String maMuoi) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((maMuoi + matKhau).getBytes("UTF-8"));
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}

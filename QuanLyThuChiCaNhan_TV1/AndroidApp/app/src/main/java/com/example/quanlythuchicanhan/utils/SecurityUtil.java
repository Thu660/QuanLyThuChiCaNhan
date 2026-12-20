package com.example.quanlythuchicanhan.utils;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Mã hóa mật khẩu bằng SHA-256 kèm mã muối (salt).
 * Tương ứng 2 cột passwordHash và salt trong bảng users.
 */
public class SecurityUtil {

    // Tạo mã muối ngẫu nhiên
    public static String taoMaMuoi() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    // Băm mật khẩu: SHA-256(salt + matKhau)
    public static String maHoaMatKhau(String matKhau, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((salt + matKhau).getBytes("UTF-8"));
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new RuntimeException("Không thể mã hóa mật khẩu", e);
        }
    }
}

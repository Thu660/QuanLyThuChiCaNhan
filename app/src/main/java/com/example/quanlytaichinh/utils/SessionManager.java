package com.example.quanlytaichinh.utils;

import android.content.Context;
import android.content.SharedPreferences;

// Lưu trạng thái đăng nhập bằng SharedPreferences
public class SessionManager {
    private static final String TEN_FILE = "phien_dang_nhap";
    private static final String KEY_DA_DANG_NHAP = "da_dang_nhap";
    private static final String KEY_MA_NGUOI_DUNG = "ma_nguoi_dung";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void luuDangNhap(int maNguoiDung) {
        editor.putBoolean(KEY_DA_DANG_NHAP, true);
        editor.putInt(KEY_MA_NGUOI_DUNG, maNguoiDung);
        editor.apply();
    }

    public boolean daDangNhap() {
        return pref.getBoolean(KEY_DA_DANG_NHAP, false);
    }

    // Các thành viên khác (TV2, TV3) dùng hàm này để biết người dùng hiện tại
    public int getMaNguoiDung() {
        return pref.getInt(KEY_MA_NGUOI_DUNG, -1);
    }

    public void dangXuat() {
        editor.clear();
        editor.apply();
    }
}

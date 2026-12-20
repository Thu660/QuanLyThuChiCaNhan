package com.example.quanlythuchicanhan.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lưu trạng thái đăng nhập bằng SharedPreferences.
 * TV2, TV3 có thể lấy người dùng hiện tại bằng:
 *     new SessionManager(context).getUserId()
 */
public class SessionManager {

    private static final String TEN_FILE = "phien_dang_nhap";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences pref;

    public SessionManager(Context context) {
        pref = context.getApplicationContext()
                .getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE);
    }

    // Lưu người dùng vừa đăng nhập
    public void luuDangNhap(int userId) {
        pref.edit().putInt(KEY_USER_ID, userId).apply();
    }

    // Lấy mã người dùng đang đăng nhập (-1 nếu chưa đăng nhập)
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public boolean daDangNhap() {
        return getUserId() > 0;
    }

    // Đăng xuất: xóa phiên đăng nhập
    public void dangXuat() {
        pref.edit().clear().apply();
    }
}

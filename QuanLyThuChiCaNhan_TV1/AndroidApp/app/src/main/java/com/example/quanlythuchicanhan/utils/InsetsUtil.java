package com.example.quanlythuchicanhan.utils;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Từ Android 15 (targetSdk 35 trở lên) ứng dụng tràn viền,
 * nội dung có thể bị che bởi thanh trạng thái / bàn phím.
 * Hàm này thêm khoảng đệm cho view gốc để tránh bị che.
 */
public class InsetsUtil {

    public static void apDungKhoangDem(View root) {
        final int trai = root.getPaddingLeft();
        final int tren = root.getPaddingTop();
        final int phai = root.getPaddingRight();
        final int duoi = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(trai + bars.left, tren + bars.top,
                    phai + bars.right, duoi + bars.bottom);
            return insets;
        });
    }
}

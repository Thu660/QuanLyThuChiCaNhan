package com.example.quanlythuchicanhan.utils;

import java.text.NumberFormat;
import java.util.Locale;

public class MoneyUtil {

    // Định dạng số tiền: 12500000 -> "12.500.000 đ"
    public static String dinhDang(long soTien) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        return nf.format(soTien) + " đ";
    }
}

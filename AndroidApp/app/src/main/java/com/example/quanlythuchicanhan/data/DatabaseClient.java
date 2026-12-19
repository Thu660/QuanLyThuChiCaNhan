
package com.example.quanlythuchicanhan.data;

import android.content.Context;

import androidx.room.Room;

public class DatabaseClient {

    // Biến lưu đối tượng cơ sở dữ liệu dùng chung
    private static AppDatabase instance;

    // Lấy cơ sở dữ liệu dùng chung trong toàn ứng dụng
    public static synchronized AppDatabase getInstance(Context context) {

        // Nếu cơ sở dữ liệu chưa được khởi tạo
        if (instance == null) {

            // Tạo cơ sở dữ liệu Room
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "moneymate_database"
            ).build();
        }

        // Trả về đối tượng cơ sở dữ liệu
        return instance;
    }
}

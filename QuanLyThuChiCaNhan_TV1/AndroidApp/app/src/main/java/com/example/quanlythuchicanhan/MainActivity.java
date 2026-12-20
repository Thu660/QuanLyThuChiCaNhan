
package com.example.quanlythuchicanhan;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.ui.TransactionListActivity;
import com.example.quanlythuchicanhan.utils.TestDataSeeder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MoneyMate";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "MainActivity đã được mở");

        AppDatabase database =
                DatabaseClient.getInstance(this);

        executor.execute(() -> {

            try {
                Log.d(TAG, "Bắt đầu tạo dữ liệu thử nghiệm");

                int userId =
                        TestDataSeeder.taoDuLieuThuNghiem(database);

                Log.d(TAG, "Đã tạo dữ liệu. User ID = " + userId);

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Intent intent = new Intent(
                            MainActivity.this,
                            TransactionListActivity.class
                    );

                    intent.putExtra("user_id", userId);

                    Log.d(TAG, "Đang mở TransactionListActivity");

                    startActivity(intent);
                    finish();
                });

            } catch (Exception e) {

                Log.e(TAG, "Lỗi tạo dữ liệu thử nghiệm", e);

                runOnUiThread(() -> Toast.makeText(
                        MainActivity.this,
                        "Lỗi: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

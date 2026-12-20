package com.example.quanlythuchicanhan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchicanhan.R;
import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.User;
import com.example.quanlythuchicanhan.utils.InsetsUtil;
import com.example.quanlythuchicanhan.utils.MoneyUtil;
import com.example.quanlythuchicanhan.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Trang chủ: lời chào, tổng số dư, tổng thu, tổng chi
 * và các nút chuyển sang Giao dịch / Thống kê / Cá nhân.
 */
public class HomeActivity extends AppCompatActivity {

    private TextView tvXinChao, tvTongSoDu, tvTongThu, tvTongChi;
    private Button btnGiaoDich, btnThongKe, btnCaNhan;

    private AppDatabase database;
    private SessionManager session;
    private int userId;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Chưa đăng nhập thì quay về màn hình đăng nhập
        session = new SessionManager(this);
        if (!session.daDangNhap()) {
            chuyenVeDangNhap();
            return;
        }
        userId = session.getUserId();

        setContentView(R.layout.activity_home);
        InsetsUtil.apDungKhoangDem(findViewById(R.id.root));

        database = DatabaseClient.getInstance(this);

        tvXinChao = findViewById(R.id.tvXinChao);
        tvTongSoDu = findViewById(R.id.tvTongSoDu);
        tvTongThu = findViewById(R.id.tvTongThu);
        tvTongChi = findViewById(R.id.tvTongChi);
        btnGiaoDich = findViewById(R.id.btnGiaoDich);
        btnThongKe = findViewById(R.id.btnThongKe);
        btnCaNhan = findViewById(R.id.btnCaNhan);

        // Chuyển sang màn hình giao dịch của TV2, truyền kèm user_id
        btnGiaoDich.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, TransactionListActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        // TODO (TV3): khi có StatisticActivity thì thay Toast bằng startActivity,
        // nhớ truyền kèm intent.putExtra("user_id", userId)
        btnThongKe.setOnClickListener(v ->
                Toast.makeText(this, "Màn hình Thống kê đang được phát triển",
                        Toast.LENGTH_SHORT).show());

        btnCaNhan.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));
    }

    // Mỗi lần quay lại trang chủ (ví dụ sau khi thêm giao dịch) đều tải lại số liệu
    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            taiDuLieu();
        }
    }

    private void taiDuLieu() {
        executor.execute(() -> {
            try {
                User user = database.userDao().getUserById(userId);
                long tongThu = database.transactionDao().getTotalIncome(userId);
                long tongChi = database.transactionDao().getTotalExpense(userId);

                runOnUiThread(() -> {
                    if (user == null) {
                        // Tài khoản không còn tồn tại -> đăng xuất
                        session.dangXuat();
                        chuyenVeDangNhap();
                        return;
                    }
                    tvXinChao.setText("Xin chào, " + user.getFullName());
                    tvTongSoDu.setText(MoneyUtil.dinhDang(tongThu - tongChi));
                    tvTongThu.setText("+" + MoneyUtil.dinhDang(tongThu));
                    tvTongChi.setText("-" + MoneyUtil.dinhDang(tongChi));
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Không tải được dữ liệu", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void chuyenVeDangNhap() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

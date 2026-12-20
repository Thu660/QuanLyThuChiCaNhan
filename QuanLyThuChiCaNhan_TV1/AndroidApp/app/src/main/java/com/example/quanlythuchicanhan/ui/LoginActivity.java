package com.example.quanlythuchicanhan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchicanhan.R;
import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.User;
import com.example.quanlythuchicanhan.utils.InsetsUtil;
import com.example.quanlythuchicanhan.utils.SecurityUtil;
import com.example.quanlythuchicanhan.utils.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Màn hình đăng nhập (màn hình đầu tiên của ứng dụng).
 * Cho phép đăng nhập bằng tên đăng nhập, email hoặc số điện thoại.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText edtTaiKhoan, edtMatKhau;
    private Button btnDangNhap;
    private TextView tvDangKy;

    private AppDatabase database;
    private SessionManager session;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Nếu đã đăng nhập từ lần trước thì vào thẳng trang chủ
        session = new SessionManager(this);
        if (session.daDangNhap()) {
            moTrangChu();
            return;
        }

        setContentView(R.layout.activity_login);
        InsetsUtil.apDungKhoangDem(findViewById(R.id.root));

        database = DatabaseClient.getInstance(this);

        edtTaiKhoan = findViewById(R.id.edtTaiKhoan);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        btnDangNhap = findViewById(R.id.btnDangNhap);
        tvDangKy = findViewById(R.id.tvDangKy);

        btnDangNhap.setOnClickListener(v -> xuLyDangNhap());

        tvDangKy.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void xuLyDangNhap() {
        String taiKhoan = edtTaiKhoan.getText().toString().trim();
        String matKhau = edtMatKhau.getText().toString();

        // Kiểm tra dữ liệu nhập
        if (taiKhoan.isEmpty()) {
            edtTaiKhoan.setError("Vui lòng nhập tài khoản");
            edtTaiKhoan.requestFocus();
            return;
        }
        if (matKhau.isEmpty()) {
            edtMatKhau.setError("Vui lòng nhập mật khẩu");
            edtMatKhau.requestFocus();
            return;
        }

        // Tránh bấm nhiều lần trong lúc đang kiểm tra
        btnDangNhap.setEnabled(false);

        // Room không cho truy vấn trên luồng chính nên phải chạy ở luồng nền
        executor.execute(() -> {
            User user = null;
            boolean loi = false;

            try {
                // Tìm theo tên đăng nhập, không có thì tìm theo email, rồi số điện thoại
                user = database.userDao().getUserByUsername(taiKhoan);
                if (user == null) {
                    user = database.userDao().getUserByEmail(taiKhoan);
                }
                if (user == null) {
                    user = database.userDao().getUserByPhone(taiKhoan);
                }
            } catch (Exception e) {
                loi = true;
            }

            // Kiểm tra mật khẩu: băm mật khẩu nhập vào với salt đã lưu rồi so sánh
            boolean dung = false;
            if (user != null) {
                String hashNhap = SecurityUtil.maHoaMatKhau(matKhau, user.getSalt());
                dung = hashNhap.equals(user.getPasswordHash());
            }

            final User userDangNhap = user;
            final boolean dangNhapDung = dung;
            final boolean coLoi = loi;

            // Quay về luồng giao diện để hiển thị kết quả
            runOnUiThread(() -> {
                btnDangNhap.setEnabled(true);

                if (coLoi) {
                    Toast.makeText(this, "Có lỗi xảy ra, vui lòng thử lại",
                            Toast.LENGTH_SHORT).show();
                } else if (dangNhapDung) {
                    session.luuDangNhap(userDangNhap.getId());
                    Toast.makeText(this, "Đăng nhập thành công",
                            Toast.LENGTH_SHORT).show();
                    moTrangChu();
                } else {
                    Toast.makeText(this, "Sai tài khoản hoặc mật khẩu",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void moTrangChu() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

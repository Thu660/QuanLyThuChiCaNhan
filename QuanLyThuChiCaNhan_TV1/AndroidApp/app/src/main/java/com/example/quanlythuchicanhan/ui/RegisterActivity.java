package com.example.quanlythuchicanhan.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchicanhan.R;
import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.User;
import com.example.quanlythuchicanhan.utils.DefaultCategorySeeder;
import com.example.quanlythuchicanhan.utils.InsetsUtil;
import com.example.quanlythuchicanhan.utils.SecurityUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Màn hình đăng ký tài khoản mới.
 * Sau khi đăng ký sẽ tự tạo sẵn các danh mục thu/chi mặc định cho người dùng.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText edtHoTen, edtTenDangNhap, edtEmail, edtSoDienThoai;
    private EditText edtMatKhau, edtNhapLaiMatKhau;
    private Button btnDangKy;
    private TextView tvQuayLaiDangNhap;

    private AppDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        InsetsUtil.apDungKhoangDem(findViewById(R.id.root));

        database = DatabaseClient.getInstance(this);

        edtHoTen = findViewById(R.id.edtHoTen);
        edtTenDangNhap = findViewById(R.id.edtTenDangNhap);
        edtEmail = findViewById(R.id.edtEmail);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        edtNhapLaiMatKhau = findViewById(R.id.edtNhapLaiMatKhau);
        btnDangKy = findViewById(R.id.btnDangKy);
        tvQuayLaiDangNhap = findViewById(R.id.tvQuayLaiDangNhap);

        btnDangKy.setOnClickListener(v -> xuLyDangKy());
        tvQuayLaiDangNhap.setOnClickListener(v -> finish());
    }

    private void xuLyDangKy() {
        String hoTen = edtHoTen.getText().toString().trim();
        String tenDangNhap = edtTenDangNhap.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String sdt = edtSoDienThoai.getText().toString().trim();
        String matKhau = edtMatKhau.getText().toString();
        String nhapLai = edtNhapLaiMatKhau.getText().toString();

        // ----- Kiểm tra định dạng dữ liệu -----
        if (hoTen.isEmpty()) {
            edtHoTen.setError("Vui lòng nhập họ và tên");
            edtHoTen.requestFocus();
            return;
        }
        if (tenDangNhap.length() < 4) {
            edtTenDangNhap.setError("Tên đăng nhập tối thiểu 4 ký tự");
            edtTenDangNhap.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            edtEmail.requestFocus();
            return;
        }
        if (!sdt.matches("\\d{9,11}")) {
            edtSoDienThoai.setError("Số điện thoại phải gồm 9-11 chữ số");
            edtSoDienThoai.requestFocus();
            return;
        }
        if (matKhau.length() < 6) {
            edtMatKhau.setError("Mật khẩu tối thiểu 6 ký tự");
            edtMatKhau.requestFocus();
            return;
        }
        if (!matKhau.equals(nhapLai)) {
            edtNhapLaiMatKhau.setError("Mật khẩu nhập lại không khớp");
            edtNhapLaiMatKhau.requestFocus();
            return;
        }

        btnDangKy.setEnabled(false);

        // ----- Kiểm tra trùng và lưu vào CSDL (chạy ở luồng nền) -----
        executor.execute(() -> {
            String thongBaoLoi = null;
            EditText oLoi = null;

            try {
                if (database.userDao().countUsername(tenDangNhap) > 0) {
                    thongBaoLoi = "Tên đăng nhập đã tồn tại";
                    oLoi = edtTenDangNhap;
                } else if (database.userDao().countEmail(email) > 0) {
                    thongBaoLoi = "Email đã được sử dụng";
                    oLoi = edtEmail;
                } else if (database.userDao().countPhone(sdt) > 0) {
                    thongBaoLoi = "Số điện thoại đã được sử dụng";
                    oLoi = edtSoDienThoai;
                } else {
                    // Tạo mã muối và băm mật khẩu
                    String salt = SecurityUtil.taoMaMuoi();
                    String hash = SecurityUtil.maHoaMatKhau(matKhau, salt);
                    String ngayTao = new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());

                    User user = new User(tenDangNhap, hash, salt,
                            hoTen, email, sdt, ngayTao);

                    long id = database.userDao().insertUser(user);

                    // Tạo danh mục thu/chi mặc định cho tài khoản mới
                    DefaultCategorySeeder.taoDanhMucMacDinh(database, (int) id);
                }
            } catch (Exception e) {
                thongBaoLoi = "Đăng ký thất bại, vui lòng thử lại";
            }

            final String loi = thongBaoLoi;
            final EditText oNhapLoi = oLoi;

            runOnUiThread(() -> {
                btnDangKy.setEnabled(true);

                if (loi == null) {
                    Toast.makeText(this, "Đăng ký thành công! Hãy đăng nhập",
                            Toast.LENGTH_LONG).show();
                    finish();   // quay lại màn hình đăng nhập
                } else if (oNhapLoi != null) {
                    oNhapLoi.setError(loi);
                    oNhapLoi.requestFocus();
                } else {
                    Toast.makeText(this, loi, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

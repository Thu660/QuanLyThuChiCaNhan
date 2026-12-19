package com.example.quanlytaichinh;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinh.database.DatabaseHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtHoTen, edtTenDangNhap, edtEmail, edtSoDienThoai, edtMatKhau, edtNhapLaiMatKhau;
    private Button btnDangKy;
    private TextView tvQuayLaiDangNhap;

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        edtHoTen = findViewById(R.id.edtHoTen);
        edtTenDangNhap = findViewById(R.id.edtTenDangNhap);
        edtEmail = findViewById(R.id.edtEmail);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        edtNhapLaiMatKhau = findViewById(R.id.edtNhapLaiMatKhau);
        btnDangKy = findViewById(R.id.btnDangKy);
        tvQuayLaiDangNhap = findViewById(R.id.tvQuayLaiDangNhap);

        btnDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                xuLyDangKy();
            }
        });

        tvQuayLaiDangNhap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void xuLyDangKy() {
        String hoTen = edtHoTen.getText().toString().trim();
        String tenDangNhap = edtTenDangNhap.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String sdt = edtSoDienThoai.getText().toString().trim();
        String matKhau = edtMatKhau.getText().toString();
        String nhapLai = edtNhapLaiMatKhau.getText().toString();

        // ----- Kiểm tra dữ liệu -----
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
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            edtEmail.requestFocus();
            return;
        }
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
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

        // ----- Kiểm tra trùng -----
        if (db.daTonTai("ten_dang_nhap", tenDangNhap)) {
            edtTenDangNhap.setError("Tên đăng nhập đã tồn tại");
            edtTenDangNhap.requestFocus();
            return;
        }
        if (!email.isEmpty() && db.daTonTai("email", email)) {
            edtEmail.setError("Email đã được sử dụng");
            edtEmail.requestFocus();
            return;
        }
        if (!sdt.isEmpty() && db.daTonTai("so_dien_thoai", sdt)) {
            edtSoDienThoai.setError("Số điện thoại đã được sử dụng");
            edtSoDienThoai.requestFocus();
            return;
        }

        // ----- Lưu vào CSDL -----
        long ketQua = db.dangKy(tenDangNhap, matKhau, hoTen, email, sdt);
        if (ketQua == -1) {
            Toast.makeText(this, "Đăng ký thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Đăng ký thành công! Hãy đăng nhập", Toast.LENGTH_LONG).show();
            finish();   // quay lại màn hình đăng nhập
        }
    }
}

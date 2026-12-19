package com.example.quanlytaichinh;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinh.database.DatabaseHelper;
import com.example.quanlytaichinh.models.User;
import com.example.quanlytaichinh.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText edtTaiKhoan, edtMatKhau;
    private Button btnDangNhap;
    private TextView tvDangKy;

    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        // Nếu đã đăng nhập từ lần trước thì vào thẳng màn hình chính
        if (session.daDangNhap()) {
            chuyenSangManHinhChinh();
            return;
        }

        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        edtTaiKhoan = findViewById(R.id.edtTaiKhoan);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        btnDangNhap = findViewById(R.id.btnDangNhap);
        tvDangKy = findViewById(R.id.tvDangKy);

        btnDangNhap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                xuLyDangNhap();
            }
        });

        tvDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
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

        User user = db.dangNhap(taiKhoan, matKhau);
        if (user == null) {
            Toast.makeText(this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show();
        } else {
            session.luuDangNhap(user.getMaNguoiDung());
            Toast.makeText(this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
            chuyenSangManHinhChinh();
        }
    }

    private void chuyenSangManHinhChinh() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}

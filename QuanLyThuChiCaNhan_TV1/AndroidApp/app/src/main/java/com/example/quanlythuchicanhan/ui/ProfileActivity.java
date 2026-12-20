package com.example.quanlythuchicanhan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
 * Màn hình cá nhân: xem/sửa thông tin, đổi mật khẩu, đăng xuất.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvTenDangNhap, tvNgayTao;
    private EditText edtHoTen, edtEmail, edtSoDienThoai;
    private Button btnLuuThongTin, btnDoiMatKhau, btnDangXuat;

    private AppDatabase database;
    private SessionManager session;
    private int userId;

    // Người dùng đang hiển thị (đọc từ CSDL)
    private User nguoiDung;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        InsetsUtil.apDungKhoangDem(findViewById(R.id.root));

        session = new SessionManager(this);
        userId = session.getUserId();
        database = DatabaseClient.getInstance(this);

        tvTenDangNhap = findViewById(R.id.tvTenDangNhap);
        tvNgayTao = findViewById(R.id.tvNgayTao);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtEmail = findViewById(R.id.edtEmail);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        btnLuuThongTin = findViewById(R.id.btnLuuThongTin);
        btnDoiMatKhau = findViewById(R.id.btnDoiMatKhau);
        btnDangXuat = findViewById(R.id.btnDangXuat);

        btnLuuThongTin.setOnClickListener(v -> luuThongTin());
        btnDoiMatKhau.setOnClickListener(v -> hienDialogDoiMatKhau());
        btnDangXuat.setOnClickListener(v -> xacNhanDangXuat());

        taiThongTin();
    }

    // Đọc thông tin người dùng từ CSDL rồi hiển thị
    private void taiThongTin() {
        executor.execute(() -> {
            User user = database.userDao().getUserById(userId);

            runOnUiThread(() -> {
                if (user == null) {
                    dangXuat();
                    return;
                }
                nguoiDung = user;
                tvTenDangNhap.setText("Tên đăng nhập: " + user.getUsername());
                tvNgayTao.setText("Ngày tạo tài khoản: " + user.getCreatedAt());
                edtHoTen.setText(user.getFullName());
                edtEmail.setText(user.getEmail());
                edtSoDienThoai.setText(user.getPhone());
            });
        });
    }

    // ================= SỬA THÔNG TIN =================
    private void luuThongTin() {
        if (nguoiDung == null) return;

        String hoTen = edtHoTen.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String sdt = edtSoDienThoai.getText().toString().trim();

        if (hoTen.isEmpty()) {
            edtHoTen.setError("Họ và tên không được để trống");
            edtHoTen.requestFocus();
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

        executor.execute(() -> {
            String loi = null;
            EditText oLoi = null;

            try {
                // Email / số điện thoại không được trùng với người dùng KHÁC
                User trungEmail = database.userDao().getUserByEmail(email);
                User trungSdt = database.userDao().getUserByPhone(sdt);

                if (trungEmail != null && trungEmail.getId() != userId) {
                    loi = "Email đã được người khác sử dụng";
                    oLoi = edtEmail;
                } else if (trungSdt != null && trungSdt.getId() != userId) {
                    loi = "Số điện thoại đã được người khác sử dụng";
                    oLoi = edtSoDienThoai;
                } else {
                    nguoiDung.setFullName(hoTen);
                    nguoiDung.setEmail(email);
                    nguoiDung.setPhone(sdt);
                    database.userDao().updateUser(nguoiDung);
                }
            } catch (Exception e) {
                loi = "Cập nhật thất bại, vui lòng thử lại";
            }

            final String thongBaoLoi = loi;
            final EditText oNhapLoi = oLoi;

            runOnUiThread(() -> {
                if (thongBaoLoi == null) {
                    Toast.makeText(this, "Cập nhật thông tin thành công",
                            Toast.LENGTH_SHORT).show();
                } else if (oNhapLoi != null) {
                    oNhapLoi.setError(thongBaoLoi);
                    oNhapLoi.requestFocus();
                } else {
                    Toast.makeText(this, thongBaoLoi, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // ================= ĐỔI MẬT KHẨU =================
    private void hienDialogDoiMatKhau() {
        if (nguoiDung == null) return;

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_change_password, null);
        EditText edtCu = dialogView.findViewById(R.id.edtMatKhauCu);
        EditText edtMoi = dialogView.findViewById(R.id.edtMatKhauMoi);
        EditText edtNhapLai = dialogView.findViewById(R.id.edtNhapLaiMatKhauMoi);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Đổi mật khẩu")
                .setView(dialogView)
                .setPositiveButton("Đổi", null)   // gán sự kiện bên dưới để không tự đóng khi nhập sai
                .setNegativeButton("Hủy", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String cu = edtCu.getText().toString();
            String moi = edtMoi.getText().toString();
            String nhapLai = edtNhapLai.getText().toString();

            // Kiểm tra mật khẩu hiện tại bằng dữ liệu đang giữ trong bộ nhớ
            String hashCu = SecurityUtil.maHoaMatKhau(cu, nguoiDung.getSalt());
            if (!hashCu.equals(nguoiDung.getPasswordHash())) {
                edtCu.setError("Mật khẩu hiện tại không đúng");
                return;
            }
            if (moi.length() < 6) {
                edtMoi.setError("Mật khẩu mới tối thiểu 6 ký tự");
                return;
            }
            if (!moi.equals(nhapLai)) {
                edtNhapLai.setError("Mật khẩu nhập lại không khớp");
                return;
            }

            // Tạo salt mới và lưu mật khẩu mới
            String saltMoi = SecurityUtil.taoMaMuoi();
            String hashMoi = SecurityUtil.maHoaMatKhau(moi, saltMoi);
            nguoiDung.setSalt(saltMoi);
            nguoiDung.setPasswordHash(hashMoi);

            executor.execute(() -> {
                database.userDao().updateUser(nguoiDung);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Đổi mật khẩu thành công",
                            Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                });
            });
        });
    }

    // ================= ĐĂNG XUẤT =================
    private void xacNhanDangXuat() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> dangXuat())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void dangXuat() {
        session.dangXuat();
        Intent intent = new Intent(this, LoginActivity.class);
        // Xóa các màn hình cũ để bấm Back không quay lại được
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

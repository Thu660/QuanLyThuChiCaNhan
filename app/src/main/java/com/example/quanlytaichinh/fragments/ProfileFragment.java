package com.example.quanlytaichinh.fragments;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinh.LoginActivity;
import com.example.quanlytaichinh.R;
import com.example.quanlytaichinh.database.DatabaseHelper;
import com.example.quanlytaichinh.models.User;
import com.example.quanlytaichinh.utils.SessionManager;

// Màn hình Cá nhân: xem/sửa thông tin, đổi mật khẩu, đăng xuất
public class ProfileFragment extends Fragment {

    private TextView tvTenDangNhap, tvNgayTao;
    private EditText edtHoTen, edtEmail, edtSoDienThoai;
    private Button btnLuuThongTin, btnDoiMatKhau, btnDangXuat;

    private DatabaseHelper db;
    private SessionManager session;
    private int maNguoiDung;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvTenDangNhap = view.findViewById(R.id.tvTenDangNhap);
        tvNgayTao = view.findViewById(R.id.tvNgayTao);
        edtHoTen = view.findViewById(R.id.edtHoTen);
        edtEmail = view.findViewById(R.id.edtEmail);
        edtSoDienThoai = view.findViewById(R.id.edtSoDienThoai);
        btnLuuThongTin = view.findViewById(R.id.btnLuuThongTin);
        btnDoiMatKhau = view.findViewById(R.id.btnDoiMatKhau);
        btnDangXuat = view.findViewById(R.id.btnDangXuat);

        db = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());
        maNguoiDung = session.getMaNguoiDung();

        hienThiThongTin();

        btnLuuThongTin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                luuThongTin();
            }
        });

        btnDoiMatKhau.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hienDialogDoiMatKhau();
            }
        });

        btnDangXuat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                xacNhanDangXuat();
            }
        });

        return view;
    }

    // Đổ thông tin người dùng lên màn hình
    private void hienThiThongTin() {
        User user = db.layNguoiDung(maNguoiDung);
        if (user == null) return;

        tvTenDangNhap.setText("Tên đăng nhập: " + user.getTenDangNhap());
        tvNgayTao.setText("Ngày tạo tài khoản: " + user.getNgayTao());
        edtHoTen.setText(user.getHoVaTen());
        edtEmail.setText(user.getEmail() == null ? "" : user.getEmail());
        edtSoDienThoai.setText(user.getSoDienThoai() == null ? "" : user.getSoDienThoai());
    }

    // Lưu thông tin đã chỉnh sửa
    private void luuThongTin() {
        String hoTen = edtHoTen.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String sdt = edtSoDienThoai.getText().toString().trim();

        if (hoTen.isEmpty()) {
            edtHoTen.setError("Họ và tên không được để trống");
            return;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Email không hợp lệ");
            return;
        }
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
            edtSoDienThoai.setError("Số điện thoại phải gồm 9-11 chữ số");
            return;
        }
        if (!email.isEmpty() && db.biNguoiKhacDung("email", email, maNguoiDung)) {
            edtEmail.setError("Email đã được người khác sử dụng");
            return;
        }
        if (!sdt.isEmpty() && db.biNguoiKhacDung("so_dien_thoai", sdt, maNguoiDung)) {
            edtSoDienThoai.setError("Số điện thoại đã được người khác sử dụng");
            return;
        }

        if (db.capNhatThongTin(maNguoiDung, hoTen, email, sdt)) {
            Toast.makeText(getContext(), "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    // Hộp thoại đổi mật khẩu
    private void hienDialogDoiMatKhau() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_doi_mat_khau, null);
        final EditText edtCu = dialogView.findViewById(R.id.edtMatKhauCu);
        final EditText edtMoi = dialogView.findViewById(R.id.edtMatKhauMoi);
        final EditText edtNhapLai = dialogView.findViewById(R.id.edtNhapLaiMatKhauMoi);

        final AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Đổi mật khẩu")
                .setView(dialogView)
                .setPositiveButton("Đổi", null)   // gán sự kiện bên dưới để không tự đóng khi nhập sai
                .setNegativeButton("Hủy", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String cu = edtCu.getText().toString();
                String moi = edtMoi.getText().toString();
                String nhapLai = edtNhapLai.getText().toString();

                if (!db.kiemTraMatKhau(maNguoiDung, cu)) {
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

                if (db.doiMatKhau(maNguoiDung, moi)) {
                    Toast.makeText(getContext(), "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Đổi mật khẩu thất bại", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Hỏi xác nhận trước khi đăng xuất
    private void xacNhanDangXuat() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        session.dangXuat();
                        Intent intent = new Intent(getActivity(), LoginActivity.class);
                        // Xóa toàn bộ màn hình cũ để không bấm Back quay lại được
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}

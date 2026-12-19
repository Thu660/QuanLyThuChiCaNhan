package com.example.quanlytaichinh.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinh.R;
import com.example.quanlytaichinh.database.DatabaseHelper;
import com.example.quanlytaichinh.models.User;
import com.example.quanlytaichinh.utils.MoneyUtil;
import com.example.quanlytaichinh.utils.SessionManager;

// Trang chủ: lời chào, tổng số dư, tổng thu, tổng chi
public class HomeFragment extends Fragment {

    private TextView tvXinChao, tvTongSoDu, tvTongThu, tvTongChi;
    private DatabaseHelper db;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvXinChao = view.findViewById(R.id.tvXinChao);
        tvTongSoDu = view.findViewById(R.id.tvTongSoDu);
        tvTongThu = view.findViewById(R.id.tvTongThu);
        tvTongChi = view.findViewById(R.id.tvTongChi);

        db = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());

        return view;
    }

    // Mỗi lần quay lại trang chủ đều tải lại số liệu mới
    @Override
    public void onResume() {
        super.onResume();
        taiDuLieu();
    }

    private void taiDuLieu() {
        int maNguoiDung = session.getMaNguoiDung();

        User user = db.layNguoiDung(maNguoiDung);
        if (user != null) {
            tvXinChao.setText("Xin chào, " + user.getHoVaTen());
        }

        long tongThu = db.tongTheoLoai(maNguoiDung, "THU");
        long tongChi = db.tongTheoLoai(maNguoiDung, "CHI");
        long soDu = tongThu - tongChi;

        tvTongSoDu.setText(MoneyUtil.dinhDang(soDu));
        tvTongThu.setText("+" + MoneyUtil.dinhDang(tongThu));
        tvTongChi.setText("-" + MoneyUtil.dinhDang(tongChi));
    }
}

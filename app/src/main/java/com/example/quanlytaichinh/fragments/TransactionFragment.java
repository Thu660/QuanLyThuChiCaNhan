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

// TODO (TV2): màn hình quản lý thu chi - thêm, sửa, xóa, tìm kiếm giao dịch.
// TV1 chỉ tạo fragment trống để thanh điều hướng hoạt động.
// TV2 hãy thay nội dung layout fragment_placeholder bằng layout của mình.
public class TransactionFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_placeholder, container, false);
        ((TextView) view.findViewById(R.id.tvPlaceholder)).setText("Màn hình Giao dịch (TV2 phát triển)");
        return view;
    }
}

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

// TODO (TV3): màn hình thống kê theo ngày/tuần/tháng/năm, biểu đồ, nhắc nhở.
// TV1 chỉ tạo fragment trống để thanh điều hướng hoạt động.
public class StatisticFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_placeholder, container, false);
        ((TextView) view.findViewById(R.id.tvPlaceholder)).setText("Màn hình Thống kê (TV3 phát triển)");
        return view;
    }
}

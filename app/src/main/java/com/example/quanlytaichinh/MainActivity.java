package com.example.quanlytaichinh;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinh.fragments.HomeFragment;
import com.example.quanlytaichinh.fragments.ProfileFragment;
import com.example.quanlytaichinh.fragments.StatisticFragment;
import com.example.quanlytaichinh.fragments.TransactionFragment;
import com.example.quanlytaichinh.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

// Màn hình chính: chứa thanh điều hướng dưới (Home / Giao dịch / Thống kê / Cá nhân)
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Chưa đăng nhập thì quay về màn hình đăng nhập
        session = new SessionManager(this);
        if (!session.daDangNhap()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment fragment = null;
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    fragment = new HomeFragment();
                } else if (id == R.id.nav_giao_dich) {
                    fragment = new TransactionFragment();   // TV2 làm
                } else if (id == R.id.nav_thong_ke) {
                    fragment = new StatisticFragment();     // TV3 làm
                } else if (id == R.id.nav_ca_nhan) {
                    fragment = new ProfileFragment();
                }

                if (fragment != null) {
                    hienThiFragment(fragment);
                    return true;
                }
                return false;
            }
        });

        // Lần đầu mở app: hiển thị trang chủ
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void hienThiFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}

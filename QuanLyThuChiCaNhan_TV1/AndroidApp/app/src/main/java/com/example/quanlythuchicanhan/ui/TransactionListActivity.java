
package com.example.quanlythuchicanhan.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchicanhan.R;
import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.Category;
import com.example.quanlythuchicanhan.model.Transaction;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionListActivity extends AppCompatActivity {

    private EditText edtTimKiem;
    private Button btnTatCa, btnLocThu, btnLocChi, btnThemGiaoDich;
    private ListView lvGiaoDich;
    private TextView tvKhongCoGiaoDich;

    private AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final List<Transaction> danhSachGiaoDich =
            new ArrayList<>();

    private final List<String> noiDungHienThi =
            new ArrayList<>();

    private final Map<Integer, String> tenDanhMucTheoId =
            new HashMap<>();

    private ArrayAdapter<String> adapter;

    private int userId = -1;
    private String boLoc = "ALL";
    private String tuKhoa = "";
    private int lanTaiDuLieu = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_list);

        userId = getIntent().getIntExtra("user_id", -1);
        database = DatabaseClient.getInstance(this);

        anhXaGiaoDien();
        thietLapDanhSach();
        thietLapSuKien();
        capNhatMauBoLoc();

        if (userId <= 0) {
            Toast.makeText(this,
                    "Không xác định được tài khoản",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        taiDanhSachGiaoDich();
    }

    private void anhXaGiaoDien() {

        edtTimKiem = findViewById(R.id.edtTimKiem);

        btnTatCa = findViewById(R.id.btnTatCa);
        btnLocThu = findViewById(R.id.btnLocThu);
        btnLocChi = findViewById(R.id.btnLocChi);
        btnThemGiaoDich = findViewById(R.id.btnThemGiaoDich);

        lvGiaoDich = findViewById(R.id.lvGiaoDich);
        tvKhongCoGiaoDich = findViewById(R.id.tvKhongCoGiaoDich);

        btnTatCa.setText("Tất cả");
        btnLocThu.setText("Thu");
        btnLocChi.setText("Chi");
    }

    private void thietLapDanhSach() {

        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                noiDungHienThi
        ) {

            @Override
            public View getView(
                    int position,
                    View convertView,
                    android.view.ViewGroup parent) {

                View view = super.getView(position, convertView, parent);

                TextView dongTieuDe =
                        view.findViewById(android.R.id.text1);

                TextView dongChiTiet =
                        view.findViewById(android.R.id.text2);

                Transaction transaction =
                        danhSachGiaoDich.get(position);

                String tenDanhMuc =
                        tenDanhMucTheoId.get(transaction.getCategoryId());

                if (tenDanhMuc == null) {
                    tenDanhMuc = "Không rõ danh mục";
                }

                boolean laKhoanThu =
                        transaction.getType().equals("INCOME");

                String kyHieu = laKhoanThu ? "+" : "-";

                int mau = android.graphics.Color.parseColor(
                        laKhoanThu ? "#19A66A" : "#D94B59"
                );

                dongTieuDe.setText(
                        tenDanhMuc + "   "
                                + kyHieu
                                + dinhDangTien(transaction.getAmount())
                                + " VNĐ"
                );

                dongTieuDe.setTextColor(mau);
                dongTieuDe.setTextSize(15);

                String ghiChu = transaction.getNote();

                if (ghiChu == null || ghiChu.trim().isEmpty()) {
                    ghiChu = "Không có ghi chú";
                }

                dongChiTiet.setText(
                        dinhDangNgay(transaction.getTransDate())
                                + " • " + ghiChu
                );

                dongChiTiet.setTextColor(
                        android.graphics.Color.GRAY
                );

                dongChiTiet.setTextSize(13);

                return view;
            }
        };

        lvGiaoDich.setAdapter(adapter);

        // Nhấn một lần để sửa giao dịch.
        lvGiaoDich.setOnItemClickListener((parent, view, position, id) -> {

            if (position < 0 || position >= danhSachGiaoDich.size()) {
                return;
            }

            Transaction transaction =
                    danhSachGiaoDich.get(position);

            Intent intent = new Intent(
                    TransactionListActivity.this,
                    AddTransactionActivity.class
            );

            intent.putExtra("user_id", userId);
            intent.putExtra("transaction_id", transaction.getId());

            startActivity(intent);
        });

        // Nhấn giữ để xóa giao dịch.
        lvGiaoDich.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (position < 0 ||
                            position >= danhSachGiaoDich.size()) {
                        return true;
                    }

                    Transaction transaction =
                            danhSachGiaoDich.get(position);

                    hienThiXacNhanXoa(transaction);

                    return true;
                }
        );
    }

    private void thietLapSuKien() {

        btnThemGiaoDich.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    AddTransactionActivity.class
            );

            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnTatCa.setOnClickListener(v -> {
            boLoc = "ALL";
            capNhatMauBoLoc();
            taiDanhSachGiaoDich();
        });

        btnLocThu.setOnClickListener(v -> {
            boLoc = "INCOME";
            capNhatMauBoLoc();
            taiDanhSachGiaoDich();
        });

        btnLocChi.setOnClickListener(v -> {
            boLoc = "EXPENSE";
            capNhatMauBoLoc();
            taiDanhSachGiaoDich();
        });

        edtTimKiem.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                tuKhoa = s.toString().trim();
                taiDanhSachGiaoDich();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void hienThiXacNhanXoa(Transaction transaction) {

        String tenDanhMuc =
                tenDanhMucTheoId.get(transaction.getCategoryId());

        if (tenDanhMuc == null) {
            tenDanhMuc = "giao dịch này";
        }

        new AlertDialog.Builder(this)
                .setTitle("Xóa giao dịch")
                .setMessage(
                        "Bạn có chắc chắn muốn xóa "
                                + tenDanhMuc + " không?"
                )
                .setNegativeButton("Không", (dialog, which) ->
                        dialog.dismiss())
                .setPositiveButton("Có", (dialog, which) ->
                        xoaGiaoDich(transaction))
                .show();
    }

    private void xoaGiaoDich(Transaction transaction) {

        executor.execute(() -> {

            try {

                // Kiểm tra giao dịch thuộc người dùng hiện tại.
                Transaction hienTai =
                        database.transactionDao()
                                .getTransactionById(
                                        transaction.getId(),
                                        userId
                                );

                if (hienTai == null) {
                    runOnUiThread(() -> Toast.makeText(
                            this,
                            "Giao dịch không còn tồn tại",
                            Toast.LENGTH_SHORT
                    ).show());
                    return;
                }

                database.transactionDao().deleteTransaction(hienTai);

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    Toast.makeText(this,
                            "Đã xóa giao dịch",
                            Toast.LENGTH_SHORT).show();

                    taiDanhSachGiaoDich();
                });

            } catch (Exception e) {

                runOnUiThread(() -> Toast.makeText(
                        this,
                        "Không thể xóa: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }


    private void capNhatMauBoLoc() {

        // Màu xanh dương khi nút được chọn
        int mauChon =
                android.graphics.Color.parseColor("#1976D2");

        // Màu xanh nhạt khi nút chưa được chọn
        int mauThuong =
                android.graphics.Color.parseColor("#E3F0FC");

        // Màu chữ khi được chọn
        int chuChon = android.graphics.Color.WHITE;

        // Màu chữ khi chưa được chọn
        int chuThuong =
                android.graphics.Color.parseColor("#1976D2");

        capNhatMauNut(btnTatCa, boLoc.equals("ALL"),
                mauChon, mauThuong, chuChon, chuThuong);

        capNhatMauNut(btnLocThu, boLoc.equals("INCOME"),
                mauChon, mauThuong, chuChon, chuThuong);

        capNhatMauNut(btnLocChi, boLoc.equals("EXPENSE"),
                mauChon, mauThuong, chuChon, chuThuong);
    }


    private void capNhatMauNut(
            Button button,
            boolean duocChon,
            int mauChon,
            int mauThuong,
            int chuChon,
            int chuThuong) {

        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        duocChon ? mauChon : mauThuong
                )
        );

        button.setTextColor(duocChon ? chuChon : chuThuong);
    }

    private void taiDanhSachGiaoDich() {

        final String tuKhoaHienTai = tuKhoa;
        final String boLocHienTai = boLoc;
        final int maLanTai = ++lanTaiDuLieu;

        executor.execute(() -> {

            try {

                List<Transaction> ketQua;

                if (tuKhoaHienTai.isEmpty()) {

                    if (boLocHienTai.equals("ALL")) {

                        ketQua = database.transactionDao()
                                .getAllTransactions(userId);

                    } else {

                        ketQua = database.transactionDao()
                                .getTransactionsByType(
                                        userId,
                                        boLocHienTai
                                );
                    }

                } else {

                    ketQua = database.transactionDao()
                            .searchTransactions(
                                    userId,
                                    tuKhoaHienTai
                            );

                    if (!boLocHienTai.equals("ALL")) {

                        List<Transaction> daLoc = new ArrayList<>();

                        for (Transaction transaction : ketQua) {

                            if (transaction.getType()
                                    .equals(boLocHienTai)) {
                                daLoc.add(transaction);
                            }
                        }

                        ketQua = daLoc;
                    }
                }

                List<Transaction> ketQuaCuoi =
                        new ArrayList<>(ketQua);

                Map<Integer, String> danhMucTam =
                        new HashMap<>();

                for (Transaction transaction : ketQuaCuoi) {

                    int categoryId = transaction.getCategoryId();

                    if (!danhMucTam.containsKey(categoryId)) {

                        Category category =
                                database.categoryDao()
                                        .getCategoryById(categoryId);

                        String ten = category != null
                                ? category.getName()
                                : "Không rõ danh mục";

                        danhMucTam.put(categoryId, ten);
                    }
                }

                runOnUiThread(() -> {

                    if (isFinishing() ||
                            isDestroyed() ||
                            maLanTai != lanTaiDuLieu) {
                        return;
                    }

                    danhSachGiaoDich.clear();
                    danhSachGiaoDich.addAll(ketQuaCuoi);

                    tenDanhMucTheoId.clear();
                    tenDanhMucTheoId.putAll(danhMucTam);

                    noiDungHienThi.clear();

                    for (Transaction transaction : danhSachGiaoDich) {

                        String tenDanhMuc =
                                tenDanhMucTheoId.get(
                                        transaction.getCategoryId()
                                );

                        if (tenDanhMuc == null) {
                            tenDanhMuc = "Không rõ danh mục";
                        }

                        String kyHieu =
                                transaction.getType().equals("INCOME")
                                        ? "+" : "-";

                        noiDungHienThi.add(
                                tenDanhMuc + "   "
                                        + kyHieu
                                        + dinhDangTien(transaction.getAmount())
                                        + " VNĐ"
                        );
                    }

                    adapter.notifyDataSetChanged();

                    if (danhSachGiaoDich.isEmpty()) {

                        tvKhongCoGiaoDich.setVisibility(View.VISIBLE);
                        lvGiaoDich.setVisibility(View.GONE);

                    } else {

                        tvKhongCoGiaoDich.setVisibility(View.GONE);
                        lvGiaoDich.setVisibility(View.VISIBLE);
                    }
                });

            } catch (Exception e) {

                android.util.Log.e(
                        "MoneyMate",
                        "Lỗi tải danh sách giao dịch",
                        e
                );

                runOnUiThread(() -> {

                    if (!isFinishing() &&
                            !isDestroyed() &&
                            maLanTai == lanTaiDuLieu) {

                        Toast.makeText(this,
                                "Không thể tải giao dịch: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private String dinhDangTien(long soTien) {

        NumberFormat formatter =
                NumberFormat.getInstance(
                        new Locale("vi", "VN")
                );

        return formatter.format(soTien);
    }

    private String dinhDangNgay(String ngay) {

        try {

            SimpleDateFormat dinhDangCu =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                    );

            SimpleDateFormat dinhDangMoi =
                    new SimpleDateFormat(
                            "dd/MM/yyyy",
                            new Locale("vi", "VN")
                    );

            return dinhDangMoi.format(dinhDangCu.parse(ngay));

        } catch (Exception e) {
            return ngay;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (database != null && userId > 0) {
            taiDanhSachGiaoDich();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        lanTaiDuLieu++;
        executor.shutdown();
    }
}

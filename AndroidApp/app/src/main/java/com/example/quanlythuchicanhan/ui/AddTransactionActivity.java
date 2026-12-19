package com.example.quanlythuchicanhan.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuchicanhan.R;
import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.Category;
import com.example.quanlythuchicanhan.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddTransactionActivity extends AppCompatActivity {

    private Button btnKhoanThu, btnKhoanChi;
    private Button btnChonNgay, btnLuuGiaoDich;
    private EditText edtSoTien, edtGhiChu;
    private Spinner spDanhMuc;

    private AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private final List<Category> danhSachDanhMuc =
            new ArrayList<>();

    private String loaiGiaoDich = "INCOME";
    private String ngayGiaoDich;

    private int userId = -1;
    private int transactionId = -1;

    // Mã danh mục cần chọn khi mở chế độ sửa.
    private int categoryIdCanChon = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        database = DatabaseClient.getInstance(this);

        userId = getIntent().getIntExtra("user_id", -1);
        transactionId = getIntent().getIntExtra("transaction_id", -1);

        anhXaGiaoDien();

        Calendar calendar = Calendar.getInstance();
        capNhatNgay(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        thietLapSuKien();

        if (userId <= 0) {
            Toast.makeText(this,
                    "Không xác định được người dùng",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (transactionId > 0) {
            setTitle("Sửa giao dịch");
            btnLuuGiaoDich.setText("Cập nhật giao dịch");
            taiThongTinGiaoDich();
        } else {
            setTitle("Thêm giao dịch");
            taiDanhSachDanhMuc(-1);
        }
    }

    private void anhXaGiaoDien() {
        btnKhoanThu = findViewById(R.id.btnKhoanThu);
        btnKhoanChi = findViewById(R.id.btnKhoanChi);
        btnChonNgay = findViewById(R.id.btnChonNgay);
        btnLuuGiaoDich = findViewById(R.id.btnLuuGiaoDich);

        edtSoTien = findViewById(R.id.edtSoTien);
        edtGhiChu = findViewById(R.id.edtGhiChu);

        spDanhMuc = findViewById(R.id.spDanhMuc);
    }

    private void thietLapSuKien() {

        btnKhoanThu.setOnClickListener(v -> {
            loaiGiaoDich = "INCOME";
            capNhatGiaoDienLoaiGiaoDich();
            taiDanhSachDanhMuc(-1);
        });

        btnKhoanChi.setOnClickListener(v -> {
            loaiGiaoDich = "EXPENSE";
            capNhatGiaoDienLoaiGiaoDich();
            taiDanhSachDanhMuc(-1);
        });

        btnChonNgay.setOnClickListener(v -> moLichChonNgay());

        btnLuuGiaoDich.setOnClickListener(v -> luuGiaoDich());
    }

    private void capNhatGiaoDienLoaiGiaoDich() {

        int xanh = android.graphics.Color.parseColor("#19A66A");
        int mauDo = android.graphics.Color.parseColor("#D94B59");
        int nen = android.graphics.Color.parseColor("#EDE8F8");
        int chu = android.graphics.Color.parseColor("#59458D");

        if (loaiGiaoDich.equals("INCOME")) {

            btnKhoanThu.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(xanh));

            btnKhoanThu.setTextColor(android.graphics.Color.WHITE);

            btnKhoanChi.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(nen));

            btnKhoanChi.setTextColor(chu);

        } else {

            btnKhoanChi.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(mauDo));

            btnKhoanChi.setTextColor(android.graphics.Color.WHITE);

            btnKhoanThu.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(nen));

            btnKhoanThu.setTextColor(chu);
        }
    }

    // Tải thông tin giao dịch cũ để chỉnh sửa.
    private void taiThongTinGiaoDich() {

        executor.execute(() -> {

            try {
                Transaction transaction =
                        database.transactionDao()
                                .getTransactionById(transactionId, userId);

                mainHandler.post(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (transaction == null) {
                        Toast.makeText(this,
                                "Không tìm thấy giao dịch",
                                Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    loaiGiaoDich = transaction.getType();
                    categoryIdCanChon = transaction.getCategoryId();

                    edtSoTien.setText(
                            String.valueOf(transaction.getAmount()));

                    edtGhiChu.setText(
                            transaction.getNote() == null
                                    ? ""
                                    : transaction.getNote());

                    // Khôi phục ngày giao dịch.
                    try {
                        SimpleDateFormat sdf =
                                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

                        Date date = sdf.parse(transaction.getTransDate());

                        if (date != null) {
                            Calendar calendar = Calendar.getInstance();
                            calendar.setTime(date);

                            capNhatNgay(
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                            );
                        }
                    } catch (Exception e) {
                        android.util.Log.e(
                                "MoneyMate",
                                "Lỗi đọc ngày giao dịch",
                                e
                        );
                    }

                    capNhatGiaoDienLoaiGiaoDich();
                    taiDanhSachDanhMuc(categoryIdCanChon);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    Toast.makeText(this,
                            "Không thể tải giao dịch: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    // Tải danh mục theo loại thu hoặc chi.
    private void taiDanhSachDanhMuc(int categoryId) {

        executor.execute(() -> {

            try {
                String loai = loaiGiaoDich;

                List<Category> ketQua =
                        database.categoryDao()
                                .getCategoriesByType(userId, loai);

                mainHandler.post(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    danhSachDanhMuc.clear();
                    danhSachDanhMuc.addAll(ketQua);

                    List<String> tenDanhMuc = new ArrayList<>();

                    for (Category category : danhSachDanhMuc) {
                        tenDanhMuc.add(category.getName());
                    }

                    ArrayAdapter<String> adapter =
                            new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_spinner_item,
                                    tenDanhMuc
                            );

                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item);

                    spDanhMuc.setAdapter(adapter);

                    // Chọn lại danh mục cũ khi đang sửa.
                    if (categoryId > 0) {
                        for (int i = 0; i < danhSachDanhMuc.size(); i++) {
                            if (danhSachDanhMuc.get(i).getId() == categoryId) {
                                spDanhMuc.setSelection(i);
                                break;
                            }
                        }
                    }

                    if (danhSachDanhMuc.isEmpty()) {
                        Toast.makeText(this,
                                "Chưa có danh mục phù hợp",
                                Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                mainHandler.post(() ->
                        Toast.makeText(this,
                                "Lỗi tải danh mục: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
            }
        });
    }

    private void moLichChonNgay() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) ->
                        capNhatNgay(year, month, day),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void capNhatNgay(int year, int month, int day) {

        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day);

        ngayGiaoDich = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(calendar.getTime());

        String ngayHienThi = new SimpleDateFormat(
                "dd/MM/yyyy",
                new Locale("vi", "VN")
        ).format(calendar.getTime());

        btnChonNgay.setText(ngayHienThi);
    }

    // Thêm mới hoặc cập nhật giao dịch.
    private void luuGiaoDich() {

        String soTienText = edtSoTien.getText().toString().trim();
        String ghiChu = edtGhiChu.getText().toString().trim();

        if (soTienText.isEmpty()) {
            edtSoTien.setError("Vui lòng nhập số tiền");
            edtSoTien.requestFocus();
            return;
        }

        long soTien;

        try {
            soTien = Long.parseLong(soTienText);
        } catch (NumberFormatException e) {
            edtSoTien.setError("Số tiền không hợp lệ");
            return;
        }

        if (soTien <= 0) {
            edtSoTien.setError("Số tiền phải lớn hơn 0");
            return;
        }

        if (danhSachDanhMuc.isEmpty()
                || spDanhMuc.getSelectedItemPosition() < 0) {

            Toast.makeText(this,
                    "Vui lòng chọn danh mục",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Category danhMuc = danhSachDanhMuc.get(
                spDanhMuc.getSelectedItemPosition());

        if (!danhMuc.getType().equals(loaiGiaoDich)
                || danhMuc.getUserId() != userId) {

            Toast.makeText(this,
                    "Danh mục không hợp lệ",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String thoiGianTao = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.US
        ).format(new Date());

        Transaction transaction = new Transaction(
                userId,
                danhMuc.getId(),
                loaiGiaoDich,
                soTien,
                ngayGiaoDich,
                ghiChu,
                thoiGianTao
        );

        btnLuuGiaoDich.setEnabled(false);

        executor.execute(() -> {

            try {

                if (transactionId > 0) {

                    // Lấy bản ghi cũ để giữ nguyên ID.
                    Transaction cu =
                            database.transactionDao()
                                    .getTransactionById(transactionId, userId);

                    if (cu == null) {
                        throw new Exception("Giao dịch không còn tồn tại");
                    }

                    // Tạo đối tượng mới với cùng ID của bản ghi cũ.
                    Transaction capNhat = new Transaction(
                            userId,
                            danhMuc.getId(),
                            loaiGiaoDich,
                            soTien,
                            ngayGiaoDich,
                            ghiChu,
                            thoiGianTao
                    );

                    capNhat.setId(transactionId);

                    database.transactionDao().updateTransaction(capNhat);

                } else {
                    database.transactionDao().insertTransaction(transaction);
                }

                mainHandler.post(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    Toast.makeText(this,
                            transactionId > 0
                                    ? "Cập nhật giao dịch thành công!"
                                    : "Thêm giao dịch thành công!",
                            Toast.LENGTH_SHORT).show();

                    setResult(RESULT_OK);
                    finish();
                });

            } catch (Exception e) {

                mainHandler.post(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    btnLuuGiaoDich.setEnabled(true);

                    Toast.makeText(this,
                            "Không thể lưu giao dịch: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}


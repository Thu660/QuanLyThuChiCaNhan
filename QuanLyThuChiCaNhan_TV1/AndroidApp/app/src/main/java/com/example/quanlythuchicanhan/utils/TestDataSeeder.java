
package com.example.quanlythuchicanhan.utils;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.model.Category;
import com.example.quanlythuchicanhan.model.Transaction;
import com.example.quanlythuchicanhan.model.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TestDataSeeder {

    // Tạo tài khoản và dữ liệu thử nghiệm cho TV2
    public static int taoDuLieuThuNghiem(AppDatabase database) {

        // Tìm tài khoản thử nghiệm nếu đã tồn tại
        User user = database.userDao()
                .getUserByUsername("demo_tv2");

        // Nếu chưa có thì tạo tài khoản mới
        if (user == null) {

            String thoiGian = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.US
            ).format(new Date());

            User taiKhoanMoi = new User(
                    "demo_tv2",
                    "TEST_ONLY_PASSWORD_HASH",
                    "TEST_ONLY_SALT",
                    "Tài khoản thử nghiệm TV2",
                    "demo_tv2@example.com",
                    "0900000002",
                    thoiGian
            );

            long idMoi = database.userDao().insertUser(taiKhoanMoi);

            user = database.userDao().getUserById((int) idMoi);
        }

        int userId = user.getId();

        // Tạo danh mục mặc định nếu chưa có
        DefaultCategorySeeder.taoDanhMucMacDinh(
                database,
                userId
        );

        // Chỉ tạo giao dịch mẫu nếu tài khoản chưa có giao dịch
        if (database.transactionDao().countTransactions(userId) == 0) {

            List<Category> danhMucThu =
                    database.categoryDao()
                            .getCategoriesByType(userId, "INCOME");

            List<Category> danhMucChi =
                    database.categoryDao()
                            .getCategoriesByType(userId, "EXPENSE");

            Category luong = timDanhMuc(danhMucThu, "Lương");
            Category anUong = timDanhMuc(danhMucChi, "Ăn uống");
            Category diChuyen = timDanhMuc(danhMucChi, "Di chuyển");

            String ngay = new SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.US
            ).format(new Date());

            String thoiGian = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.US
            ).format(new Date());

            // Thêm giao dịch thu mẫu
            if (luong != null) {
                database.transactionDao().insertTransaction(
                        new Transaction(
                                userId,
                                luong.getId(),
                                "INCOME",
                                12000000L,
                                ngay,
                                "Lương tháng",
                                thoiGian
                        )
                );
            }

            // Thêm giao dịch chi mẫu
            if (anUong != null) {
                database.transactionDao().insertTransaction(
                        new Transaction(
                                userId,
                                anUong.getId(),
                                "EXPENSE",
                                50000L,
                                ngay,
                                "Ăn trưa",
                                thoiGian
                        )
                );
            }

            // Thêm giao dịch chi mẫu
            if (diChuyen != null) {
                database.transactionDao().insertTransaction(
                        new Transaction(
                                userId,
                                diChuyen.getId(),
                                "EXPENSE",
                                30000L,
                                ngay,
                                "Tiền gửi xe",
                                thoiGian
                        )
                );
            }
        }

        return userId;
    }

    // Tìm danh mục theo tên
    private static Category timDanhMuc(
            List<Category> danhSach,
            String ten
    ) {

        for (Category category : danhSach) {
            if (category.getName().equals(ten)) {
                return category;
            }
        }

        return null;
    }
}

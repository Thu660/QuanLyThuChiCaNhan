
package com.example.quanlythuchicanhan.utils;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.model.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp tạo danh mục mặc định cho tài khoản mới.
 */
public class DefaultCategorySeeder {

    /**
     * Tạo danh mục thu và chi cho người dùng.
     *
     * @param database Cơ sở dữ liệu Room
     * @param userId   ID người dùng vừa đăng ký
     */
    public static void taoDanhMucMacDinh(
            AppDatabase database,
            int userId
    ) {

        // Không tạo nếu ID người dùng không hợp lệ
        if (database == null || userId <= 0) {
            return;
        }

        // Danh sách danh mục cần tạo
        List<Category> danhSach = new ArrayList<>();

        // Danh mục khoản thu
        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Lương", "INCOME", "#19A66A"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Thưởng", "INCOME", "#19A66A"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Kinh doanh", "INCOME", "#19A66A"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Đầu tư", "INCOME", "#19A66A"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Khác", "INCOME", "#19A66A"
        );

        // Danh mục khoản chi
        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Ăn uống", "EXPENSE", "#D94B59"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Di chuyển", "EXPENSE", "#D94B59"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Mua sắm", "EXPENSE", "#D94B59"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Học tập", "EXPENSE", "#D94B59"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Hóa đơn", "EXPENSE", "#D94B59"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Giải trí", "EXPENSE", "#D94B59"
        );

        themDanhMucNeuChuaCo(
                database, danhSach, userId,
                "Khác", "EXPENSE", "#D94B59"
        );

        // Lưu các danh mục mới vào Room
        if (!danhSach.isEmpty()) {
            database.categoryDao().insertCategories(danhSach);
        }
    }

    /**
     * Chỉ thêm danh mục nếu tài khoản chưa có danh mục đó.
     */
    private static void themDanhMucNeuChuaCo(
            AppDatabase database,
            List<Category> danhSach,
            int userId,
            String ten,
            String loai,
            String mau
    ) {

        // Kiểm tra danh mục đã tồn tại chưa
        int soLuong = database.categoryDao()
                .countCategory(userId, loai, ten);

        if (soLuong == 0) {

            // Tạo danh mục mới
            Category category = new Category(
                    userId,
                    ten,
                    loai
            );

            // Đánh dấu là danh mục mặc định
            category.setDefault(true);

            // Thiết lập màu sắc
            category.setColor(mau);

            // Thêm vào danh sách chờ lưu
            danhSach.add(category);
        }
    }
}

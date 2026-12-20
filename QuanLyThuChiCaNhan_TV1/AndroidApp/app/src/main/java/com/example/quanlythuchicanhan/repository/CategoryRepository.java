
package com.example.quanlythuchicanhan.repository;

import android.content.Context;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.Category;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryRepository {

    private final AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public CategoryRepository(Context context) {
        database = DatabaseClient.getInstance(context);
    }

    // Thêm danh mục
    public void insertCategory(
            Category category,
            OnResultListener<Long> listener
    ) {
        executor.execute(() -> {
            try {
                long id = database.categoryDao()
                        .insertCategory(category);
                listener.onSuccess(id);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Cập nhật danh mục
    public void updateCategory(
            Category category,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.categoryDao().updateCategory(category);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Xóa danh mục
    public void deleteCategory(
            Category category,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.categoryDao().deleteCategory(category);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lấy tất cả danh mục
    public void getAllCategories(
            int userId,
            OnResultListener<List<Category>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Category> result = database.categoryDao()
                        .getAllCategories(userId);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lọc danh mục theo loại
    public void getCategoriesByType(
            int userId,
            String type,
            OnResultListener<List<Category>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Category> result = database.categoryDao()
                        .getCategoriesByType(userId, type);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm kiếm danh mục
    public void searchCategories(
            int userId,
            String keyword,
            OnResultListener<List<Category>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Category> result = database.categoryDao()
                        .searchCategories(userId, keyword.trim());
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lấy danh mục theo mã
    public void getCategoryById(
            int categoryId,
            OnResultListener<Category> listener
    ) {
        executor.execute(() -> {
            try {
                Category result = database.categoryDao()
                        .getCategoryById(categoryId);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lấy danh mục mặc định
    public void getDefaultCategories(
            int userId,
            OnResultListener<List<Category>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Category> result = database.categoryDao()
                        .getDefaultCategories(userId);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Kiểm tra danh mục đã tồn tại
    public void checkCategory(
            int userId,
            String type,
            String name,
            OnResultListener<Boolean> listener
    ) {
        executor.execute(() -> {
            try {
                boolean exists = database.categoryDao()
                        .countCategory(userId, type, name.trim()) > 0;
                listener.onSuccess(exists);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Nhận kết quả xử lý
    public interface OnResultListener<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }

    // Đóng luồng xử lý
    public void shutdown() {
        executor.shutdown();
    }
}

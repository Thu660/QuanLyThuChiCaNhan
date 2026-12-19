
package com.example.quanlythuchicanhan.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.quanlythuchicanhan.model.Category;

import java.util.List;

@Dao
public interface CategoryDao {

    // Thêm danh mục mới
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertCategory(Category category);

    // Thêm nhiều danh mục cùng lúc
    @Insert(onConflict = OnConflictStrategy.ABORT)
    void insertCategories(List<Category> categories);

    // Cập nhật danh mục
    @Update
    void updateCategory(Category category);

    // Xóa danh mục
    @Delete
    void deleteCategory(Category category);

    // Lấy tất cả danh mục của một người dùng
    @Query("SELECT * FROM categories " +
            "WHERE userId = :userId ORDER BY name ASC")
    List<Category> getAllCategories(int userId);

    // Lấy danh mục theo loại: INCOME hoặc EXPENSE
    @Query("SELECT * FROM categories " +
            "WHERE userId = :userId AND type = :type " +
            "ORDER BY name ASC")
    List<Category> getCategoriesByType(int userId, String type);

    // Tìm danh mục theo mã
    @Query("SELECT * FROM categories WHERE id = :categoryId LIMIT 1")
    Category getCategoryById(int categoryId);

    // Tìm kiếm danh mục theo tên
    @Query("SELECT * FROM categories " +
            "WHERE userId = :userId AND name LIKE '%' || :keyword || '%' " +
            "ORDER BY name ASC")
    List<Category> searchCategories(int userId, String keyword);

    // Kiểm tra danh mục đã tồn tại hay chưa
    @Query("SELECT COUNT(*) FROM categories " +
            "WHERE userId = :userId AND type = :type AND name = :name")
    int countCategory(int userId, String type, String name);

    // Lấy danh mục mặc định
    @Query("SELECT * FROM categories " +
            "WHERE userId = :userId AND isDefault = 1")
    List<Category> getDefaultCategories(int userId);

    // Đếm số danh mục của người dùng
    @Query("SELECT COUNT(*) FROM categories WHERE userId = :userId")
    int countCategories(int userId);
}

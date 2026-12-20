
package com.example.quanlythuchicanhan.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.quanlythuchicanhan.model.User;

@Dao
public interface UserDao {

    // Thêm người dùng mới
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertUser(User user);

    // Cập nhật thông tin người dùng
    @Update
    void updateUser(User user);

    // Xóa người dùng
    @Delete
    void deleteUser(User user);

    // Tìm người dùng theo mã
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserById(int userId);

    // Tìm người dùng theo tên đăng nhập
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    // Tìm người dùng theo email
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    // Tìm người dùng theo số điện thoại
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    User getUserByPhone(String phone);

    // Kiểm tra tên đăng nhập đã tồn tại chưa
    @Query("SELECT COUNT(*) FROM users WHERE username = :username")
    int countUsername(String username);

    // Kiểm tra email đã tồn tại chưa
    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    int countEmail(String email);

    // Kiểm tra số điện thoại đã tồn tại chưa
    @Query("SELECT COUNT(*) FROM users WHERE phone = :phone")
    int countPhone(String phone);
}

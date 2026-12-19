
package com.example.quanlythuchicanhan.repository;

import android.content.Context;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    // Kết nối đến cơ sở dữ liệu
    private final AppDatabase database;

    // Tạo luồng xử lý dữ liệu nền
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Hàm khởi tạo
    public UserRepository(Context context) {
        database = DatabaseClient.getInstance(context);
    }

    // Thêm người dùng mới
    public void insertUser(
            User user,
            OnResultListener<Long> listener
    ) {
        executor.execute(() -> {
            try {
                long id = database.userDao().insertUser(user);
                listener.onSuccess(id);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Cập nhật thông tin người dùng
    public void updateUser(
            User user,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.userDao().updateUser(user);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Xóa người dùng
    public void deleteUser(
            User user,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.userDao().deleteUser(user);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm người dùng theo mã
    public void getUserById(
            int userId,
            OnResultListener<User> listener
    ) {
        executor.execute(() -> {
            try {
                User user = database.userDao().getUserById(userId);
                listener.onSuccess(user);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm người dùng theo tên đăng nhập
    public void getUserByUsername(
            String username,
            OnResultListener<User> listener
    ) {
        executor.execute(() -> {
            try {
                User user = database.userDao()
                        .getUserByUsername(username.trim());

                listener.onSuccess(user);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm người dùng theo email
    public void getUserByEmail(
            String email,
            OnResultListener<User> listener
    ) {
        executor.execute(() -> {
            try {
                User user = database.userDao()
                        .getUserByEmail(email.trim());

                listener.onSuccess(user);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm người dùng theo số điện thoại
    public void getUserByPhone(
            String phone,
            OnResultListener<User> listener
    ) {
        executor.execute(() -> {
            try {
                User user = database.userDao()
                        .getUserByPhone(phone.trim());

                listener.onSuccess(user);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Kiểm tra tên đăng nhập đã tồn tại
    public void checkUsername(
            String username,
            OnResultListener<Boolean> listener
    ) {
        executor.execute(() -> {
            try {
                boolean exists = database.userDao()
                        .countUsername(username.trim()) > 0;

                listener.onSuccess(exists);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Kiểm tra email đã tồn tại
    public void checkEmail(
            String email,
            OnResultListener<Boolean> listener
    ) {
        executor.execute(() -> {
            try {
                boolean exists = database.userDao()
                        .countEmail(email.trim()) > 0;

                listener.onSuccess(exists);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Kiểm tra số điện thoại đã tồn tại
    public void checkPhone(
            String phone,
            OnResultListener<Boolean> listener
    ) {
        executor.execute(() -> {
            try {
                boolean exists = database.userDao()
                        .countPhone(phone.trim()) > 0;

                listener.onSuccess(exists);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Interface nhận kết quả xử lý
    public interface OnResultListener<T> {

        void onSuccess(T result);

        void onError(Exception error);
    }

    // Đóng luồng xử lý
    public void shutdown() {
        executor.shutdown();
    }
}

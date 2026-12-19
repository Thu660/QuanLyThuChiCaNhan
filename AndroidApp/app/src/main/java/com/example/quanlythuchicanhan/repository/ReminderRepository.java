
package com.example.quanlythuchicanhan.repository;

import android.content.Context;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.Reminder;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReminderRepository {

    private final AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Khởi tạo Repository
    public ReminderRepository(Context context) {
        database = DatabaseClient.getInstance(context);
    }

    // Thêm nhắc nhở
    public void insertReminder(
            Reminder reminder,
            OnResultListener<Long> listener
    ) {
        executor.execute(() -> {
            try {
                long id = database.reminderDao()
                        .insertReminder(reminder);
                listener.onSuccess(id);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Cập nhật nhắc nhở
    public void updateReminder(
            Reminder reminder,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.reminderDao().updateReminder(reminder);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Xóa nhắc nhở
    public void deleteReminder(
            Reminder reminder,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.reminderDao().deleteReminder(reminder);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lấy tất cả nhắc nhở
    public void getAllReminders(
            int userId,
            OnResultListener<List<Reminder>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Reminder> result =
                        database.reminderDao().getAllReminders(userId);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lấy nhắc nhở đang bật
    public void getActiveReminders(
            int userId,
            OnResultListener<List<Reminder>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Reminder> result =
                        database.reminderDao().getActiveReminders(userId);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm kiếm nhắc nhở
    public void searchReminders(
            int userId,
            String keyword,
            OnResultListener<List<Reminder>> listener
    ) {
        executor.execute(() -> {
            try {
                List<Reminder> result =
                        database.reminderDao()
                                .searchReminders(userId, keyword.trim());
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Bật hoặc tắt nhắc nhở
    public void updateReminderStatus(
            int reminderId,
            int userId,
            boolean active,
            OnResultListener<Void> listener
    ) {
        executor.execute(() -> {
            try {
                database.reminderDao().updateReminderStatus(
                        reminderId, userId, active
                );
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Giao diện nhận kết quả
    public interface OnResultListener<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }

    // Đóng luồng xử lý
    public void shutdown() {
        executor.shutdown();
    }
}

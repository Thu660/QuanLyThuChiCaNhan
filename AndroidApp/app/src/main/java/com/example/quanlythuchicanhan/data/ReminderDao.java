
package com.example.quanlythuchicanhan.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.quanlythuchicanhan.model.Reminder;

import java.util.List;

@Dao
public interface ReminderDao {

    // Thêm nhắc nhở
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertReminder(Reminder reminder);

    // Cập nhật nhắc nhở
    @Update
    void updateReminder(Reminder reminder);

    // Xóa nhắc nhở
    @Delete
    void deleteReminder(Reminder reminder);

    // Lấy tất cả nhắc nhở của người dùng
    @Query("SELECT * FROM reminders " +
            "WHERE userId = :userId " +
            "ORDER BY remindTime ASC")
    List<Reminder> getAllReminders(int userId);

    // Lấy nhắc nhở theo mã
    @Query("SELECT * FROM reminders " +
            "WHERE id = :reminderId AND userId = :userId LIMIT 1")
    Reminder getReminderById(int reminderId, int userId);

    // Lấy các nhắc nhở đang bật
    @Query("SELECT * FROM reminders " +
            "WHERE userId = :userId AND isActive = 1 " +
            "ORDER BY remindTime ASC")
    List<Reminder> getActiveReminders(int userId);

    // Lấy các nhắc nhở đã tắt
    @Query("SELECT * FROM reminders " +
            "WHERE userId = :userId AND isActive = 0")
    List<Reminder> getInactiveReminders(int userId);

    // Tìm kiếm nhắc nhở theo tiêu đề
    @Query("SELECT * FROM reminders " +
            "WHERE userId = :userId " +
            "AND title LIKE '%' || :keyword || '%'")
    List<Reminder> searchReminders(int userId, String keyword);

    // Bật hoặc tắt nhắc nhở
    @Query("UPDATE reminders SET isActive = :active " +
            "WHERE id = :reminderId AND userId = :userId")
    void updateReminderStatus(
            int reminderId,
            int userId,
            boolean active
    );

    // Đếm số nhắc nhở
    @Query("SELECT COUNT(*) FROM reminders WHERE userId = :userId")
    int countReminders(int userId);
}


package com.example.quanlythuchicanhan.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "reminders",
        foreignKeys = {
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "id",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("userId")
        }
)
public class Reminder {

    // Mã nhắc nhở
    @PrimaryKey(autoGenerate = true)
    private int id;

    // Mã người dùng sở hữu nhắc nhở
    private int userId;

    // Tiêu đề nhắc nhở
    @NonNull
    private String title;

    // Nội dung chi tiết
    private String message;

    // Thời gian nhắc: yyyy-MM-dd HH:mm
    @NonNull
    private String remindTime;

    // Kiểu lặp: NONE, DAILY, WEEKLY, MONTHLY
    @NonNull
    private String repeatType;

    // Trạng thái: true = đang bật, false = đã tắt
    private boolean isActive;

    // Hàm khởi tạo
    public Reminder(
            int userId,
            @NonNull String title,
            String message,
            @NonNull String remindTime,
            @NonNull String repeatType
    ) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.remindTime = remindTime;
        this.repeatType = repeatType;
        this.isActive = true;
    }

    // Lấy mã nhắc nhở
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Lấy mã người dùng
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Lấy tiêu đề
    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    // Lấy nội dung
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Lấy thời gian nhắc
    @NonNull
    public String getRemindTime() {
        return remindTime;
    }

    public void setRemindTime(@NonNull String remindTime) {
        this.remindTime = remindTime;
    }

    // Lấy kiểu lặp
    @NonNull
    public String getRepeatType() {
        return repeatType;
    }

    public void setRepeatType(@NonNull String repeatType) {
        this.repeatType = repeatType;
    }

    // Kiểm tra trạng thái
    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}


package com.example.quanlythuchicanhan.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.quanlythuchicanhan.model.User;
import com.example.quanlythuchicanhan.model.Category;
import com.example.quanlythuchicanhan.model.Transaction;
import com.example.quanlythuchicanhan.model.Reminder;

@Database(
        entities = {
                User.class,
                Category.class,
                Transaction.class,
                Reminder.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // Truy cập bảng người dùng
    public abstract UserDao userDao();

    // Truy cập bảng danh mục
    public abstract CategoryDao categoryDao();

    // Truy cập bảng giao dịch
    public abstract TransactionDao transactionDao();

    // Truy cập bảng nhắc nhở
    public abstract ReminderDao reminderDao();
}

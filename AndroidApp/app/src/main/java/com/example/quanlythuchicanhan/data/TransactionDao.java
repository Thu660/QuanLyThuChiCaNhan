
package com.example.quanlythuchicanhan.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.quanlythuchicanhan.model.Transaction;

import java.util.List;

@Dao
public interface TransactionDao {

    // Thêm giao dịch mới
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertTransaction(Transaction transaction);

    // Cập nhật giao dịch
    @Update
    void updateTransaction(Transaction transaction);

    // Xóa giao dịch
    @Delete
    void deleteTransaction(Transaction transaction);

    // Lấy tất cả giao dịch của người dùng
    @Query("SELECT * FROM transactions " +
            "WHERE userId = :userId " +
            "ORDER BY transDate DESC, id DESC")
    List<Transaction> getAllTransactions(int userId);

    // Lấy giao dịch theo mã
    @Query("SELECT * FROM transactions " +
            "WHERE id = :transactionId AND userId = :userId LIMIT 1")
    Transaction getTransactionById(int transactionId, int userId);

    // Lọc giao dịch theo loại INCOME hoặc EXPENSE
    @Query("SELECT * FROM transactions " +
            "WHERE userId = :userId AND type = :type " +
            "ORDER BY transDate DESC, id DESC")
    List<Transaction> getTransactionsByType(int userId, String type);

    // Lọc giao dịch theo khoảng thời gian
    @Query("SELECT * FROM transactions " +
            "WHERE userId = :userId " +
            "AND transDate BETWEEN :startDate AND :endDate " +
            "ORDER BY transDate DESC, id DESC")
    List<Transaction> getTransactionsByDate(
            int userId,
            String startDate,
            String endDate
    );

    // Lọc giao dịch theo loại và khoảng thời gian
    @Query("SELECT * FROM transactions " +
            "WHERE userId = :userId " +
            "AND type = :type " +
            "AND transDate BETWEEN :startDate AND :endDate " +
            "ORDER BY transDate DESC, id DESC")
    List<Transaction> getTransactionsByTypeAndDate(
            int userId,
            String type,
            String startDate,
            String endDate
    );

    // Tìm kiếm giao dịch theo ghi chú hoặc tên danh mục
    @Query("SELECT transactions.* FROM transactions " +
            "LEFT JOIN categories " +
            "ON transactions.categoryId = categories.id " +
            "WHERE transactions.userId = :userId " +
            "AND (transactions.note LIKE '%' || :keyword || '%' " +
            "OR categories.name LIKE '%' || :keyword || '%') " +
            "ORDER BY transactions.transDate DESC")
    List<Transaction> searchTransactions(int userId, String keyword);

    // Tính tổng tiền thu
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE userId = :userId AND type = 'INCOME'")
    long getTotalIncome(int userId);

    // Tính tổng tiền chi
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE userId = :userId AND type = 'EXPENSE'")
    long getTotalExpense(int userId);

    // Tính tổng thu trong khoảng thời gian
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE userId = :userId AND type = 'INCOME' " +
            "AND transDate BETWEEN :startDate AND :endDate")
    long getIncomeByDate(
            int userId,
            String startDate,
            String endDate
    );

    // Tính tổng chi trong khoảng thời gian
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE userId = :userId AND type = 'EXPENSE' " +
            "AND transDate BETWEEN :startDate AND :endDate")
    long getExpenseByDate(
            int userId,
            String startDate,
            String endDate
    );

    // Đếm số giao dịch của người dùng
    @Query("SELECT COUNT(*) FROM transactions WHERE userId = :userId")
    int countTransactions(int userId);
}

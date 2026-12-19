
package com.example.quanlythuchicanhan.repository;

import android.content.Context;

import com.example.quanlythuchicanhan.data.AppDatabase;
import com.example.quanlythuchicanhan.data.DatabaseClient;
import com.example.quanlythuchicanhan.model.Transaction;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionRepository {

    private final AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public TransactionRepository(Context context) {
        database = DatabaseClient.getInstance(context);
    }

    // Thêm giao dịch
    public void insert(Transaction transaction,
                       OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                long id = database.transactionDao()
                        .insertTransaction(transaction);
                listener.onSuccess(id);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Cập nhật giao dịch
    public void update(Transaction transaction,
                       OnResultListener<Void> listener) {
        executor.execute(() -> {
            try {
                database.transactionDao()
                        .updateTransaction(transaction);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Xóa giao dịch
    public void delete(Transaction transaction,
                       OnResultListener<Void> listener) {
        executor.execute(() -> {
            try {
                database.transactionDao()
                        .deleteTransaction(transaction);
                listener.onSuccess(null);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Lấy danh sách giao dịch
    public void getAll(int userId,
                       OnResultListener<List<Transaction>> listener) {
        executor.execute(() -> {
            try {
                List<Transaction> result =
                        database.transactionDao()
                                .getAllTransactions(userId);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Tìm kiếm giao dịch
    public void search(int userId, String keyword,
                       OnResultListener<List<Transaction>> listener) {
        executor.execute(() -> {
            try {
                List<Transaction> result =
                        database.transactionDao()
                                .searchTransactions(userId, keyword);
                listener.onSuccess(result);
            } catch (Exception e) {
                listener.onError(e);
            }
        });
    }

    // Giao diện nhận kết quả xử lý
    public interface OnResultListener<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }

    // Giải phóng luồng khi không còn sử dụng
    public void shutdown() {
        executor.shutdown();
    }
}

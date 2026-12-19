
package com.example.quanlythuchicanhan.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "transactions",
        foreignKeys = {
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "id",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Category.class,
                        parentColumns = "id",
                        childColumns = "categoryId",
                        onDelete = ForeignKey.RESTRICT
                )
        },
        indices = {
                @Index("userId"),
                @Index("categoryId"),
                @Index(value = {"userId", "transDate"})
        }
)
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;

    private int categoryId;

    @NonNull
    private String type;

    private long amount;

    @NonNull
    private String transDate;

    private String note;

    @NonNull
    private String createdAt;

    public Transaction(
            int userId,
            int categoryId,
            @NonNull String type,
            long amount,
            @NonNull String transDate,
            String note,
            @NonNull String createdAt
    ) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.type = type;
        this.amount = amount;
        this.transDate = transDate;
        this.note = note;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    @NonNull
    public String getType() {
        return type;
    }

    public void setType(@NonNull String type) {
        this.type = type;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    @NonNull
    public String getTransDate() {
        return transDate;
    }

    public void setTransDate(@NonNull String transDate) {
        this.transDate = transDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @NonNull
    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(@NonNull String createdAt) {
        this.createdAt = createdAt;
    }
}

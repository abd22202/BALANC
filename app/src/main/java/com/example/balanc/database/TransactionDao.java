package com.example.balanc.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.balanc.database.Transaction;
import java.util.Date;
import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();


    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByDateRange(Date startDate, Date endDate);

    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByType(String type);

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'income' AND date BETWEEN :startDate AND :endDate")
    double getTotalIncome(Date startDate, Date endDate);

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'expense' AND date BETWEEN :startDate AND :endDate")
    double getTotalExpense(Date startDate, Date endDate);

    @Query("DELETE FROM transactions")
    void deleteAllTransactions();

    @Query("SELECT * FROM transactions WHERE id = :id")
    LiveData<Transaction> getTransactionById(int id);

    @Query("SELECT * FROM transactions WHERE " +
            "(:startDate IS NULL OR date >= :startDate) AND " +
            "(:endDate IS NULL OR date <= :endDate) AND " +
            "(:type IS NULL OR type = :type) AND " +
            "(:categoryId IS NULL OR categoryId = :categoryId) " +
            "ORDER BY date DESC")
    LiveData<List<Transaction>> filterTransactions(Date startDate, Date endDate, String type, Integer categoryId);
}
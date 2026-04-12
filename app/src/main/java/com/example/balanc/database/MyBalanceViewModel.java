package com.example.balanc.database;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.balanc.database.MyBalanceRepository;
import com.example.balanc.database.Budget;
import com.example.balanc.database.Category;
import com.example.balanc.database.Setting;
import com.example.balanc.database.Transaction;

import java.util.Date;
import java.util.List;

public class MyBalanceViewModel extends AndroidViewModel {

    private MyBalanceRepository repository;

    public MyBalanceViewModel(@NonNull Application application) {
        super(application);
        repository = new MyBalanceRepository(application);
    }

    // ==================== Transaction ====================
    public void insertTransaction(Transaction transaction) {
        repository.insertTransaction(transaction);
    }

    public void updateTransaction(Transaction transaction) {
        repository.updateTransaction(transaction);
    }

    public void deleteTransaction(Transaction transaction) {
        repository.deleteTransaction(transaction);
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return repository.getAllTransactions();
    }

    public LiveData<List<Transaction>> getTransactionsByDateRange(Date start, Date end) {
        return repository.getTransactionsByDateRange(start, end);
    }

    public LiveData<List<Transaction>> filterTransactions(Date start, Date end, String type, Integer categoryId) {
        return repository.filterTransactions(start, end, type, categoryId);
    }

    public double getTotalIncome(Date start, Date end) {
        return repository.getTotalIncome(start, end);
    }

    public double getTotalExpense(Date start, Date end) {
        return repository.getTotalExpense(start, end);
    }

    // ==================== Category ====================
    public void insertCategory(Category category) {
        repository.insertCategory(category);
    }

    public void updateCategory(Category category) {
        repository.updateCategory(category);
    }

    public void deleteCategory(Category category) {
        repository.deleteCategory(category);
    }

    public LiveData<List<Category>> getAllCategories() {
        return repository.getAllCategories();
    }

    public LiveData<Category> getCategoryById(int id) {
        return repository.getCategoryById(id);
    }

    public boolean isCategoryNameExists(String name) {
        return repository.isCategoryNameExists(name);
    }

    // ==================== Budget ====================
    public void insertBudget(Budget budget) {
        repository.insertBudget(budget);
    }

    public void updateBudget(Budget budget) {
        repository.updateBudget(budget);
    }

    public void deleteBudget(Budget budget) {
        repository.deleteBudget(budget);
    }

    public LiveData<List<Budget>> getBudgetsForMonth(int month, int year) {
        return repository.getBudgetsForMonth(month, year);
    }

    public LiveData<Budget> getBudgetForCategory(int month, int year, int categoryId) {
        return repository.getBudgetForCategory(month, year, categoryId);
    }

    // ==================== Setting ====================
    public void insertSetting(Setting setting) {
        repository.insertSetting(setting);
    }

    public void updateSetting(Setting setting) {
        repository.updateSetting(setting);
    }

    public void deleteSetting(Setting setting) {
        repository.deleteSetting(setting);
    }

    public LiveData<List<Setting>> getAllSettings() {
        return repository.getAllSettings();
    }

    public LiveData<Setting> getSetting(String key) {
        return repository.getSetting(key);
    }

    public LiveData<Transaction> getTransactionById(int id) {
        return repository.getTransactionById(id);
    }


    public void deleteSettingByKey(String key) {
        repository.deleteSettingByKey(key);
    }

    public void insertOrUpdateBudget(Budget budget) {
        repository.insertOrUpdateBudget(budget);
    }

    public void deleteAllData() {
        new Thread(() -> {
            repository.deleteAllTransactions();
            repository.deleteAllCategories();
            repository.deleteAllBudgets();
        }).start();
    }
}
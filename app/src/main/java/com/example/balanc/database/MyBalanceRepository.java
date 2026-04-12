package com.example.balanc.database;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyBalanceRepository {

    private TransactionDao transactionDao;
    private CategoryDao categoryDao;
    private BudgetDao budgetDao;
    private SettingDao settingDao;

    private ExecutorService executorService;
    private Handler mainHandler;

    public MyBalanceRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        transactionDao = db.transactionDao();
        categoryDao = db.categoryDao();
        budgetDao = db.budgetDao();
        settingDao = db.settingDao();

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }


    public void insertTransaction(Transaction transaction) {
        executorService.execute(() -> transactionDao.insert(transaction));
    }

    public void updateTransaction(Transaction transaction) {
        executorService.execute(() -> transactionDao.update(transaction));
    }

    public void deleteTransaction(Transaction transaction) {
        executorService.execute(() -> transactionDao.delete(transaction));
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public LiveData<List<Transaction>> getTransactionsByDateRange(Date start, Date end) {
        return transactionDao.getTransactionsByDateRange(start, end);
    }

    public LiveData<List<Transaction>> filterTransactions(Date start, Date end, String type, Integer categoryId) {
        return transactionDao.filterTransactions(start, end, type, categoryId);
    }

    public double getTotalIncome(Date start, Date end) {
        return transactionDao.getTotalIncome(start, end);
    }

    public double getTotalExpense(Date start, Date end) {
        return transactionDao.getTotalExpense(start, end);
    }

    // Category
    public void insertCategory(Category category) {
        executorService.execute(() -> categoryDao.insert(category));
    }

    public void updateCategory(Category category) {
        executorService.execute(() -> categoryDao.update(category));
    }

    public void deleteCategory(Category category) {
        executorService.execute(() -> categoryDao.delete(category));
    }

    public LiveData<List<Category>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public LiveData<Category> getCategoryById(int id) {
        return categoryDao.getCategoryById(id);
    }

    public boolean isCategoryNameExists(String name) {
        return categoryDao.getCategoryCountByName(name) > 0;
    }

    // Budget
    public void insertBudget(Budget budget) {
        executorService.execute(() -> budgetDao.insert(budget));
    }

    public void updateBudget(Budget budget) {
        executorService.execute(() -> budgetDao.update(budget));
    }

    public void deleteBudget(Budget budget) {
        executorService.execute(() -> budgetDao.delete(budget));
    }

    public LiveData<List<Budget>> getBudgetsForMonth(int month, int year) {
        return budgetDao.getBudgetsForMonth(month, year);
    }

    public LiveData<Budget> getBudgetForCategory(int month, int year, int categoryId) {
        return budgetDao.getBudgetForCategory(month, year, categoryId);
    }

    // Setting
    public void insertSetting(Setting setting) {
        executorService.execute(() -> settingDao.insert(setting));
    }

    public void updateSetting(Setting setting) {
        executorService.execute(() -> settingDao.update(setting));
    }

    public void deleteSetting(Setting setting) {
        executorService.execute(() -> settingDao.delete(setting));
    }

    public LiveData<List<Setting>> getAllSettings() {
        return settingDao.getAllSettings();
    }

    public LiveData<Setting> getSetting(String key) {
        return settingDao.getSettingByKey(key);
    }

    public LiveData<Transaction> getTransactionById(int id) {
        return transactionDao.getTransactionById(id);
    }

    public void deleteSettingByKey(String key) {
        executorService.execute(() -> settingDao.deleteByKey(key));
    }


    public void insertOrUpdateBudget(Budget budget) {
        executorService.execute(() -> {
            Budget existing = budgetDao.getBudgetForCategorySync(
                    budget.getMonth(),
                    budget.getYear(),
                    budget.getCategoryId()
            );
            if (existing != null) {
                budget.setId(existing.getId());
                budgetDao.update(budget);
            } else {
                budgetDao.insert(budget);
            }
        });
    }

    public void deleteAllTransactions() {
        new Thread(() -> transactionDao.deleteAllTransactions()).start();
    }

    public void deleteAllCategories() {
        new Thread(() -> categoryDao.deleteAllCategories()).start();
    }

    public void deleteAllBudgets() {
        new Thread(() -> budgetDao.deleteAllBudgets()).start();
    }
}
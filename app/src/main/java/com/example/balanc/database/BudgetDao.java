package com.example.balanc.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.balanc.database.Budget;
import java.util.List;

@Dao
public interface BudgetDao {

    @Insert
    void insert(Budget budget);

    @Update
    void update(Budget budget);

    @Delete
    void delete(Budget budget);

    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year")
    LiveData<List<Budget>> getBudgetsForMonth(int month, int year);


    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year AND categoryId = :categoryId")
    Budget getBudgetForCategorySync(int month, int year, int categoryId);

    @Query("DELETE FROM budgets")
    void deleteAllBudgets();


    @Query("SELECT * FROM budgets WHERE month = :month AND year = :year AND categoryId = :categoryId")
    LiveData<Budget> getBudgetForCategory(int month, int year, int categoryId);
}
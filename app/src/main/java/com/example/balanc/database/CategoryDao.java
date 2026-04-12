package com.example.balanc.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.balanc.database.Category;
import java.util.List;

@Dao
public interface CategoryDao {

    @Insert
    void insert(Category category);

    @Update
    void update(Category category);

    @Delete
    void delete(Category category);

    @Query("SELECT * FROM categories ORDER BY name ASC")
    LiveData<List<Category>> getAllCategories();

    @Query("SELECT * FROM categories WHERE id = :id")
    LiveData<Category> getCategoryById(int id);

    @Query("SELECT COUNT(*) FROM categories WHERE name = :name")
    int getCategoryCountByName(String name);

    @Query("SELECT COUNT(*) FROM categories")
    int getCategoryCount();

    @Query("DELETE FROM categories")
    void deleteAllCategories();
}
package com.example.balanc.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.example.balanc.database.Setting;
import java.util.List;

@Dao
public interface SettingDao {

    @Insert
    void insert(Setting setting);

    @Update
    void update(Setting setting);

    @Delete
    void delete(Setting setting);

    @Query("SELECT * FROM settings")
    LiveData<List<Setting>> getAllSettings();

    @Query("SELECT * FROM settings WHERE key = :key")
    LiveData<Setting> getSettingByKey(String key);

    @Query("DELETE FROM settings WHERE key = :key")
    void deleteByKey(String key);
}
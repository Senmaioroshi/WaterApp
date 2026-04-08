package com.example.waterapp;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WaterIntakeDao {
    @Insert
    void insert(WaterIntake intake);

    @Delete
    void delete(WaterIntake intake);

    @Query("SELECT * FROM water_intake ORDER BY timestamp DESC")
    LiveData<List<WaterIntake>> getAllIntakes();

    @Query("SELECT * FROM water_intake WHERE timestamp >= :startOfDay ORDER BY timestamp DESC")
    LiveData<List<WaterIntake>> getIntakesForDay(long startOfDay);
}
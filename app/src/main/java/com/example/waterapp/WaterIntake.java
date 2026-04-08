package com.example.waterapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "water_intake")
public class WaterIntake {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public int amountMl;
    public long timestamp;

    public WaterIntake(int amountMl, long timestamp) {
        this.amountMl = amountMl;
        this.timestamp = timestamp;
    }
}
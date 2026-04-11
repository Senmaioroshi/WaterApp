package com.example.waterapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private AppDatabase db;
    private WaterAdapter adapter;
    private TextView tvEmpty;
    private final Executor executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = AppDatabase.getDatabase(this);
        tvEmpty = findViewById(R.id.tv_empty_history);

        RecyclerView rvHistory = findViewById(R.id.rv_history_full);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WaterAdapter();
        
        adapter.setOnDeleteClickListener(intake -> {
            executor.execute(() -> {
                db.waterIntakeDao().delete(intake);
            });
        });
        
        rvHistory.setAdapter(adapter);

        db.waterIntakeDao().getAllIntakes().observe(this, intakes -> {
            if (intakes != null) {
                adapter.setIntakes(intakes);
                tvEmpty.setVisibility(intakes.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        BottomNavigationView nav = findViewById(R.id.bottom_navigation_history);
        nav.setSelectedItemId(R.id.nav_history);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_main) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            }
            return id == R.id.nav_history;
        });
    }
}
package com.example.waterapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.Calendar;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private WaterAdapter adapter;
    private TextView tvGoalDisplay, tvPercent, tvEmpty;
    private LinearProgressIndicator progressIndicator;
    private SharedPreferences prefs;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    private int currentDayTotal = 0;
    private int dailyGoal = 2000;
    private static final String WORK_TAG = "water_reminders";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);
        prefs = getSharedPreferences("WaterPrefs", MODE_PRIVATE);
        dailyGoal = prefs.getInt("daily_goal", 2000);

        tvGoalDisplay = findViewById(R.id.tv_goal_display);
        tvPercent = findViewById(R.id.tv_percent);
        tvEmpty = findViewById(R.id.tv_empty_main);
        progressIndicator = findViewById(R.id.progress_indicator);
        
        setupQuickAddCards();

        RecyclerView rvHistory = findViewById(R.id.rv_history);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WaterAdapter();
        adapter.setShowDate(false);
        
        adapter.setOnDeleteClickListener(intake -> {
            executor.execute(() -> db.waterIntakeDao().delete(intake));
        });
        
        rvHistory.setAdapter(adapter);

        long startOfDay = getStartOfDay();
        db.waterIntakeDao().getIntakesForDay(startOfDay).observe(this, intakes -> {
            if (intakes != null) {
                adapter.setIntakes(intakes);
                calculateCurrentTotal(intakes);
                tvEmpty.setVisibility(intakes.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        findViewById(R.id.btn_calc_goal).setOnClickListener(v -> showCalculateGoalDialog());

        SwitchMaterial switchReminders = findViewById(R.id.switch_reminders_main);
        switchReminders.setChecked(prefs.getBoolean("reminders_enabled", false));
        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("reminders_enabled", isChecked).apply();
            if (isChecked) scheduleReminders();
            else cancelReminders();
        });

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_main);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistoryActivity.class));
                return true;
            }
            return id == R.id.nav_main;
        });
    }

    private void setupQuickAddCards() {
        setupCard(R.id.card_125_inc, "💧", "125 мл", 125);
        setupCard(R.id.card_250_inc, "🌸", "250 мл", 250);
        setupCard(R.id.card_500_inc, "✨", "500 мл", 500);
        
        View customCard = findViewById(R.id.card_custom_inc);
        ((TextView) customCard.findViewById(R.id.tv_card_icon)).setText("➕");
        ((TextView) customCard.findViewById(R.id.tv_card_amount)).setText("Свой");
        customCard.findViewById(R.id.card_container).setOnClickListener(v -> showCustomWaterDialog());
    }

    private void setupCard(int resId, String icon, String label, int amount) {
        View card = findViewById(resId);
        ((TextView) card.findViewById(R.id.tv_card_icon)).setText(icon);
        ((TextView) card.findViewById(R.id.tv_card_amount)).setText(label);
        card.findViewById(R.id.card_container).setOnClickListener(v -> addWater(amount));
    }

    private void calculateCurrentTotal(java.util.List<WaterIntake> intakes) {
        currentDayTotal = 0;
        for (WaterIntake intake : intakes) {
            currentDayTotal += intake.amountMl;
        }
        updateGoalUI();
    }

    private void updateGoalUI() {
        tvGoalDisplay.setText(currentDayTotal + " / " + dailyGoal + " мл");
        int progress = (int) ((currentDayTotal * 100.0) / dailyGoal);
        tvPercent.setText(progress + "%");
        progressIndicator.setProgress(Math.min(progress, 100), true);
    }

    private void addWater(int amount) {
        executor.execute(() -> {
            db.waterIntakeDao().insert(new WaterIntake(amount, System.currentTimeMillis()));
        });
    }

    private void showCustomWaterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_custom_water, null);
        EditText etAmount = view.findViewById(R.id.et_custom_amount);
        
        builder.setView(view)
            .setPositiveButton("Добавить", (dialog, which) -> {
                String val = etAmount.getText().toString();
                if (!val.isEmpty()) addWater(Integer.parseInt(val));
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private long getStartOfDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private void scheduleReminders() {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                WaterReminderWorker.class, 2, TimeUnit.HOURS)
                .addTag(WORK_TAG)
                .build();
        WorkManager.getInstance(this).enqueue(request);
    }

    private void cancelReminders() {
        WorkManager.getInstance(this).cancelAllWorkByTag(WORK_TAG);
    }

    private void showCalculateGoalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_calculate_goal, null);
        EditText etWeight = view.findViewById(R.id.et_weight);
        RadioButton rbMale = view.findViewById(R.id.rb_male);
        Spinner spinnerActivity = view.findViewById(R.id.spinner_activity);

        builder.setView(view)
            .setPositiveButton("Рассчитать", (dialog, which) -> {
                String weightStr = etWeight.getText().toString();
                if (weightStr.isEmpty()) return;
                float weight = Float.parseFloat(weightStr);
                int base = rbMale.isChecked() ? (int)(weight * 35) : (int)(weight * 31);
                dailyGoal = base + (spinnerActivity.getSelectedItemPosition() * 300);
                prefs.edit().putInt("daily_goal", dailyGoal).apply();
                updateGoalUI();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }
}
package com.example.studyplannerapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    FloatingActionButton addTaskBtn;
    Button examPlannerBtn;
    RecyclerView taskRecyclerView;
    ProgressBar progressBar;
    TextView progressText, suggestionText, coinText;

    DatabaseHelper db;
    List<Task> taskList;
    TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        addTaskBtn = findViewById(R.id.addTaskBtn);
        examPlannerBtn = findViewById(R.id.examPlannerBtn);
        taskRecyclerView = findViewById(R.id.taskRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        progressText = findViewById(R.id.progressText);
        suggestionText = findViewById(R.id.suggestionText);
        coinText = findViewById(R.id.coinText);

        db = new DatabaseHelper(this);
        taskList = new ArrayList<>();

        adapter = new TaskAdapter(taskList, this);
        taskRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        taskRecyclerView.setAdapter(adapter);

        loadTasks();
        updateProgress();
        updateSuggestion();
        updateCoins();

        if (taskList.isEmpty()) {
            suggestionText.setText("No tasks yet. Add one to get started 🚀");
        }

        addTaskBtn.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddTaskActivity.class));
        });

        examPlannerBtn.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ExamPlannerActivity.class));
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        taskList.clear();
        loadTasks();
        adapter.notifyDataSetChanged();
        updateProgress();
        updateSuggestion();
        updateCoins();
    }

    private void loadTasks() {
        Cursor cursor = db.getAllTasks();

        if (cursor.moveToFirst()) {
            do {
                taskList.add(new Task(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getInt(5)
                ));
            } while (cursor.moveToNext());
        }
    }

    private void updateProgress() {
        int total = taskList.size();
        int completed = 0;

        for (Task t : taskList) {
            if (t.getStatus() == 1) completed++;
        }

        int percent = (total == 0) ? 0 : (completed * 100 / total);

        progressBar.setProgress(percent);
        progressText.setText("Progress: " + percent + "%");
    }

    private void updateSuggestion() {
        int total = taskList.size();
        int completed = 0;
        int high = 0;

        for (Task t : taskList) {
            if (t.getStatus() == 1) completed++;
            else if (t.getPriority().equals("High")) high++;
        }

        if (total == 0) {
            suggestionText.setText("Add tasks to get started!");
        } else if (completed == total) {
            suggestionText.setText("All tasks done 🎉");
        } else if (high > 2) {
            suggestionText.setText("Focus on high priority tasks!");
        } else {
            suggestionText.setText("Keep going 💪");
        }
    }

    private void updateCoins() {
        SharedPreferences prefs = getSharedPreferences("coins", MODE_PRIVATE);
        int coins = prefs.getInt("coins", 0);
        coinText.setText("Coins: " + coins);
    }
}
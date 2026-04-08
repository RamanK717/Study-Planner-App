package com.example.studyplannerapp;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    EditText subjectInput, taskInput, timeInput;
    Spinner prioritySpinner;
    Button saveTaskBtn;

    DatabaseHelper db;

    String[] priorities = {"High", "Medium", "Low"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        subjectInput = findViewById(R.id.subjectInput);
        taskInput = findViewById(R.id.taskInput);
        timeInput = findViewById(R.id.timeInput);
        prioritySpinner = findViewById(R.id.prioritySpinner);
        saveTaskBtn = findViewById(R.id.saveTaskBtn);

        db = new DatabaseHelper(this);

        // 🔥 TIME PICKER (Modern Clock UI)
        timeInput.setFocusable(false);
        timeInput.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePicker = new TimePickerDialog(
                    AddTaskActivity.this,
                    (view, selectedHour, selectedMinute) -> {
                        String time = String.format("%02d:%02d", selectedHour, selectedMinute);
                        timeInput.setText(time);
                    },
                    hour,
                    minute,
                    true
            );

            timePicker.show();
        });

        // Spinner setup
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                priorities
        );
        prioritySpinner.setAdapter(adapter);

        // Save Task
        saveTaskBtn.setOnClickListener(v -> {

            String subject = subjectInput.getText().toString().trim();
            String task = taskInput.getText().toString().trim();
            String time = timeInput.getText().toString().trim();
            String priority = prioritySpinner.getSelectedItem().toString();

            if (subject.isEmpty() || task.isEmpty() || time.isEmpty()) {
                Toast.makeText(AddTaskActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean inserted = db.insertTask(subject, task, priority, time);

            if (inserted) {
                Toast.makeText(AddTaskActivity.this, "Task Added", Toast.LENGTH_SHORT).show();

                subjectInput.setText("");
                taskInput.setText("");
                timeInput.setText("");

                subjectInput.requestFocus();
            } else {
                Toast.makeText(AddTaskActivity.this, "Error adding task", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
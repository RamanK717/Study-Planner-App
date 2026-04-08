package com.example.studyplannerapp;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ExamPlannerActivity extends AppCompatActivity {

    EditText subjectInput, dateInput;
    Button addExamBtn;
    TextView examListText, suggestionText, timetableText;

    Calendar selectedDate = Calendar.getInstance();

    List<String> subjects = new ArrayList<>();
    List<Long> dates = new ArrayList<>();

    SharedPreferences prefs;

    int editIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_planner);

        subjectInput = findViewById(R.id.subjectInput);
        dateInput = findViewById(R.id.dateInput);
        addExamBtn = findViewById(R.id.addExamBtn);
        examListText = findViewById(R.id.examListText);
        suggestionText = findViewById(R.id.suggestionText);
        timetableText = findViewById(R.id.timetableText);

        prefs = getSharedPreferences("exam_data", MODE_PRIVATE);

        loadData();

        // 📅 Date Picker
        dateInput.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();

            new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        selectedDate.set(year, month, day);
                        dateInput.setText(day + "/" + (month + 1) + "/" + year);
                    },
                    today.get(Calendar.YEAR),
                    today.get(Calendar.MONTH),
                    today.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // ➕ Add / Edit Exam
        addExamBtn.setOnClickListener(v -> {

            String subject = subjectInput.getText().toString().trim();

            if (subject.isEmpty() || dateInput.getText().toString().isEmpty()) {
                return;
            }

            if (editIndex == -1) {
                subjects.add(subject);
                dates.add(selectedDate.getTimeInMillis());
            } else {
                subjects.set(editIndex, subject);
                dates.set(editIndex, selectedDate.getTimeInMillis());
                editIndex = -1;
            }

            saveData();
            refreshUI();

            subjectInput.setText("");
            dateInput.setText("");
        });

        // Long press for Edit/Delete
        examListText.setOnLongClickListener(v -> {

            if (subjects.isEmpty()) return true;

            String[] items = subjects.toArray(new String[0]);

            new AlertDialog.Builder(this)
                    .setTitle("Select Exam")
                    .setItems(items, (dialog, which) -> showOptions(which))
                    .show();

            return true;
        });

        refreshUI();
    }

    private void showOptions(int index) {
        String[] options = {"Edit", "Delete"};

        new AlertDialog.Builder(this)
                .setTitle("Choose Action")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        subjectInput.setText(subjects.get(index));
                        editIndex = index;
                    } else {
                        subjects.remove(index);
                        dates.remove(index);
                        saveData();
                        refreshUI();
                    }
                })
                .show();
    }

    private void refreshUI() {
        updateExamList();
        updateSuggestion();
        generateTimetable();
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();

        StringBuilder subjectStr = new StringBuilder();
        StringBuilder dateStr = new StringBuilder();

        for (String s : subjects) subjectStr.append(s).append(";");
        for (Long d : dates) dateStr.append(d).append(";");

        editor.putString("subjects", subjectStr.toString());
        editor.putString("dates", dateStr.toString());

        editor.apply();
    }

    private void loadData() {

        String subjectStr = prefs.getString("subjects", "");
        String dateStr = prefs.getString("dates", "");

        if (!subjectStr.isEmpty()) {
            for (String s : subjectStr.split(";")) {
                if (!s.isEmpty()) subjects.add(s);
            }
        }

        if (!dateStr.isEmpty()) {
            for (String d : dateStr.split(";")) {
                if (!d.isEmpty()) dates.add(Long.parseLong(d));
            }
        }
    }

    private void updateExamList() {

        StringBuilder list = new StringBuilder();

        for (int i = 0; i < subjects.size(); i++) {

            long diff = dates.get(i) - System.currentTimeMillis();
            long days = diff / (1000 * 60 * 60 * 24);

            list.append(i + 1).append(". ")
                    .append(subjects.get(i))
                    .append(" - ")
                    .append(days)
                    .append(" days left\n");
        }

        examListText.setText(list.toString());
    }

    private void updateSuggestion() {

        if (subjects.isEmpty()) {
            suggestionText.setText("Add exams to get suggestions");
            return;
        }

        int nearestIndex = 0;
        long minDays = Long.MAX_VALUE;

        for (int i = 0; i < dates.size(); i++) {
            long diff = dates.get(i) - System.currentTimeMillis();
            long days = diff / (1000 * 60 * 60 * 24);

            if (days >= 0 && days < minDays) {
                minDays = days;
                nearestIndex = i;
            }
        }

        String subject = subjects.get(nearestIndex);

        suggestionText.setText("Focus next: " + subject);
    }

    // 📅 TIMETABLE FUNCTION
    private void generateTimetable() {

        if (subjects.isEmpty()) {
            timetableText.setText("No timetable yet. Add exams.");
            return;
        }

        StringBuilder timetable = new StringBuilder();
        timetable.append("📅 Study Plan:\n\n");

        long currentTime = System.currentTimeMillis();

        for (int i = 0; i < subjects.size(); i++) {

            long diff = dates.get(i) - currentTime;
            long days = diff / (1000 * 60 * 60 * 24);

            if (days < 0) continue;

            int hours;

            if (days <= 1) hours = 6;
            else if (days <= 3) hours = 4;
            else if (days <= 7) hours = 3;
            else hours = 2;

            timetable.append("👉 ")
                    .append(subjects.get(i))
                    .append(": ")
                    .append(hours)
                    .append(" hrs/day\n");
        }

        if (timetable.toString().equals("📅 Study Plan:\n\n")) {
            timetable.append("No upcoming exams.");
        }

        timetableText.setText(timetable.toString());
    }
}
package com.example.studyplannerapp;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TimerActivity extends AppCompatActivity {

    TextView timerText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        timerText = findViewById(R.id.timerText);

        int minutes = getIntent().getIntExtra("time", 1);

        new CountDownTimer(minutes * 60000, 1000) {

            public void onTick(long millisUntilFinished) {
                timerText.setText("Time Left: " + millisUntilFinished / 1000 + " sec");
            }

            public void onFinish() {
                timerText.setText("Done!");
            }

        }.start();
    }
}
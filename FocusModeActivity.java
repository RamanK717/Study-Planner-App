package com.example.studyplannerapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class FocusModeActivity extends AppCompatActivity {

    TextView timerText, coinText;
    Button exitBtn;

    CountDownTimer timer;
    long timeLeft;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_mode);

        // 🔒 Full screen + keep screen ON
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN |
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        timerText = findViewById(R.id.timerText);
        coinText = findViewById(R.id.coinText);
        exitBtn = findViewById(R.id.exitBtn);

        prefs = getSharedPreferences("coins", MODE_PRIVATE);

        int minutes = getIntent().getIntExtra("time", 1);
        timeLeft = minutes * 60 * 1000;

        updateCoins();
        startTimer();

        exitBtn.setOnClickListener(v -> applyPenalty());

        // ✅ MODERN BACK HANDLING
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Toast.makeText(FocusModeActivity.this,
                        "Complete session or use Exit (Penalty)",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeft, 1000) {

            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                long mins = seconds / 60;
                long secs = seconds % 60;

                timerText.setText("Time Left: " + mins + "m " + secs + "s");
            }

            public void onFinish() {
                addCoins(10);
                Toast.makeText(FocusModeActivity.this,
                        "🎉 Task Completed! +10 Coins",
                        Toast.LENGTH_LONG).show();
                finish();
            }

        }.start();
    }

    private void addCoins(int amount) {
        int coins = prefs.getInt("coins", 0);
        prefs.edit().putInt("coins", coins + amount).apply();
    }

    private void applyPenalty() {

        int coins = prefs.getInt("coins", 0);

        if (coins >= 5) {
            prefs.edit().putInt("coins", coins - 5).apply();
            Toast.makeText(this, "❌ You exited early! -5 Coins", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Solve this to exit: 8 + 5 = ?", Toast.LENGTH_LONG).show();
        }
    }

    private void updateCoins() {
        int coins = prefs.getInt("coins", 0);
        coinText.setText("Coins: " + coins);
    }
}
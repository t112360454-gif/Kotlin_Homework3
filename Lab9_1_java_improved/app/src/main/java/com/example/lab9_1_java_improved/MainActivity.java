package com.example.lab9_1_java_improved;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_PROGRESS = 100;

    private int progressRabbit = 0;
    private int progressTurtle = 0;
    private boolean raceFinished = false;

    private Button btnStart;
    private SeekBar sbRabbit;
    private SeekBar sbTurtle;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnStart = findViewById(R.id.btnStart);
        sbRabbit = findViewById(R.id.sbRabbit);
        sbTurtle = findViewById(R.id.sbTurtle);

        btnStart.setOnClickListener(v -> startRace());
    }

    private void startRace() {
        btnStart.setEnabled(false);
        resetRace();
        runRabbit();
        runTurtle();
    }

    private void resetRace() {
        raceFinished = false;
        progressRabbit = 0;
        progressTurtle = 0;
        sbRabbit.setProgress(0);
        sbTurtle.setProgress(0);
    }

    private void runRabbit() {
        new Thread(() -> {
            while (!raceFinished && progressRabbit < MAX_PROGRESS && progressTurtle < MAX_PROGRESS) {

                try {
                    Thread.sleep(100);
                    if (Math.random() < 0.66) {
                        Thread.sleep(300); // 偷懶
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                progressRabbit += 3;

                uiHandler.post(() -> {
                    sbRabbit.setProgress(progressRabbit);

                    if (progressRabbit >= MAX_PROGRESS && !raceFinished) {
                        raceFinished = true;
                        showToast("兔子勝利");
                        btnStart.setEnabled(true);
                    }
                });
            }
        }).start();
    }

    private void runTurtle() {
        new Thread(() -> {
            while (!raceFinished && progressTurtle < MAX_PROGRESS && progressRabbit < MAX_PROGRESS) {

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                progressTurtle++;

                uiHandler.post(() -> {
                    sbTurtle.setProgress(progressTurtle);

                    if (progressTurtle >= MAX_PROGRESS && !raceFinished) {
                        raceFinished = true;
                        showToast("烏龜勝利");
                        btnStart.setEnabled(true);
                    }
                });
            }
        }).start();
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

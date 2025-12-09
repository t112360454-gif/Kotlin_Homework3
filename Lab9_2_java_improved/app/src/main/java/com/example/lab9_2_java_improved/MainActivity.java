package com.example.lab9_2_java_improved;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // UI 元件
    private Button btnCalculate;
    private EditText edHeight;
    private EditText edWeight;
    private EditText edAge;
    private TextView tvWeightResult;
    private TextView tvFatResult;
    private TextView tvBmiResult;
    private TextView tvProgress;
    private ProgressBar progressBar;
    private LinearLayout llProgress;
    private RadioButton btnBoy;

    // 常數
    private static final int MAX_PROGRESS = 100;
    private static final long PROGRESS_DELAY_MS = 50L; // 每 50ms 更新 → 約 5 秒

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bindViews();
        setupListeners();
    }

    /** 綁定畫面元件 */
    private void bindViews() {
        btnCalculate = findViewById(R.id.btnCalculate);
        edHeight = findViewById(R.id.edHeight);
        edWeight = findViewById(R.id.edWeight);
        edAge = findViewById(R.id.edAge);
        tvWeightResult = findViewById(R.id.tvWeightResult);
        tvFatResult = findViewById(R.id.tvFatResult);
        tvBmiResult = findViewById(R.id.tvBmiResult);
        tvProgress = findViewById(R.id.tvProgress);
        progressBar = findViewById(R.id.progressBar);
        llProgress = findViewById(R.id.llProgress);
        btnBoy = findViewById(R.id.btnBoy);
    }

    /** 設定按鈕監聽 */
    private void setupListeners() {
        btnCalculate.setOnClickListener(v -> {
            if (!validateInput()) return;
            startDetection();
        });
    }

    /** 檢查輸入欄位是否完整 */
    private boolean validateInput() {
        if (edHeight.getText().toString().trim().isEmpty()) {
            showToast("請輸入身高");
            return false;
        }
        if (edWeight.getText().toString().trim().isEmpty()) {
            showToast("請輸入體重");
            return false;
        }
        if (edAge.getText().toString().trim().isEmpty()) {
            showToast("請輸入年齡");
            return false;
        }
        return true;
    }

    /** 顯示 Toast */
    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    /** 開始執行體位檢測流程（使用 Thread 模擬檢測過程） */
    private void startDetection() {
        resetResultText();
        resetProgressUi();
        llProgress.setVisibility(View.VISIBLE);

        new Thread(() -> {
            simulateProgress();

            BodyInfo info = calculateBodyInfo();

            runOnUiThread(() -> {
                llProgress.setVisibility(View.GONE);
                updateResultUi(info);
            });
        }).start();
    }

    /** 重設結果文字顯示 */
    private void resetResultText() {
        tvWeightResult.setText("標準體重\n無");
        tvFatResult.setText("體脂肪\n無");
        tvBmiResult.setText("BMI\n無");
    }

    /** 初始化進度條 UI */
    private void resetProgressUi() {
        progressBar.setProgress(0);
        tvProgress.setText("0%");
    }

    /** 模擬 0～100% 的檢測進度條（共約 5 秒） */
    private void simulateProgress() {
        int progress = 0;
        while (progress < MAX_PROGRESS) {
            try {
                Thread.sleep(PROGRESS_DELAY_MS);
            } catch (InterruptedException ignored) {
            }
            progress++;

            int current = progress;
            runOnUiThread(() -> {
                progressBar.setProgress(current);
                tvProgress.setText(current + "%");
            });
        }
    }

    /** 計算 BMI、標準體重與體脂肪 */
    private BodyInfo calculateBodyInfo() {
        double height = Double.parseDouble(edHeight.getText().toString());
        double weight = Double.parseDouble(edWeight.getText().toString());
        double age = Double.parseDouble(edAge.getText().toString());

        double bmi = weight / Math.pow(height / 100.0, 2.0);

        double standardWeight;
        double bodyFat;

        if (btnBoy.isChecked()) {
            // 男生
            standardWeight = (height - 80) * 0.7;
            bodyFat = 1.39 * bmi + 0.16 * age - 19.34;
        } else {
            // 女生
            standardWeight = (height - 70) * 0.6;
            bodyFat = 1.39 * bmi + 0.16 * age - 9;
        }

        return new BodyInfo(bmi, standardWeight, bodyFat);
    }

    /** 更新畫面顯示計算結果 */
    private void updateResultUi(BodyInfo info) {
        tvWeightResult.setText("標準體重 \n" + formatDouble(info.standardWeight));
        tvFatResult.setText("體脂肪 \n" + formatDouble(info.bodyFat));
        tvBmiResult.setText("BMI \n" + formatDouble(info.bmi));
    }

    /** 格式化小數點兩位 */
    private String formatDouble(double value) {
        return String.format("%.2f", value);
    }

    /** 封裝 BMI / 標準體重 / 體脂肪 的資料結構 */
    private static class BodyInfo {
        final double bmi;
        final double standardWeight;
        final double bodyFat;

        BodyInfo(double bmi, double standardWeight, double bodyFat) {
            this.bmi = bmi;
            this.standardWeight = standardWeight;
            this.bodyFat = bodyFat;
        }
    }
}

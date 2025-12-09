package com.example.lab8_java_improved;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SecActivity extends AppCompatActivity {

    private EditText edName;
    private EditText edPhone;
    private Button btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sec);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            WindowInsetsCompat.Type.Insets systemBars =
                    insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        initListeners();
    }

    private void initViews() {
        edName = findViewById(R.id.edName);
        edPhone = findViewById(R.id.edPhone);
        btnSend = findViewById(R.id.btnSend);
    }

    private void initListeners() {
        btnSend.setOnClickListener(v -> {
            if (edName.getText().toString().isEmpty()) {
                showToast("請輸入姓名");
            } else if (edPhone.getText().toString().isEmpty()) {
                showToast("請輸入電話");
            } else {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("name", edName.getText().toString());
                resultIntent.putExtra("phone", edPhone.getText().toString());
                setResult(Activity.RESULT_OK, resultIntent);
                finish();
            }
        });
    }

    // 顯示 Toast 訊息
    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

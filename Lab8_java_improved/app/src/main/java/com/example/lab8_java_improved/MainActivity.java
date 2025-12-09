package com.example.lab8_java_improved;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // UI 元件
    private RecyclerView recyclerView;
    private Button btnAdd;

    // Adapter 與資料來源
    private MyAdapter myAdapter;
    private final ArrayList<Contact> contacts = new ArrayList<>();

    // ActivityResultLauncher，用來接 SecActivity 回傳結果
    private ActivityResultLauncher<Intent> startForResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            WindowInsetsCompat.Type.Insets systemBars =
                    insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 初始化 ActivityResultLauncher
        startForResult = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent intent = result.getData();
                            if (intent == null) return;

                            String name  = intent.getStringExtra("name");
                            String phone = intent.getStringExtra("phone");

                            if (name == null || phone == null) return;

                            // 新增聯絡人資料
                            contacts.add(new Contact(name, phone));
                            // 只更新新增那一筆
                            myAdapter.notifyItemInserted(contacts.size() - 1);
                        }
                    }
                }
        );

        initViews();
        initRecyclerView();
        initListeners();
    }

    /** 綁定畫面元件 */
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);
    }

    /** 初始化 RecyclerView */
    private void initRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        myAdapter = new MyAdapter(contacts);
        recyclerView.setAdapter(myAdapter);
    }

    /** 設定按鈕監聽 */
    private void initListeners() {
        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, SecActivity.class);
            startForResult.launch(i);
        });
    }
}

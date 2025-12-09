package com.example.lab7_java_improved;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // UI 元件
    private Spinner spinner;
    private ListView listView;
    private GridView gridView;

    // 常數設定
    private static final int GRID_COLUMNS = 3; // GridView 欄數
    private static final int MIN_PRICE = 10;   // 價格下限
    private static final int MAX_PRICE = 100;  // 價格上限（含）

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);           // 對應 Kotlin 的 enableEdgeToEdge()
        setContentView(R.layout.activity_main);

        // 處理狀態列 / 導航列內距
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        initDataAndBind();
    }

    /** 綁定畫面元件 */
    private void initViews() {
        spinner = findViewById(R.id.spinner);
        listView = findViewById(R.id.listView);
        gridView = findViewById(R.id.gridView);
    }

    /** 建立資料並綁定到 Spinner / GridView / ListView */
    private void initDataAndBind() {
        // 建立水果資料
        List<Item> items = buildItemList();

        // 依照 items 數量產生「1個、2個、3個...」
        List<String> countList = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            countList.add((i + 1) + "個");
        }

        // Spinner 使用系統預設 dropdown 樣式
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                countList
        );
        spinner.setAdapter(spinnerAdapter);

        // GridView 欄數
        gridView.setNumColumns(GRID_COLUMNS);

        // 建立 Adapter：垂直版給 GridView、水平版給 ListView
        MyAdapter verticalAdapter = new MyAdapter(this, items, R.layout.adapter_vertical);
        MyAdapter horizontalAdapter = new MyAdapter(this, items, R.layout.adapter_horizontal);

        gridView.setAdapter(verticalAdapter);
        listView.setAdapter(horizontalAdapter);
    }

    /**
     * 建立水果清單資料
     */
    private List<Item> buildItemList() {
        List<Item> result = new ArrayList<>();
        Random random = new Random();

        // 從 R 類別讀取圖檔陣列
        android.content.res.TypedArray typedArray =
                getResources().obtainTypedArray(R.array.image_list);

        int length = typedArray.length();
        for (int index = 0; index < length; index++) {
            int photo = typedArray.getResourceId(index, 0);
            String name = "水果" + (index + 1);

            // 價格範圍 10..100（含 10、含 100）
            int price = MIN_PRICE + random.nextInt(MAX_PRICE - MIN_PRICE + 1);

            result.add(new Item(photo, name, price));
        }

        // 釋放資源
        typedArray.recycle();
        return result;
    }
}


package com.example.lab7_kotlin_improved

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.GridView
import android.widget.ListView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var spinner: Spinner
    private lateinit var listView: ListView
    private lateinit var gridView: GridView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 綁定元件
        spinner = findViewById(R.id.spinner)
        listView = findViewById(R.id.listView)
        gridView = findViewById(R.id.gridView)

        // 建立水果資料
        val items = buildItemList()
        // 對應購買數量（1個、2個、...）
        val countList = items.indices.map { index -> "${index + 1}個" }

        // Spinner：使用系統預設的 dropdown 樣式比較好看
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            countList
        )

        // GridView：設定欄數
        gridView.numColumns = GRID_COLUMNS

        // 共用同一組資料，用不同 layout 呈現
        val verticalAdapter = MyAdapter(this, items, R.layout.adapter_vertical)
        val horizontalAdapter = MyAdapter(this, items, R.layout.adapter_horizontal)

        gridView.adapter = verticalAdapter
        listView.adapter = horizontalAdapter
    }

    /**
     * 建立水果清單資料
     */
    private fun buildItemList(): List<Item> {
        val priceRange = 10..100
        val typedArray = resources.obtainTypedArray(R.array.image_list)

        // 直接用 List(...) 建一個不可變 List，比一直 add 進 ArrayList 更 Kotlin 一點
        val result = List(typedArray.length()) { index ->
            val photo = typedArray.getResourceId(index, 0)
            val name = "水果${index + 1}"
            val price = priceRange.random()
            Item(photo, name, price)
        }

        typedArray.recycle()
        return result
    }

    companion object {
        private const val GRID_COLUMNS = 3
    }
}

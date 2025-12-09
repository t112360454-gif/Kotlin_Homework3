package com.example.lab8_kotlin_improved

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    // UI 元件
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: Button

    // Adapter 與資料來源
    private lateinit var myAdapter: MyAdapter
    private val contacts = ArrayList<Contact>()

    // 處理 SecActivity 回傳結果
    private val startForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) {
            val intent = result.data ?: return@registerForActivityResult

            val name = intent.getStringExtra("name") ?: return@registerForActivityResult
            val phone = intent.getStringExtra("phone") ?: return@registerForActivityResult

            // 新增聯絡人資料
            contacts.add(Contact(name, phone))
            // 只更新新增那一筆，提高效率
            myAdapter.notifyItemInserted(contacts.size - 1)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        initRecyclerView()
        initListeners()
    }

    /** 綁定畫面元件 */
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        btnAdd = findViewById(R.id.btnAdd)
    }

    /** 初始化 RecyclerView */
    private fun initRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this) // 預設就是垂直
        myAdapter = MyAdapter(contacts)
        recyclerView.adapter = myAdapter
    }

    /** 設定按鈕監聽 */
    private fun initListeners() {
        btnAdd.setOnClickListener {
            val i = Intent(this, SecActivity::class.java)
            startForResult.launch(i)
        }
    }
}

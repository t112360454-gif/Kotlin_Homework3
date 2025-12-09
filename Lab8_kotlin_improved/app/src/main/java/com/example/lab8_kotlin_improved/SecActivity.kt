package com.example.lab8_kotlin_improved

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SecActivity : AppCompatActivity() {

    private lateinit var edName: EditText
    private lateinit var edPhone: EditText
    private lateinit var btnSend: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sec)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        initListeners()
    }

    private fun initViews() {
        edName = findViewById(R.id.edName)
        edPhone = findViewById(R.id.edPhone)
        btnSend = findViewById(R.id.btnSend)
    }

    private fun initListeners() {
        btnSend.setOnClickListener {
            when {
                edName.text.isEmpty() -> showToast("請輸入姓名")
                edPhone.text.isEmpty() -> showToast("請輸入電話")
                else -> {
                    val resultIntent = Intent().apply {
                        putExtra("name", edName.text.toString())
                        putExtra("phone", edPhone.text.toString())
                    }
                    setResult(Activity.RESULT_OK, resultIntent)
                    finish()
                }
            }
        }
    }

    // 顯示 Toast 訊息
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

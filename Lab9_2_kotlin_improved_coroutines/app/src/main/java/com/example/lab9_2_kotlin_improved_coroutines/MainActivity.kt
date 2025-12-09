package com.example.lab9_2_kotlin_improved_coroutines

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlin.math.pow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // UI 元件
    private lateinit var btnCalculate: Button
    private lateinit var edHeight: EditText
    private lateinit var edWeight: EditText
    private lateinit var edAge: EditText
    private lateinit var tvWeightResult: TextView
    private lateinit var tvFatResult: TextView
    private lateinit var tvBmiResult: TextView
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var llProgress: LinearLayout
    private lateinit var btnBoy: RadioButton

    companion object {
        private const val MAX_PROGRESS = 100
        private const val PROGRESS_DELAY_MS = 50L   // 每 50ms 更新一次 → 總共約 5 秒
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

        bindViews()
        setupListeners()
    }

    /** 綁定畫面元件 */
    private fun bindViews() {
        btnCalculate = findViewById(R.id.btnCalculate)
        edHeight = findViewById(R.id.edHeight)
        edWeight = findViewById(R.id.edWeight)
        edAge = findViewById(R.id.edAge)
        tvWeightResult = findViewById(R.id.tvWeightResult)
        tvFatResult = findViewById(R.id.tvFatResult)
        tvBmiResult = findViewById(R.id.tvBmiResult)
        tvProgress = findViewById(R.id.tvProgress)
        progressBar = findViewById(R.id.progressBar)
        llProgress = findViewById(R.id.llProgress)
        btnBoy = findViewById(R.id.btnBoy)
    }

    /** 設定按鈕監聽 */
    private fun setupListeners() {
        btnCalculate.setOnClickListener {
            when {
                edHeight.text.isNullOrBlank() -> showToast("請輸入身高")
                edWeight.text.isNullOrBlank() -> showToast("請輸入體重")
                edAge.text.isNullOrBlank() -> showToast("請輸入年齡")
                else -> startDetectionWithCoroutine()
            }
        }
    }

    /** 顯示 Toast */
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    /** 使用 Coroutine 執行檢測流程（取代 Thread） */
    private fun startDetectionWithCoroutine() {
        // 重設結果顯示
        tvWeightResult.text = "標準體重\n無"
        tvFatResult.text = "體脂肪\n無"
        tvBmiResult.text = "BMI\n無"

        // 初始化進度條
        progressBar.progress = 0
        tvProgress.text = "0%"
        llProgress.visibility = View.VISIBLE

        // 在 lifecycleScope 啟動協程（會跟 Activity 生命週期綁在一起）
        lifecycleScope.launch {
            // 1️⃣ 模擬檢測進度（這裡用 delay，不會卡 UI）
            simulateProgress()

            // 2️⃣ 計算身體相關數值（抽成獨立函式）
            val (standardWeight, bodyFat, bmi) = calculateBodyInfo()

            // 3️⃣ 更新畫面（此時仍在 Main Thread，可直接操作 View）
            llProgress.visibility = View.GONE
            tvWeightResult.text = "標準體重 \n${String.format("%.2f", standardWeight)}"
            tvFatResult.text = "體脂肪 \n${String.format("%.2f", bodyFat)}"
            tvBmiResult.text = "BMI \n${String.format("%.2f", bmi)}"
        }
    }

    /** 用 Coroutine 模擬 0～100% 的檢測進度條 */
    private suspend fun simulateProgress() {
        var progress = 0
        while (progress < MAX_PROGRESS) {
            delay(PROGRESS_DELAY_MS)      // ✅ 非阻塞延遲，不會卡畫面
            progress++
            progressBar.progress = progress
            tvProgress.text = "$progress%"
        }
    }

    /** 計算 BMI、標準體重與體脂肪：回傳 Triple(標準體重, 體脂肪, BMI) */
    private fun calculateBodyInfo(): Triple<Double, Double, Double> {
        val height = edHeight.text.toString().toDouble()
        val weight = edWeight.text.toString().toDouble()
        val age = edAge.text.toString().toDouble()

        val bmi = weight / (height / 100.0).pow(2.0)

        val (standardWeight, bodyFat) = if (btnBoy.isChecked) {
            // 男生
            Pair(
                (height - 80) * 0.7,
                1.39 * bmi + 0.16 * age - 19.34
            )
        } else {
            // 女生
            Pair(
                (height - 70) * 0.6,
                1.39 * bmi + 0.16 * age - 9
            )
        }

        return Triple(standardWeight, bodyFat, bmi)
    }
}

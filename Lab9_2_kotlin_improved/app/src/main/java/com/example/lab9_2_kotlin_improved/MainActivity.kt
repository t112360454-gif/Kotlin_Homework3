package com.example.lab9_2_kotlin_improved

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.pow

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
        private const val PROGRESS_DELAY_MS = 50L
        private const val BMI_PRECISION = 2
        private const val WEIGHT_PRECISION = 2
        private const val FAT_PRECISION = 2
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
        initListeners()
    }

    /** 綁定畫面元件 */
    private fun initViews() {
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
    private fun initListeners() {
        btnCalculate.setOnClickListener {
            if (!validateInput()) return@setOnClickListener
            startDetection()
        }
    }

    /** 檢查輸入欄位是否完整 */
    private fun validateInput(): Boolean {
        return when {
            edHeight.text.isNullOrBlank() -> {
                showToast("請輸入身高")
                false
            }
            edWeight.text.isNullOrBlank() -> {
                showToast("請輸入體重")
                false
            }
            edAge.text.isNullOrBlank() -> {
                showToast("請輸入年齡")
                false
            }
            else -> true
        }
    }

    /** 顯示 Toast 訊息 */
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    /** 開始執行體位檢測流程 */
    private fun startDetection() {
        resetResultText()
        resetProgressUi()
        llProgress.visibility = View.VISIBLE

        Thread {
            simulateProgress()
            val (bmi, standardWeight, bodyFat) = calculateBodyInfo()
            runOnUiThread {
                llProgress.visibility = View.GONE
                updateResultUi(bmi, standardWeight, bodyFat)
            }
        }.start()
    }

    /** 重設結果文字顯示 */
    private fun resetResultText() {
        tvWeightResult.text = "標準體重\n無"
        tvFatResult.text = "體脂肪\n無"
        tvBmiResult.text = "BMI\n無"
    }

    /** 初始化進度條 UI */
    private fun resetProgressUi() {
        progressBar.progress = 0
        tvProgress.text = "0%"
    }

    /** 模擬檢測進度（共 5 秒） */
    private fun simulateProgress() {
        var progress = 0
        while (progress < MAX_PROGRESS) {
            try {
                Thread.sleep(PROGRESS_DELAY_MS)
            } catch (_: InterruptedException) {
            }
            progress++
            runOnUiThread {
                progressBar.progress = progress
                tvProgress.text = "$progress%"
            }
        }
    }

    /** 計算 BMI、標準體重與體脂肪 */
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

        return Triple(bmi, standardWeight, bodyFat)
    }

    /** 更新畫面顯示計算結果 */
    private fun updateResultUi(bmi: Double, standardWeight: Double, bodyFat: Double) {
        tvWeightResult.text = "標準體重 \n${standardWeight.format(WEIGHT_PRECISION)}"
        tvFatResult.text = "體脂肪 \n${bodyFat.format(FAT_PRECISION)}"
        tvBmiResult.text = "BMI \n${bmi.format(BMI_PRECISION)}"
    }

    /** Double 格式化小數位數 */
    private fun Double.format(decimals: Int): String =
        String.format("%.${decimals}f", this)
}

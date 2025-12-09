package com.example.lab9_1_kotlin_improved

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // 龜兔進度
    private var progressRabbit = 0
    private var progressTurtle = 0

    // 比賽是否已結束（避免重複顯示勝利者）
    private var raceFinished = false

    // UI 元件
    private lateinit var btnStart: Button
    private lateinit var sbRabbit: SeekBar
    private lateinit var sbTurtle: SeekBar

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
        btnStart = findViewById(R.id.btnStart)
        sbRabbit = findViewById(R.id.sbRabbit)
        sbTurtle = findViewById(R.id.sbTurtle)

        // 使用者不用自己拖 SeekBar，避免誤觸
        sbRabbit.isEnabled = false
        sbTurtle.isEnabled = false
    }

    /** 設定按鈕監聽 */
    private fun initListeners() {
        btnStart.setOnClickListener {
            startRace()
        }
    }

    /** 開始比賽 */
    private fun startRace() {
        btnStart.isEnabled = false
        resetRace()
        runRabbit()
        runTurtle()
    }

    /** 重設比賽狀態 */
    private fun resetRace() {
        progressRabbit = 0
        progressTurtle = 0
        raceFinished = false

        sbRabbit.progress = 0
        sbTurtle.progress = 0
    }

    /** 顯示 Toast 訊息 */
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    /** 接收 Thread 傳回來的比賽進度 */
    private val handler = Handler(Looper.getMainLooper()) { msg ->
        if (raceFinished) return@Handler true

        when (msg.what) {
            MSG_RABBIT -> {
                sbRabbit.progress = progressRabbit
                if (progressRabbit >= MAX_PROGRESS && progressTurtle < MAX_PROGRESS) {
                    raceFinished = true
                    showToast("兔子勝利")
                    btnStart.isEnabled = true
                }
            }
            MSG_TURTLE -> {
                sbTurtle.progress = progressTurtle
                if (progressTurtle >= MAX_PROGRESS && progressRabbit < MAX_PROGRESS) {
                    raceFinished = true
                    showToast("烏龜勝利")
                    btnStart.isEnabled = true
                }
            }
        }
        true
    }

    /** 用 Thread 模擬兔子移動 */
    private fun runRabbit() {
        Thread {
            val sleepProbability = arrayOf(true, true, false) // 2/3 機率偷懶
            while (!raceFinished && progressRabbit < MAX_PROGRESS && progressTurtle < MAX_PROGRESS) {
                try {
                    Thread.sleep(UPDATE_INTERVAL_MS)
                    if (sleepProbability.random()) {
                        Thread.sleep(RABBIT_EXTRA_SLEEP_MS) // 偷懶多睡一下
                    }
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }

                progressRabbit += RABBIT_STEP
                if (progressRabbit > MAX_PROGRESS) progressRabbit = MAX_PROGRESS

                handler.sendEmptyMessage(MSG_RABBIT)
            }
        }.start()
    }

    /** 用 Thread 模擬烏龜移動 */
    private fun runTurtle() {
        Thread {
            while (!raceFinished && progressTurtle < MAX_PROGRESS && progressRabbit < MAX_PROGRESS) {
                try {
                    Thread.sleep(UPDATE_INTERVAL_MS)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }

                progressTurtle += TURTLE_STEP
                if (progressTurtle > MAX_PROGRESS) progressTurtle = MAX_PROGRESS

                handler.sendEmptyMessage(MSG_TURTLE)
            }
        }.start()
    }

    companion object {
        private const val MAX_PROGRESS = 100
        private const val UPDATE_INTERVAL_MS = 100L
        private const val RABBIT_EXTRA_SLEEP_MS = 300L
        private const val RABBIT_STEP = 3
        private const val TURTLE_STEP = 1
        private const val MSG_RABBIT = 1
        private const val MSG_TURTLE = 2
    }
}

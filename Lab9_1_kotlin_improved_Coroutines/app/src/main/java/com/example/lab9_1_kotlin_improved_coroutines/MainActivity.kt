package com.example.lab9_1_kotlin_improved_coroutines

import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // 進度
    private var progressRabbit = 0
    private var progressTurtle = 0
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

    private fun initViews() {
        btnStart = findViewById(R.id.btnStart)
        sbRabbit = findViewById(R.id.sbRabbit)
        sbTurtle = findViewById(R.id.sbTurtle)

        sbRabbit.isEnabled = false
        sbTurtle.isEnabled = false
    }

    private fun initListeners() {
        btnStart.setOnClickListener {
            startRace()
        }
    }

    private fun startRace() {
        btnStart.isEnabled = false
        resetRace()
        launchRabbit()
        launchTurtle()
    }

    private fun resetRace() {
        progressRabbit = 0
        progressTurtle = 0
        raceFinished = false
        sbRabbit.progress = 0
        sbTurtle.progress = 0
    }

    /** 顯示結果 Toast */
    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    /** 使用 Coroutine 模擬兔子跑步 */
    private fun launchRabbit() = lifecycleScope.launch {
        val sleepProbability = arrayOf(true, true, false)

        while (!raceFinished && progressRabbit < MAX_PROGRESS && progressTurtle < MAX_PROGRESS) {
            delay(UPDATE_INTERVAL_MS) // 每次更新前延遲

            if (sleepProbability.random()) {
                delay(RABBIT_EXTRA_SLEEP_MS) // 偷懶額外延遲
            }

            progressRabbit += RABBIT_STEP
            sbRabbit.progress = progressRabbit

            if (progressRabbit >= MAX_PROGRESS && progressTurtle < MAX_PROGRESS) {
                raceFinished = true
                showToast("兔子勝利")
                btnStart.isEnabled = true
            }
        }
    }

    /** 使用 Coroutine 模擬烏龜跑步 */
    private fun launchTurtle() = lifecycleScope.launch {
        while (!raceFinished && progressTurtle < MAX_PROGRESS && progressRabbit < MAX_PROGRESS) {
            delay(UPDATE_INTERVAL_MS)

            progressTurtle += TURTLE_STEP
            sbTurtle.progress = progressTurtle

            if (progressTurtle >= MAX_PROGRESS && progressRabbit < MAX_PROGRESS) {
                raceFinished = true
                showToast("烏龜勝利")
                btnStart.isEnabled = true
            }
        }
    }

    companion object {
        private const val MAX_PROGRESS = 100
        private const val UPDATE_INTERVAL_MS = 100L
        private const val RABBIT_EXTRA_SLEEP_MS = 300L
        private const val RABBIT_STEP = 3
        private const val TURTLE_STEP = 1
    }
}

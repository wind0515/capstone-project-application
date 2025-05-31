package com.example.myapplication.Game.Main

import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.RadioButton
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color
import com.example.myapplication.Game.Animal.AnimalType
import com.example.myapplication.Game.GameBluetooth
import com.example.myapplication.utils.BluetoothSocketProvider
import android.content.Intent
import com.example.myapplication.Game.Analyze.AnalyzeActivity
import com.example.myapplication.Score.ScoreManager

class GameActivity : AppCompatActivity() {
    private lateinit var gameView: GameView
    private lateinit var startButton: Button
    private lateinit var difficultyGroup: RadioGroup
    private lateinit var selectedAnimal: AnimalType
    private var gameBluetooth: GameBluetooth? = null
    private var scoreSaved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 獲取選擇的動物
        val animalName = intent.getStringExtra("SELECTED_ANIMAL") ?: AnimalType.DOBERMAN.name
        selectedAnimal = try {
            AnimalType.valueOf(animalName)
        } catch (e: IllegalArgumentException) {
            AnimalType.DOBERMAN // 默認為杜賓犬
        }

        // 確保在日誌中輸出選擇的動物類型，以便調試
        android.util.Log.d("MainActivity", "Selected animal: $selectedAnimal")

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
        }

        // Game View - 傳遞選擇的動物
        gameView = GameView(this, selectedAnimal)
        val gameViewParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0
        ).apply {
            weight = 1f
            bottomMargin = 16
        }
        layout.addView(gameView, gameViewParams)

        // Difficulty Selection
        difficultyGroup = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            gravity = android.view.Gravity.CENTER
        }

        val difficulties = arrayOf("簡單", "普通", "困難")
        val difficultyValues = arrayOf(
            GameView.Difficulty.EASY,
            GameView.Difficulty.NORMAL,
            GameView.Difficulty.HARD
        )

        difficulties.forEachIndexed { index, text ->
            val radioButton = RadioButton(this).apply {
                this.text = text
                id = index
                setTextColor(Color.BLACK)  // 黑色文字在白色背景上
            }
            difficultyGroup.addView(radioButton)
            if (index == 1) { // Default to Normal
                radioButton.isChecked = true
            }
        }

        layout.addView(difficultyGroup, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 16
        })

        // Start Button
        startButton = Button(this).apply {
            text = "開始遊戲"
            setBackgroundColor(Color.rgb(76, 175, 80))  // Material Green
            setTextColor(Color.WHITE)
            setOnClickListener { startGame() }
        }
        layout.addView(startButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 16
        })

        setContentView(layout)

        // Set up game over listener
        gameView.setGameOverListener {
            runOnUiThread {
                showGameOverDialog()
            }
        }

        val socket = BluetoothSocketProvider.socket
        if (socket != null) {
            gameBluetooth = GameBluetooth(socket) { pressure ->
                runOnUiThread {
                    gameView.setPressureValue(pressure)
                }
            }
            gameBluetooth?.start()
        }

    }

    private fun startGame() {
        val difficulty = when (difficultyGroup.checkedRadioButtonId) {
            0 -> GameView.Difficulty.EASY
            1 -> GameView.Difficulty.NORMAL
            2 -> GameView.Difficulty.HARD
            else -> GameView.Difficulty.NORMAL
        }

        startButton.visibility = View.GONE
        difficultyGroup.visibility = View.GONE

        gameView.startGame(difficulty)
    }

    private fun showGameOverDialog() {
        AlertDialog.Builder(this)
            .setTitle("遊戲結束")
            .setMessage("你的分數是: ${gameView.getScore()}")
            .setPositiveButton("查看分析") { _, _ ->
                if (!scoreSaved) {
                    ScoreManager.addScore(this, gameView.getScore())
                    scoreSaved = true
                }

                val stats = gameBluetooth?.getStats() ?: mapOf()
                val intent = Intent(this, AnalyzeActivity::class.java).apply {
                    putExtra("maxPressure", stats["max"] ?: 0)
                    putExtra("durationMs", stats["durationMs"] ?: 0)
                    putExtra("score", gameView.getScore())
                    putExtra("average", stats["average"] ?: 0)
                }
                startActivity(intent)
            }
            .setCancelable(false)
            .show()
    }

    private fun resetGame() {
        // First reset the game view
        gameView.resetGame()

        // Then show the UI elements
        startButton.visibility = View.VISIBLE
        difficultyGroup.visibility = View.VISIBLE
    }

    override fun onBackPressed() {
        if (gameView.isGameOver()) {
            super.onBackPressed()
        } else {
            AlertDialog.Builder(this)
                .setTitle("退出遊戲")
                .setMessage("確定要退出遊戲嗎？")
                .setPositiveButton("是") { _, _ -> finish() }
                .setNegativeButton("否", null)
                .show()
        }
    }
}

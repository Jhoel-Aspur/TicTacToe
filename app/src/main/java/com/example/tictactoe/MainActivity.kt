package com.example.tictactoe

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.ScaleAnimation
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var boxes: Array<ImageView>
    private lateinit var statusText: TextView
    private lateinit var scoreXText: TextView
    private lateinit var scoreOText: TextView
    private lateinit var resetButton: Button
    private lateinit var modeGroup: RadioGroup

    private var board = Array(9) { "" }
    private var gameActive = true

    private var scoreX = 0
    private var scoreO = 0
    private var scoreDraw = 0

    private var currentPlayer = "X"

    // 🎮 MODOS
    private var vsAI = false

    private val HUMAN = "X"
    private val AI = "O"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.tvStatus)
        scoreXText = findViewById(R.id.tvScoreX)
        scoreOText = findViewById(R.id.tvScoreO)
        resetButton = findViewById(R.id.btnReset)
        modeGroup = findViewById(R.id.modeGroup)

        boxes = arrayOf(
            findViewById(R.id.box0),
            findViewById(R.id.box1),
            findViewById(R.id.box2),
            findViewById(R.id.box3),
            findViewById(R.id.box4),
            findViewById(R.id.box5),
            findViewById(R.id.box6),
            findViewById(R.id.box7),
            findViewById(R.id.box8)
        )

        for (i in boxes.indices) {
            boxes[i].setOnClickListener {
                onMove(i)
            }
        }

        resetButton.setOnClickListener {
            resetGame()
        }

        modeGroup.setOnCheckedChangeListener { _, checkedId ->
            vsAI = checkedId == R.id.modeAI
            resetGame()
        }

        updateUI()
    }

    // =========================
    // MOVIMIENTO
    // =========================
    private fun onMove(index: Int) {
        if (!gameActive || board[index] != "") return

        makeMove(index, currentPlayer)

        if (checkWin(currentPlayer)) {
            finishGame("${currentPlayer} gana")
            return
        }

        if (isDraw()) {
            scoreDraw++
            finishGame("Empate")
            return
        }

        if (vsAI) {
            currentPlayer = HUMAN
            Handler(Looper.getMainLooper()).postDelayed({
                aiMove()
            }, 400)
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
            updateStatus()
        }
    }

    // =========================
    // IA
    // =========================
    private fun aiMove() {
        if (!gameActive) return

        val move = bestMove()
        if (move != -1) makeMove(move, AI)

        if (checkWin(AI)) {
            scoreO++
            finishGame("IA gana")
            return
        }

        if (isDraw()) {
            scoreDraw++
            finishGame("Empate")
            return
        }

        currentPlayer = HUMAN
        updateStatus()
    }

    private fun bestMove(): Int {
        for (i in 0..8) {
            if (board[i] == "") {
                board[i] = AI
                if (checkWin(AI)) {
                    board[i] = ""
                    return i
                }
                board[i] = ""
            }
        }

        for (i in 0..8) {
            if (board[i] == "") {
                board[i] = HUMAN
                if (checkWin(HUMAN)) {
                    board[i] = ""
                    return i
                }
                board[i] = ""
            }
        }

        if (board[4] == "") return 4

        val corners = listOf(0,2,6,8).filter { board[it] == "" }
        if (corners.isNotEmpty()) return corners.random()

        val free = board.indices.filter { board[it] == "" }
        return free.randomOrNull() ?: -1
    }

    // =========================
    // LOGICA BASE
    // =========================
    private fun makeMove(index: Int, player: String) {
        board[index] = player

        boxes[index].setImageResource(
            if (player == "X")
                android.R.drawable.ic_delete
            else
                android.R.drawable.presence_online
        )
    }

    private fun checkWin(p: String): Boolean {
        val w = arrayOf(
            intArrayOf(0,1,2), intArrayOf(3,4,5), intArrayOf(6,7,8),
            intArrayOf(0,3,6), intArrayOf(1,4,7), intArrayOf(2,5,8),
            intArrayOf(0,4,8), intArrayOf(2,4,6)
        )

        for (i in w) {
            if (board[i[0]] == p &&
                board[i[1]] == p &&
                board[i[2]] == p
            ) return true
        }
        return false
    }

    private fun isDraw(): Boolean = board.all { it != "" }

    // =========================
    // FIN DE JUEGO
    // =========================
    private fun finishGame(text: String) {
        gameActive = false
        statusText.text = text

        if (text.contains("X")) scoreX++
        if (text.contains("O") || text.contains("IA")) scoreO++

        animateWin()
        updateScore()

        Handler(Looper.getMainLooper()).postDelayed({
            resetBoard()
        }, 1500)
    }

    // =========================
    // UI
    // =========================
    private fun updateStatus() {
        statusText.text = if (vsAI) "Tu turno (X)" else "Turno: $currentPlayer"
    }

    private fun updateScore() {
        scoreXText.text = "X: $scoreX"
        scoreOText.text = "O: $scoreO"
    }

    private fun updateUI() {
        updateStatus()
        updateScore()
    }

    private fun animateWin() {
        for (b in boxes) {
            val anim = ScaleAnimation(
                1f, 1.2f, 1f, 1.2f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
            )
            anim.duration = 250
            anim.repeatCount = 2
            anim.repeatMode = ScaleAnimation.REVERSE
            b.startAnimation(anim)
        }
    }

    // =========================
    // RESET
    // =========================
    private fun resetBoard() {
        board = Array(9) { "" }
        gameActive = true
        currentPlayer = "X"

        for (b in boxes) {
            b.setImageDrawable(null)
            b.clearAnimation()
        }

        updateStatus()
    }

    private fun resetGame() {
        scoreX = 0
        scoreO = 0
        scoreDraw = 0
        updateScore()
        resetBoard()
    }
}
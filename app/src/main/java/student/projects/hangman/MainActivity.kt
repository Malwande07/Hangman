package com.example.hangman

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var tvWord: TextView
    private lateinit var tvUsed: TextView
    private lateinit var tvMessage: TextView
    private lateinit var keyboardGrid: GridLayout
    private lateinit var hangmanImage: ImageView
    private lateinit var btnNewGame: Button
    private lateinit var btnHint: Button

    // Basic word list — replace/extend as desired or load from file/API
    private val words = listOf(
        "ANDROID", "KOTLIN", "STUDIO", "MOBILE", "LAYOUT", "ACTIVITY",
        "FRAGMENT", "INTENT", "RESOURCE", "VIEWMODEL", "RECYCLER"
    )

    private var secret = ""
    private var revealed = CharArray(0)
    private val used = mutableSetOf<Char>()
    private var mistakes = 0
    private val maxMistakes = 6 // number of hangman steps

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvWord = findViewById(R.id.tvWord)
        tvUsed = findViewById(R.id.tvUsed)
        tvMessage = findViewById(R.id.tvMessage)
        keyboardGrid = findViewById(R.id.keyboardGrid)
        hangmanImage = findViewById(R.id.hangmanImage)
        btnNewGame = findViewById(R.id.btnNewGame)
        btnHint = findViewById(R.id.btnHint)

        btnNewGame.setOnClickListener { startGame() }
        btnHint.setOnClickListener { showHint() }

        setupKeyboard()
        startGame()
    }

    private fun setupKeyboard() {
        keyboardGrid.removeAllViews()
        val letters = ('A'..'Z').toList()
        for (c in letters) {
            val b = Button(this).apply {
                text = c.toString()
                isAllCaps = true
                setPadding(6)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(4, 4, 4, 4)
                }
                gravity = Gravity.CENTER
                setOnClickListener { onLetterClicked(c, this) }
            }
            keyboardGrid.addView(b)
        }
    }

    private fun startGame() {
        secret = words.random()
        revealed = CharArray(secret.length) { if (secret[it] == ' ') ' ' else '_' }
        used.clear()
        mistakes = 0
        updateWordDisplay()
        updateUsedDisplay()
        tvMessage.text = ""
        updateHangmanImage()
        enableAllKeys(true)
    }

    private fun onLetterClicked(ch: Char, btn: Button) {
        btn.isEnabled = false
        if (used.contains(ch)) return
        used.add(ch)
        if (secret.contains(ch)) {
            for (i in secret.indices) {
                if (secret[i] == ch) revealed[i] = ch
            }
            updateWordDisplay()
            if (revealed.concatToString().equals(secret, ignoreCase = false)) {
                onWin()
            }
        } else {
            mistakes++
            updateHangmanImage()
            if (mistakes >= maxMistakes) onLose()
        }
        updateUsedDisplay()
    }

    private fun updateWordDisplay() {
        // show with spaces between letters for readability
        tvWord.text = revealed.joinToString(" ")
    }

    private fun updateUsedDisplay() {
        tvUsed.text = getString(R.string.used_letters) + " " + used.sorted().joinToString(" ")
    }

    private fun updateHangmanImage() {
        // Expect drawables named hangman_0 ... hangman_6 (or fewer)
        val resId = resources.getIdentifier("hangman_$mistakes", "drawable", packageName)
        if (resId != 0) hangmanImage.setImageResource(resId)
    }

    private fun onWin() {
        tvMessage.text = "You win! 🎉 The word was: $secret"
        enableAllKeys(false)
    }

    private fun onLose() {
        tvMessage.text = "You lose. The word was: $secret"
        // reveal word
        revealed = secret.toCharArray()
        updateWordDisplay()
        enableAllKeys(false)
    }

    private fun enableAllKeys(enabled: Boolean) {
        for (i in 0 until keyboardGrid.childCount) {
            val v = keyboardGrid.getChildAt(i)
            v.isEnabled = enabled
        }
    }

    private fun showHint() {
        // Simple hint: reveal one unrevealed letter (if any)
        val unrevealedIndices = revealed.indices.filter { revealed[it] == '_' }
        if (unrevealedIndices.isEmpty()) {
            tvMessage.text = "No hints available."
            return
        }
        val idx = unrevealedIndices.random()
        val ch = secret[idx]
        // simulate a correct guess (but don't disable the corresponding key)
        for (i in secret.indices) if (secret[i] == ch) revealed[i] = ch
        updateWordDisplay()
        tvMessage.text = "Hint: revealed letter $ch"
        if (revealed.concatToString().equals(secret, ignoreCase = false)) onWin()
    }
}

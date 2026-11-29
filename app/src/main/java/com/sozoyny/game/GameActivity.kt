package com.sozoyny.game

import android.animation.ObjectAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.max
import kotlin.math.min

class GameActivity : Activity() {
    private var list: List<Pair<String, String>> = emptyList()
    private var pos = 0
    private var score = 0
    private var best = 0
    private var level = 1
    private var correct = 0
    private var lives = 3
    private var timeLeft = 30
    private var catName: String? = null
    private var players = 1
    private val names = arrayOf("O\u00FDun\u00E7y 1", "O\u00FDun\u00E7y 2")
    private val pts = intArrayOf(0, 0)
    private var turn = 0
    private var turnsDone = 0
    private val totalTurns = 10
    private var word = ""
    private var letters = CharArray(0)
    private var used = BooleanArray(0)
    private val stack = ArrayList<Int>()
    private val tiles = ArrayList<TextView>()
    private val slots = ArrayList<TextView>()
    private var locked = false
    private val h = Handler(Looper.getMainLooper())
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)

    private lateinit var scoreTv: TextView
    private lateinit var levelTv: TextView
    private lateinit var timeTv: TextView
    private lateinit var livesTv: TextView
    private lateinit var bestTv: TextView
    private lateinit var hintTv: TextView
    private lateinit var msgTv: TextView
    private lateinit var slotRow: LinearLayout
    private lateinit var tileRow: LinearLayout
    private lateinit var overlay: LinearLayout
    private lateinit var overTv: TextView
    private lateinit var confetti: ConfettiView
    private lateinit var timerBar: TimerBar
    private var timeTotal = 30
    private lateinit var overTitle: TextView

    private val ticker = object : Runnable {
        override fun run() {
            if (!locked) {
                timeLeft--
                updateTop()
                if (timeLeft <= 0) timeout()
            }
            h.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        catName = intent.getStringExtra("cat")
        players = intent.getIntExtra("players", 1)
        names[0] = (intent.getStringExtra("p1") ?: "").ifBlank { "O\u00FDun\u00E7y 1" }
        names[1] = (intent.getStringExtra("p2") ?: "").ifBlank { "O\u00FDun\u00E7y 2" }
        list = WordDb.load(this, catName).shuffled()
        best = getSharedPreferences("soz", MODE_PRIVATE).getInt("best", 0)

        val root = FrameLayout(this)
        root.addView(BackgroundView(this), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            fitSystemBars()
        }

        fun pill() = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(8), dp(4), dp(8))
            background = glass(dp(20).toFloat())
        }
        scoreTv = pill(); levelTv = pill(); timeTv = pill(); livesTv = pill()
        val top = LinearLayout(this)
        for (v in listOf(scoreTv, levelTv, timeTv, livesTv))
            top.addView(v, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(4), 0, dp(4), 0) })

        bestTv = TextView(this).apply {
            textSize = 14f
            setTextColor(0xCCFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        hintTv = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = glass(dp(22).toFloat())
        }
        slotRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        msgTv = TextView(this).apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFFFFEB3B.toInt())
            gravity = Gravity.CENTER
        }
        tileRow = LinearLayout(this).apply { gravity = Gravity.CENTER }

        val btnRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        fun actionBtn(t: String, onClick: () -> Unit) = TextView(this).apply {
            text = t
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = glass(dp(24).toFloat())
            pressable()
            setOnClickListener { onClick() }
        }
        val lp = { LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(6), 0, dp(6), 0) } }
        btnRow.addView(actionBtn("POZ") { undo() }, lp())
        btnRow.addView(actionBtn("GARY\u015EDYR") { reshuffle() }, lp())
        btnRow.addView(actionBtn("PASS") { pass() }, lp())

        col.addView(top, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(12), dp(20), dp(12), 0) })
        timerBar = TimerBar(this)
        col.addView(timerBar, LinearLayout.LayoutParams(-1, dp(8)).apply { setMargins(dp(18), dp(12), dp(18), 0) })
        col.addView(bestTv, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        col.addView(hintTv, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(20), dp(20), dp(20), 0) })
        col.addView(slotRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(32) })
        col.addView(msgTv, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        col.addView(tileRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(20) })
        col.addView(btnRow, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(14), dp(32), dp(14), 0) })
        root.addView(col, FrameLayout.LayoutParams(-1, -1))
        confetti = ConfettiView(this)
        root.addView(confetti, FrameLayout.LayoutParams(-1, -1))

        overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xE60B0830.toInt())
            visibility = View.GONE
            isClickable = true
        }
        overTitle = TextView(this).apply {
            text = "O\u00DDUN GUTARDY"
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFFFFEB3B.toInt())
            gravity = Gravity.CENTER
        }
        overTv = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val again = TextView(this).apply {
            text = "T\u00C4ZE O\u00DDUN"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF4A148C.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(44), dp(14), dp(44), dp(14))
            background = goldPill(dp(36).toFloat(), 5)
            setOnClickListener { restart() }
        }
        overlay.addView(overTitle, LinearLayout.LayoutParams(-2, -2))
        overlay.addView(overTv, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(20) })
        overlay.addView(again, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(40) })
        root.addView(overlay, FrameLayout.LayoutParams(-1, -1))

        setContentView(root)
        newWord()
        h.postDelayed(ticker, 1000)
    }

    private fun updateTop() {
        timerBar.setFraction(timeLeft / timeTotal.toFloat())
        if (players == 2) { updateTop2(); return }
        scoreTv.text = "Upa\u00FD $score"
        levelTv.text = "Dereje $level"
        timeTv.text = "$timeLeft s"
        timeTv.setTextColor(if (timeLeft <= 5) 0xFFFF5252.toInt() else Color.WHITE)
        livesTv.text = "Jan " + "*".repeat(max(lives, 0))
        bestTv.text = "Rekord: $best  |  ${catName ?: "Hemmesi"}"
    }

    private fun updateTop2() {
        val pl = listOf(scoreTv, levelTv)
        for (k in 0..1) {
            val on = turn == k
            pl[k].text = names[k].take(7) + " " + pts[k]
            pl[k].background = if (on) goldPill(dp(20).toFloat(), 3) else glass(dp(20).toFloat())
            pl[k].setTextColor(if (on) 0xFF2A0E5C.toInt() else Color.WHITE)
        }
        timeTv.text = "$timeLeft s"
        timeTv.setTextColor(if (timeLeft <= 5) 0xFFFF5252.toInt() else Color.WHITE)
        livesTv.text = "Tapgyr " + min(turnsDone / 2 + 1, totalTurns / 2) + "/" + totalTurns / 2
        bestTv.text = "Nobat: ${names[turn]}  |  ${catName ?: "Hemmesi"}"
    }

    private fun nextTurn() {
        turnsDone++
        if (turnsDone >= totalTurns) { gameOver2(); return }
        turn = 1 - turn
        newWord()
    }

    private fun gameOver2() {
        locked = true
        tone.startTone(ToneGenerator.TONE_SUP_ERROR, 400)
        overTitle.text = when {
            pts[0] > pts[1] -> "\u00DDE\u0147DI: " + names[0]
            pts[1] > pts[0] -> "\u00DDE\u0147DI: " + names[1]
            else -> "DE\u0147"
        }
        overTv.text = names[0] + ": " + pts[0] + "\n" + names[1] + ": " + pts[1]
        overlay.visibility = View.VISIBLE
    }

    private fun slotBg() = GradientDrawable().apply {
        setColor(0x26000000); cornerRadius = dp(14).toFloat(); setStroke(2, 0x66FFFFFF)
    }
    private fun glowSlot() = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(0x66FFE259, 0x33FFA751)).apply { cornerRadius = dp(14).toFloat(); setStroke(3, 0xFFFFE259.toInt()) }
    private fun correctBg() = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(0xFF69F0AE.toInt(), 0xFF00C853.toInt())).apply { cornerRadius = dp(14).toFloat(); setStroke(3, 0xFFB9F6CA.toInt()) }
    private fun wrongBg() = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(0xFFFF8A80.toInt(), 0xFFD50000.toInt())).apply { cornerRadius = dp(14).toFloat(); setStroke(3, 0xFFFFCDD2.toInt()) }
    private fun slotBox(size: Int) = box(size, 0, 0, Color.WHITE).apply { background = slotBg() }
    private fun tileBox(size: Int) = box(size, 0, 0, 0xFF3A1070.toInt()).apply {
        background = keycap(0xFFFFF176.toInt(), 0xFFFFB300.toInt(), dp(14).toFloat(), 5)
        setPadding(0, 0, 0, dp(5))
        pressable()
    }
    private fun burst() {
        val loc = IntArray(2)
        slotRow.getLocationInWindow(loc)
        confetti.burst(loc[0] + slotRow.width / 2f, loc[1] + slotRow.height / 2f)
    }

    private fun box(size: Int, bg: Int, stroke: Int, txt: Int): TextView = TextView(this).apply {
        textSize = 22f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(txt)
        background = shape(bg, dp(12).toFloat(), stroke)
        layoutParams = LinearLayout.LayoutParams(size, size).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
    }

    private fun newWord() {
        locked = false
        if (list.isEmpty()) { hintTv.text = "S\u00F6z tapylmady"; return }
        if (pos >= list.size) { list = list.shuffled(); pos = 0 }
        val (w, hint) = list[pos++]
        word = w
        hintTv.text = "Maslahat: $hint"
        hintTv.alpha = 0f
        hintTv.translationY = -dp(14).toFloat()
        hintTv.animate().alpha(1f).translationY(0f).setDuration(350).start()
        val arr = w.toCharArray()
        do { arr.shuffle() } while (String(arr) == w && w.length > 1)
        letters = arr
        used = BooleanArray(w.length)
        stack.clear()
        msgTv.text = if (players == 2) "Nobat: " + names[turn] else ""
        timeLeft = if (players == 2) 25 else max(12, 32 - level * 2)
        timeTotal = timeLeft

        val size = min(dp(52), (resources.displayMetrics.widthPixels - dp(24)) / w.length - dp(8))
        slotRow.removeAllViews(); tileRow.removeAllViews()
        slots.clear(); tiles.clear()
        for (i in w.indices) {
            val s = slotBox(size)
            slots.add(s); slotRow.addView(s)
            val t = tileBox(size)
            t.text = letters[i].toString()
            t.setOnClickListener { tap(i) }
            tiles.add(t); tileRow.addView(t)
            t.scaleX = 0f; t.scaleY = 0f
            t.animate().scaleX(1f).scaleY(1f).setStartDelay(i * 60L).setDuration(320)
                .setInterpolator(OvershootInterpolator(2f)).start()
        }
        refresh()
        updateTop()
    }

    private fun refresh() {
        for (k in slots.indices) {
            slots[k].text = if (k < stack.size) letters[stack[k]].toString() else ""
            slots[k].background = if (k < stack.size) glowSlot() else slotBg()
        }
        for (i in tiles.indices) tiles[i].alpha = if (used[i]) 0.25f else 1f
    }

    private fun tap(i: Int) {
        if (locked || used[i]) return
        used[i] = true
        stack.add(i)
        refresh()
        slots[stack.size - 1].apply {
            scaleX = 0.6f; scaleY = 0.6f
            animate().scaleX(1f).scaleY(1f).setDuration(240).setInterpolator(OvershootInterpolator()).start()
        }
        if (stack.size == word.length) check()
    }

    private fun undo() {
        if (locked || stack.isEmpty()) return
        used[stack.removeAt(stack.lastIndex)] = false
        refresh()
    }

    private fun reshuffle() {
        if (locked || stack.isNotEmpty()) return
        letters.shuffle()
        tiles.forEachIndexed { i, t -> t.text = letters[i].toString() }
    }

    private fun pass() {
        if (locked) return
        loseLife("Ge\u00E7ildi. Dogry jogap: $word")
    }

    private fun timeout() = loseLife("Wagt gutardy! Dogry jogap: $word")

    private fun loseLife(text: String) {
        locked = true
        if (players == 2) {
            msgTv.text = text
            h.postDelayed({ nextTurn() }, 1500)
            return
        }
        lives--
        msgTv.text = text
        updateTop()
        h.postDelayed({ if (lives <= 0) gameOver() else newWord() }, 1500)
    }

    private fun check() {
        val s = String(CharArray(stack.size) { letters[stack[it]] })
        locked = true
        if (s == word) {
            val gain = 10 + timeLeft / 3
            if (players == 2) {
                pts[turn] += gain
                tone.startTone(ToneGenerator.TONE_PROP_ACK, 150)
            burst()
                slots.forEach { it.background = correctBg() }
                msgTv.text = "Dogry! +$gain"
                updateTop()
                h.postDelayed({ nextTurn() }, 1000)
                return
            }
            score += gain
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 150)
            burst()
            correct++
            val up = correct % 5 == 0
            if (up) level++
            if (score > best) {
                best = score
                getSharedPreferences("soz", MODE_PRIVATE).edit().putInt("best", best).apply()
            }
            slots.forEach { it.background = correctBg() }
            msgTv.text = if (up) "Dogry! +$gain  T\u00E4ze dereje: $level" else "Dogry! +$gain"
            updateTop()
            h.postDelayed({ newWord() }, 1000)
        } else {
            slots.forEach { it.background = wrongBg() }
            msgTv.text = "\u00DDal\u0148y\u015F, ga\u00FDtadan synap g\u00F6r"
            tone.startTone(ToneGenerator.TONE_PROP_NACK, 200)
            ObjectAnimator.ofFloat(slotRow, "translationX", 0f, 20f, -20f, 14f, -14f, 0f)
                .setDuration(400).start()
            h.postDelayed({
                stack.clear(); used.fill(false); refresh(); msgTv.text = ""; locked = false
            }, 700)
        }
    }

    private fun gameOver() {
        locked = true
        tone.startTone(ToneGenerator.TONE_SUP_ERROR, 400)
        overTv.text = "Upa\u00FDy\u0148: $score\nDereje: $level\nRekord: $best"
        overlay.visibility = View.VISIBLE
    }

    private fun restart() {
        score = 0; level = 1; correct = 0; lives = 3
        pts[0] = 0; pts[1] = 0; turn = 0; turnsDone = 0
        overlay.visibility = View.GONE
        newWord()
    }

    override fun onDestroy() {
        h.removeCallbacksAndMessages(null)
        tone.release()
        super.onDestroy()
    }
}

package com.sozoyny.game

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.min

class CategoryActivity : Activity() {
    private var players = 1
    private val icons = mapOf(
        "Mekdep" to "\uD83D\uDCDA", "Tebigat" to "\uD83C\uDF3F", "Miwe" to "\uD83C\uDF4E", "Ha\u00FDwan" to "\uD83D\uDC11",
        "Gu\u015F" to "\uD83E\uDD85", "Bedenimiz" to "\u270B", "Pasyl" to "\uD83C\uDF42", "\u00DDurt" to "\uD83C\uDFE0",
        "Ulag" to "\uD83D\uDE97", "I\u00FDmit" to "\uD83C\uDF72", "Re\u0148" to "\uD83C\uDFA8", "Gural" to "\uD83C\uDFB8",
        "Watan" to "\uD83C\uDF1F", "Du\u00FDgy" to "\uD83D\uDC96", "Adam" to "\uD83E\uDDD2"
    )
    private val pairs = listOf(
        intArrayOf(0xFF7C4DFF.toInt(), 0xFF448AFF.toInt()),
        intArrayOf(0xFFFF6F61.toInt(), 0xFFFFB347.toInt()),
        intArrayOf(0xFF11998E.toInt(), 0xFF38EF7D.toInt()),
        intArrayOf(0xFFEC008C.toInt(), 0xFFFC6767.toInt()),
        intArrayOf(0xFF00C6FF.toInt(), 0xFF0072FF.toInt()),
        intArrayOf(0xFFF7971E.toInt(), 0xFFFFD200.toInt()),
        intArrayOf(0xFF8E2DE2.toInt(), 0xFFFF6FD8.toInt())
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this)
        root.addView(BackgroundView(this), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            fitSystemBars()
        }
        val title = TextView(this).apply {
            text = "KATEGORI\u00DDA SA\u00DDLA"
            textSize = 24f
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            letterSpacing = 0.08f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            gradientText(0xFFFFFFFF.toInt(), 0xFFFFD6F0.toInt())
        }

        fun nameField(h: String) = EditText(this).apply {
            hint = h
            setHintTextColor(0x99FFFFFF.toInt())
            setTextColor(Color.WHITE)
            textSize = 16f
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT
            filters = arrayOf(InputFilter.LengthFilter(10))
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(12), dp(10), dp(12))
            background = glass(dp(16).toFloat())
        }
        val e1 = nameField("1-nji o\u00FDun\u00E7y")
        val e2 = nameField("2-nji o\u00FDun\u00E7y")
        val names = LinearLayout(this).apply { visibility = View.GONE }
        names.addView(e1, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(6), 0, dp(6), 0) })
        names.addView(e2, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(6), 0, dp(6), 0) })

        fun tog(t: String) = TextView(this).apply {
            text = t
            textSize = 15f
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            letterSpacing = 0.06f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }
        val b1 = tog("1 O\u00DDUN\u00C7Y")
        val b2 = tog("2 O\u00DDUN\u00C7Y")
        fun style() {
            val on1 = players == 1
            b1.background = if (on1) goldPill(dp(22).toFloat(), 4) else null
            b1.setPadding(dp(8), dp(12), dp(8), if (on1) dp(16) else dp(12))
            b1.setTextColor(if (on1) 0xFF3A1070.toInt() else Color.WHITE)
            b2.background = if (!on1) goldPill(dp(22).toFloat(), 4) else null
            b2.setPadding(dp(8), dp(12), dp(8), if (!on1) dp(16) else dp(12))
            b2.setTextColor(if (!on1) 0xFF3A1070.toInt() else Color.WHITE)
            names.visibility = if (players == 2) View.VISIBLE else View.GONE
        }
        b1.setOnClickListener { players = 1; style() }
        b2.setOnClickListener { players = 2; style() }
        style()
        val togRow = LinearLayout(this).apply {
            background = glass(dp(26).toFloat())
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        togRow.addView(b1, LinearLayout.LayoutParams(0, -2, 1f))
        togRow.addView(b2, LinearLayout.LayoutParams(0, -2, 1f))

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(28))
        }
        val cats: List<String?> = listOf<String?>(null) + WordDb.categories(this)

        fun card(cat: String?, idx: Int): LinearLayout {
            val pr = pairs[idx % pairs.size]
            return LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = keycap(pr[0], pr[1], dp(24).toFloat(), 6)
                setPadding(dp(8), dp(12), dp(8), dp(18))
                addView(TextView(this@CategoryActivity).apply {
                    text = icons[cat] ?: "\u2728"
                    textSize = 34f
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@CategoryActivity).apply {
                    text = (cat ?: "HEMMESI").uppercase(java.util.Locale.ROOT)
                    textSize = 14f
                    typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
                    letterSpacing = 0.05f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    setShadowLayer(6f, 0f, 2f, 0x66000000)
                })
                pressable()
                setOnClickListener {
                    startActivity(
                        Intent(this@CategoryActivity, GameActivity::class.java)
                            .putExtra("cat", cat)
                            .putExtra("players", players)
                            .putExtra("p1", e1.text.toString().trim())
                            .putExtra("p2", e2.text.toString().trim())
                    )
                }
                alpha = 0f; scaleX = 0.8f; scaleY = 0.8f
                animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(idx * 45L).setDuration(380)
                    .setInterpolator(OvershootInterpolator()).start()
            }
        }
        var i = 0
        while (i < cats.size) {
            val row = LinearLayout(this)
            for (j in i until min(i + 2, cats.size)) {
                row.addView(card(cats[j], j),
                    LinearLayout.LayoutParams(0, dp(104), 1f).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) })
            }
            if (i + 1 >= cats.size) {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { setMargins(dp(6), 0, dp(6), 0) })
            }
            grid.addView(row, LinearLayout.LayoutParams(-1, -2))
            i += 2
        }
        val sv = ScrollView(this).apply { addView(grid); isVerticalScrollBarEnabled = false }
        col.addView(title, LinearLayout.LayoutParams(-2, -2).apply { setMargins(0, dp(24), 0, dp(14)) })
        col.addView(togRow, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(16), 0, dp(16), dp(10)) })
        col.addView(names, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(10), 0, dp(10), dp(8)) })
        col.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(col, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }
}

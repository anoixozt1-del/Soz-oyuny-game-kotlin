package com.sozoyny.game

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class SplashActivity : Activity() {
    private val tileViews = ArrayList<View>()

    private fun keyRow(text: String, c1: Int, c2: Int, txt: Int, startIdx: Int): LinearLayout {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        text.forEachIndexed { i, ch ->
            val idx = startIdx + i
            val tv = TextView(this).apply {
                this.text = ch.toString()
                textSize = 32f
                typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
                setTextColor(txt)
                gravity = Gravity.CENTER
                background = keycap(c1, c2, dp(18).toFloat(), 7)
                setPadding(0, 0, 0, dp(7))
                rotation = ((idx * 7) % 5 - 2) * 3f
                alpha = 0f; scaleX = 0f; scaleY = 0f
                animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(idx * 110L).setDuration(500)
                    .setInterpolator(OvershootInterpolator(2f)).start()
                ObjectAnimator.ofFloat(this, "translationY", -dp(7).toFloat(), dp(7).toFloat()).apply {
                    duration = 1500
                    startDelay = 900L + idx * 140L
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = AccelerateDecelerateInterpolator()
                    start()
                }
            }
            tileViews.add(tv)
            row.addView(tv, LinearLayout.LayoutParams(dp(62), dp(68)).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
        }
        return row
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = FrameLayout(this)
        root.addView(BackgroundView(this), FrameLayout.LayoutParams(-1, -1))
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            fitSystemBars()
        }

        col.addView(keyRow("S\u00D6Z", 0xFFFFE259.toInt(), 0xFFFFA751.toInt(), 0xFF3A1070.toInt(), 0), LinearLayout.LayoutParams(-2, -2))
        col.addView(keyRow("O\u00DDNY", 0xFFFF7EDB.toInt(), 0xFF8E2DE2.toInt(), Color.WHITE, 3),
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(6) })

        val tag = TextView(this).apply {
            text = "Harplary dogry \u00FDerle\u015Fdir, s\u00F6zi tap!"
            textSize = 16f
            letterSpacing = 0.04f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            gradientText(0xFFFFF3B0.toInt(), 0xFFFFC2E2.toInt())
            alpha = 0f
            animate().alpha(1f).setStartDelay(1000).setDuration(800).start()
        }
        col.addView(tag, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(28) })

        val btn = ShineTextView(this).apply {
            text = "BA\u015ELA"
            textSize = 26f
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            letterSpacing = 0.18f
            setTextColor(0xFF3A1070.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(64), dp(16), dp(64), dp(24))
            background = goldPill(dp(40).toFloat(), 8)
            radius = dp(40).toFloat()
            alpha = 0f
            scaleX = 0.7f; scaleY = 0.7f
            animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(1300).setDuration(600)
                .setInterpolator(OvershootInterpolator()).start()
            setOnClickListener {
                startActivity(Intent(this@SplashActivity, CategoryActivity::class.java))
                finish()
            }
        }
        col.addView(btn, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(52) })
        root.addView(col, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)

        ObjectAnimator.ofPropertyValuesHolder(
            btn,
            PropertyValuesHolder.ofFloat("scaleX", 1f, 1.06f),
            PropertyValuesHolder.ofFloat("scaleY", 1f, 1.06f)
        ).apply {
            duration = 900
            startDelay = 2200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
    }
}

package com.sozoyny.game

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.widget.TextView

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun shape(color: Int, radius: Float, stroke: Int = 0): GradientDrawable =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius
        if (stroke != 0) setStroke(3, stroke)
    }

fun darken(c: Int, f: Float = 0.62f): Int =
    Color.rgb((Color.red(c) * f).toInt(), (Color.green(c) * f).toInt(), (Color.blue(c) * f).toInt())

fun grad(c1: Int, c2: Int, r: Float): GradientDrawable =
    GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2)).apply { cornerRadius = r }

// 3D "keycap": gradient top with a darker edge below
fun Context.keycap(c1: Int, c2: Int, r: Float, depth: Int = 5): Drawable {
    val edge = grad(darken(c2), darken(c2, 0.45f), r)
    val top = grad(c1, c2, r).apply { setStroke(2, 0x66FFFFFF) }
    return LayerDrawable(arrayOf(edge, top)).apply { setLayerInset(1, 0, 0, 0, dp(depth)) }
}

fun Context.glass(r: Float): Drawable =
    GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0x4DFFFFFF, 0x14FFFFFF)).apply {
        cornerRadius = r
        setStroke(2, 0x66FFFFFF)
    }

fun Context.goldPill(r: Float, depth: Int = 6): Drawable =
    keycap(0xFFFFE259.toInt(), 0xFFFFA751.toInt(), r, depth)

fun View.pressable() {
    setOnTouchListener { v, e ->
        when (e.action) {
            MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
        }
        false
    }
}

fun TextView.gradientText(vararg colors: Int) {
    paint.shader = LinearGradient(0f, 0f, 0f, textSize * 1.3f, colors, null, Shader.TileMode.CLAMP)
    invalidate()
}

fun View.fitSystemBars() {
    setOnApplyWindowInsetsListener { v, ins ->
        val b = ins.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
        v.setPadding(b.left, b.top, b.right, b.bottom)
        ins
    }
}

object WordDb {
    private fun open(c: Context): SQLiteDatabase {
        val f = c.getDatabasePath("sozoyny.db")
        val v = 3
        val pr = c.getSharedPreferences("soz", Context.MODE_PRIVATE)
        if (!f.exists() || pr.getInt("dbv", 0) < v) {
            f.parentFile?.mkdirs()
            c.assets.open("sozoyny.db").use { i -> f.outputStream().use { o -> i.copyTo(o) } }
            pr.edit().putInt("dbv", v).apply()
        }
        return SQLiteDatabase.openDatabase(f.path, null, SQLiteDatabase.OPEN_READONLY)
    }

    fun load(c: Context, cat: String? = null): List<Pair<String, String>> {
        val db = open(c)
        val r = ArrayList<Pair<String, String>>()
        val sql = "SELECT word, category || ': ' || hint FROM words"
        val cur = if (cat == null) db.rawQuery(sql, null)
        else db.rawQuery("$sql WHERE category = ?", arrayOf(cat))
        cur.use { while (it.moveToNext()) r.add(it.getString(0) to it.getString(1)) }
        db.close()
        return r
    }

    fun categories(c: Context): List<String> {
        val db = open(c)
        val r = ArrayList<String>()
        db.rawQuery("SELECT DISTINCT category FROM words ORDER BY category", null)
            .use { while (it.moveToNext()) r.add(it.getString(0)) }
        db.close()
        return r
    }
}

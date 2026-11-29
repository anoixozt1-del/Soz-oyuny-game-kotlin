package com.sozoyny.game

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class BackgroundView(c: Context) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val d = c.resources.displayMetrics.density
    private val rnd = Random(7)
    private val stars = List(90) {
        floatArrayOf(rnd.nextFloat(), rnd.nextFloat() * 0.55f, 0.8f + rnd.nextFloat() * 2.2f, rnd.nextFloat() * 6.28f)
    }
    private val flies = List(26) {
        floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), 1f + rnd.nextInt(2), rnd.nextFloat() * 6.28f, 2f + rnd.nextFloat() * 3f)
    }
    private var t = 0f
    private var bg: Shader? = null
    private val mtn = ArrayList<Path>()
    private val mtnShader = ArrayList<Shader>()
    private val auroraCols = intArrayOf(0x3300E5FF, 0x38B388FF, 0x33FF4081)
    // base, amplitude, frequency, phase, top color, bottom color
    private val layers = listOf(
        doubleArrayOf(0.70, 0.06, 2.2, 0.5, 0xFF6A2C91.toDouble(), 0xFF2B1166.toDouble()),
        doubleArrayOf(0.78, 0.07, 3.0, 2.0, 0xFF3A1C71.toDouble(), 0xFF1A0B3D.toDouble()),
        doubleArrayOf(0.88, 0.05, 4.0, 4.0, 0xFF1B0F3A.toDouble(), 0xFF0A0620.toDouble())
    )
    private val anim = ValueAnimator.ofFloat(0f, 6.2832f).apply {
        duration = 10000
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedValue as Float; invalidate() }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
    override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val fw = w.toFloat()
        val fh = h.toFloat()
        bg = LinearGradient(0f, 0f, 0f, fh,
            intArrayOf(0xFF0B0830.toInt(), 0xFF2B1166.toInt(), 0xFF7B2C8F.toInt(), 0xFFE9547A.toInt(), 0xFFFFA45B.toInt()),
            floatArrayOf(0f, 0.3f, 0.55f, 0.8f, 1f), Shader.TileMode.CLAMP)
        mtn.clear(); mtnShader.clear()
        for (l in layers) {
            val path = Path()
            path.moveTo(0f, fh)
            var x = 0f
            while (x <= fw + 8 * d) {
                val u = x / fw
                val y = (fh * l[0] - fh * l[1] * (sin(u * l[2] * 3.14159 + l[3]) + 0.5 * sin(u * l[2] * 7.0 + l[3]))).toFloat()
                path.lineTo(x, y)
                x += 4 * d
            }
            path.lineTo(fw, fh); path.close()
            mtn.add(path)
            mtnShader.add(LinearGradient(0f, fh * (l[0].toFloat() - l[1].toFloat() * 1.5f), 0f, fh,
                l[4].toLong().toInt(), l[5].toLong().toInt(), Shader.TileMode.CLAMP))
        }
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        p.style = Paint.Style.FILL
        p.shader = bg
        c.drawRect(0f, 0f, w, h, p)

        // aurora glow blobs
        for (i in 0..2) {
            val ph = i * 2.1f
            val cx = w * (0.5f + 0.4f * sin(t + ph))
            val cy = h * (0.25f + 0.15f * cos(t + ph))
            p.shader = RadialGradient(cx, cy, w * 0.75f, auroraCols[i], auroraCols[i] and 0x00FFFFFF, Shader.TileMode.CLAMP)
            c.drawCircle(cx, cy, w * 0.75f, p)
        }
        // horizon glow
        p.shader = RadialGradient(w * 0.5f, h * 0.8f, w * 0.9f, 0x66FFA45B, 0x00FFA45B, Shader.TileMode.CLAMP)
        c.drawCircle(w * 0.5f, h * 0.8f, w * 0.9f, p)
        p.shader = null

        // stars
        p.color = Color.WHITE
        for (s in stars) {
            p.alpha = (140 + 115 * sin(t * 4 + s[3])).toInt().coerceIn(0, 255)
            c.drawCircle(s[0] * w, s[1] * h, s[2] * d * 0.7f, p)
        }
        p.alpha = 255

        // shooting star
        val sp = t / 6.2832f
        if (sp < 0.12f) {
            val q = sp / 0.12f
            val x = w * (0.95f - 0.55f * q)
            val y = h * (0.04f + 0.2f * q)
            p.shader = LinearGradient(x, y, x + w * 0.12f, y - h * 0.04f, 0xFFFFFFFF.toInt(), 0x00FFFFFF, Shader.TileMode.CLAMP)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2.5f * d
            p.alpha = (255 * sin(q * 3.14159f)).toInt().coerceIn(0, 255)
            c.drawLine(x, y, x + w * 0.12f, y - h * 0.04f, p)
            p.style = Paint.Style.FILL
            p.shader = null
            p.alpha = 255
        }

        // moon
        val mx = w * 0.8f
        val my = h * 0.17f
        val mr = w * 0.085f
        p.shader = RadialGradient(mx, my, mr * 3.8f, 0x66FFF3C4, 0x00FFF3C4, Shader.TileMode.CLAMP)
        c.drawCircle(mx, my, mr * 3.8f, p)
        p.shader = null
        p.color = 0xFFFFF8E1.toInt()
        c.drawCircle(mx, my, mr, p)
        p.color = 0x1F8D6E63
        c.drawCircle(mx - mr * 0.3f, my - mr * 0.25f, mr * 0.22f, p)
        c.drawCircle(mx + mr * 0.35f, my + mr * 0.1f, mr * 0.15f, p)
        c.drawCircle(mx - mr * 0.1f, my + mr * 0.45f, mr * 0.12f, p)

        // mountains + fog
        for (i in mtn.indices) {
            p.shader = mtnShader[i]
            c.drawPath(mtn[i], p)
            if (i == 0) {
                val y0 = h * 0.70f
                val a = (0x30 + 0x18 * sin(t * 2)).toInt()
                p.shader = LinearGradient(0f, y0, 0f, y0 + h * 0.12f,
                    intArrayOf(0x00FFFFFF, (a shl 24) or 0xFFFFFF, 0x00FFFFFF), null, Shader.TileMode.CLAMP)
                c.drawRect(0f, y0, w, y0 + h * 0.12f, p)
            }
        }
        p.shader = null

        // fireflies
        for (f in flies) {
            val prog = ((f[1] - (t / 6.2832f) * f[2]) % 1f + 1f) % 1f
            val x = f[0] * w + sin(t * 2 + f[3]) * 18 * d
            val y = h * 0.45f + prog * h * 0.5f
            val a = (0.5f + 0.5f * sin(t * 6 + f[3]))
            p.shader = RadialGradient(x, y, f[4] * d * 3f, 0xFFFFE082.toInt(), 0x00FFE082, Shader.TileMode.CLAMP)
            p.alpha = (200 * a).toInt() + 30
            c.drawCircle(x, y, f[4] * d * 3f, p)
        }
        p.shader = null
        p.alpha = 255
    }
}

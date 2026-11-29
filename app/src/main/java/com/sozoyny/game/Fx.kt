package com.sozoyny.game

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class ConfettiView(c: Context) : View(c) {
    private class P(var x: Float, var y: Float, var vx: Float, var vy: Float,
                    var rot: Float, val vr: Float, val color: Int, val size: Float, var life: Float)
    private val ps = ArrayList<P>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var last = 0L
    private val colors = intArrayOf(0xFFFFE259.toInt(), 0xFFFF6F91.toInt(), 0xFF7CF5FF.toInt(),
        0xFFB8FF6B.toInt(), 0xFFFFFFFF.toInt(), 0xFFC084FC.toInt())

    fun burst(x: Float, y: Float) {
        val d = resources.displayMetrics.density
        repeat(80) {
            val a = Random.nextFloat() * 6.283f
            val sp = (150 + Random.nextFloat() * 450) * d
            ps.add(P(x, y, cos(a) * sp, sin(a) * sp - 350 * d, Random.nextFloat() * 6f,
                (Random.nextFloat() - 0.5f) * 14f, colors.random(), (3 + Random.nextFloat() * 4) * d, 1f))
        }
        if (last == 0L) last = System.nanoTime()
        postInvalidateOnAnimation()
    }

    override fun onDraw(c: Canvas) {
        val now = System.nanoTime()
        val dt = min((now - last) / 1e9f, 0.05f)
        last = now
        val d = resources.displayMetrics.density
        val iter = ps.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.vy += 1000 * d * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= 0.99f
            p.rot += p.vr * dt
            p.life -= dt * 0.7f
            if (p.life <= 0f || p.y > height + 60) { iter.remove(); continue }
            paint.color = p.color
            paint.alpha = (255 * min(1f, p.life * 2f)).toInt()
            c.save()
            c.rotate(p.rot * 57.3f, p.x, p.y)
            c.drawRect(p.x - p.size, p.y - p.size / 2, p.x + p.size, p.y + p.size / 2, paint)
            c.restore()
        }
        if (ps.isNotEmpty()) postInvalidateOnAnimation() else last = 0L
    }
}

class ShineTextView(c: Context) : TextView(c) {
    var radius = 0f
    private var t = -0.6f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66FFFFFF }
    private val clip = Path()
    private val beam = Path()
    private val anim = ValueAnimator.ofFloat(-0.6f, 1.6f).apply {
        duration = 2200
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedValue as Float; invalidate() }
    }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
    override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat()
        val h = height.toFloat()
        clip.reset(); clip.addRoundRect(0f, 0f, w, h, radius, radius, Path.Direction.CW)
        c.save(); c.clipPath(clip)
        val x = t * w
        beam.reset()
        beam.moveTo(x, 0f); beam.lineTo(x + w * 0.16f, 0f)
        beam.lineTo(x + w * 0.16f - h * 0.5f, h); beam.lineTo(x - h * 0.5f, h); beam.close()
        c.drawPath(beam, paint)
        c.restore()
    }
}

class TimerBar(c: Context) : View(c) {
    private var f = 1f
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var anim: ValueAnimator? = null
    fun setFraction(v: Float) {
        val t = v.coerceIn(0f, 1f)
        anim?.cancel()
        anim = ValueAnimator.ofFloat(f, t).apply {
            duration = if (t > f) 250 else 950
            interpolator = LinearInterpolator()
            addUpdateListener { f = it.animatedValue as Float; invalidate() }
            start()
        }
    }
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        p.shader = null
        p.color = 0x33FFFFFF
        c.drawRoundRect(0f, 0f, w, h, h / 2, h / 2, p)
        if (f > 0f) {
            val cols = if (f < 0.25f) intArrayOf(0xFFFF5252.toInt(), 0xFFFF8A65.toInt())
            else intArrayOf(0xFF00E5FF.toInt(), 0xFFB388FF.toInt(), 0xFFFF80AB.toInt())
            p.shader = LinearGradient(0f, 0f, w, 0f, cols, null, Shader.TileMode.CLAMP)
            c.drawRoundRect(0f, 0f, max(h, w * f), h, h / 2, h / 2, p)
        }
    }
}

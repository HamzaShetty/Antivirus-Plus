package com.junkcleanerplus.antivirusplus.utils// DottedRingView.kt
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.TypedArray
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.annotation.ColorInt
import androidx.core.animation.doOnEnd
import com.junkcleanerplus.antivirusplus.R
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class DottedRingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {

    // Configurable properties (defaults)
    private var dotCount = 60
    private var bigDotInterval = 5
    private var dotBaseRadius = 2f   // in pixels (will be scaled by density)
    private var bigDotBaseRadius = 4f
    private var ringPadding = 20f

    private var perDotDuration = 100L //60 by default ms for each dot's up-down cycle
    private var scaleFactor = 1.6f   // how much active dot scales above base radius

    @ColorInt
    private var dotColor = 0xFF8A53D9.toInt()  // purple-ish default
    @ColorInt
    private var bigDotColor = 0xFF8A53D9.toInt() // red-ish default for big dots (example)

    // Paints
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bigDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    // Animation
    private var animator: ValueAnimator? = null
    private var animatorProgress = 0f // 0..1
    private var running = false

    // Cached positions
    private var cx = 0f
    private var cy = 0f
    private var radius = 0f

    init {
        // scale default radii by density
        val density = context.resources.displayMetrics.density
        dotBaseRadius *= density
        bigDotBaseRadius *= density
        ringPadding *= density

        // Read attrs if provided
        attrs?.let {
            val a: TypedArray = context.obtainStyledAttributes(it, R.styleable.AnimatedDotRingView, 0, 0)
            dotCount = a.getInt(R.styleable.AnimatedDotRingView_dotCount, dotCount)
            bigDotInterval = max(1, a.getInt(R.styleable.AnimatedDotRingView_bigDotInterval, bigDotInterval))
            perDotDuration = a.getInt(R.styleable.AnimatedDotRingView_perDotDuration, perDotDuration.toInt()).toLong()
            scaleFactor = a.getFloat(R.styleable.AnimatedDotRingView_scaleFactor, scaleFactor)
            dotBaseRadius = a.getDimension(R.styleable.AnimatedDotRingView_dotBaseRadius, dotBaseRadius)
            bigDotBaseRadius = a.getDimension(R.styleable.AnimatedDotRingView_bigDotBaseRadius, bigDotBaseRadius)
            dotColor = a.getColor(R.styleable.AnimatedDotRingView_dotColor, dotColor)
            bigDotColor = a.getColor(R.styleable.AnimatedDotRingView_bigDotColor, bigDotColor)
            a.recycle()
        }

        dotPaint.color = dotColor
        bigDotPaint.color = bigDotColor

        setupAnimator()
    }

    private fun setupAnimator() {
        animator?.cancel()
        // Total animation cycles through all dots sequentially
        val totalDuration = perDotDuration * dotCount
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = max(300L, totalDuration) // ensure not too small
            interpolator = LinearInterpolator()
            repeatMode = ValueAnimator.RESTART
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                animatorProgress = it.animatedValue as Float
                invalidate()
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // auto-start
        start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stop()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Make view square by default
        val minSide = min(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec))
        val desired = resolveSize(minSide, widthMeasureSpec)
        setMeasuredDimension(desired, desired)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        cx = w * 0.5f
        cy = h * 0.5f
        // radius = half of view minus padding and big dot radius
        val minHalf = min(cx, cy)
        radius = max(0f, minHalf - ringPadding - bigDotBaseRadius)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (dotCount <= 0 || radius <= 0f) return

        // Determine which dot is active and the local progress for that dot
        val pos = animatorProgress * dotCount   // in [0, dotCount)
        val activeIndex = pos.toInt() % dotCount
        val local = pos - activeIndex          // in [0,1)
        // Local scale progress: 0 -> up (peak at 0.5) -> down at 1. Use sin curve
        val scaleProgress = sin(local * Math.PI).toFloat() // 0..1..0

        for (i in 0 until dotCount) {
            val angle = 2.0 * Math.PI * i / dotCount - Math.PI / 2.0 // start at top
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()

            val isBig = (i % bigDotInterval == 0)
            val baseR = if (isBig) bigDotBaseRadius else dotBaseRadius

            // if this dot is active, apply scale
            val scale = if (i == activeIndex) 1f + ((scaleFactor - 1f) * scaleProgress) else 1f

            val drawRadius = baseR * scale

            // Choose paint
            val paint = if (isBig) bigDotPaint else dotPaint
            canvas.drawCircle(x, y, drawRadius, paint)
        }
    }

    // Public control API

    fun start() {
        if (running) return
        running = true
        animator?.start()
    }

    fun stop() {
        animator?.cancel()
        running = false
    }

    fun isRunning(): Boolean = running

    fun setDotColor(@ColorInt color: Int) {
        dotColor = color
        dotPaint.color = dotColor
        invalidate()
    }

    fun setBigDotColor(@ColorInt color: Int) {
        bigDotColor = color
        bigDotPaint.color = bigDotColor
        invalidate()
    }

    fun setDotCount(count: Int) {
        dotCount = max(1, count)
        setupAnimator()
        invalidate()
    }

    fun setBigDotInterval(interval: Int) {
        bigDotInterval = max(1, interval)
        invalidate()
    }

    fun setPerDotDuration(ms: Long) {
        perDotDuration = max(10L, ms)
        setupAnimator()
    }

    fun setScaleFactor(factor: Float) {
        scaleFactor = max(1f, factor)
        invalidate()
    }

    fun setDotRadii(dotRadiusPx: Float, bigDotRadiusPx: Float) {
        dotBaseRadius = max(0f, dotRadiusPx)
        bigDotBaseRadius = max(0f, bigDotRadiusPx)
        invalidate()
    }
}

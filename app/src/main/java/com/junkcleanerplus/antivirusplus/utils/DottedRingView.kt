package com.junkcleanerplus.antivirusplus.utils// DottedRingView.kt
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import kotlin.math.cos
import kotlin.math.sin

class DottedRingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(context, attrs, defStyle) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var rotation = 0f
    private var blinkProgress = 0f
    private val dotCount = 20 // Total dots, must be multiple of 5 for pattern
    private val bigDotEvery = 5 // After every 4 small, 1 big
    private val bigDotCount = dotCount / bigDotEvery
    private val smallDotSize = 4f
    private val bigDotBaseSize = 8f
    private val scaleAmplitude = 0.5f // Scale from 1 to 1.5

    private val rotationAnimator: ValueAnimator = ValueAnimator.ofFloat(0f, 360f).apply {
        duration = 5000
        interpolator = LinearInterpolator()
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.RESTART
        addUpdateListener {
            rotation = it.animatedValue as Float
            invalidate()
        }
    }

    private val blinkAnimator: ValueAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = (bigDotCount * 1000).toLong() // 1000ms per big dot
        interpolator = LinearInterpolator()
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.RESTART
        addUpdateListener {
            blinkProgress = it.animatedValue as Float
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        rotationAnimator.start()
        blinkAnimator.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        rotationAnimator.cancel()
        blinkAnimator.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = minOf(width, height) / 2f

        // Draw gradient circle
        val gradient = RadialGradient(
            centerX, centerY, radius,
            intArrayOf(Color.parseColor("#AA00FF"), Color.parseColor("#5500AA"), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        paint.shader = gradient
        canvas.drawCircle(centerX, centerY, radius, paint)

        // Reset shader for other drawings
        paint.shader = null

        // Draw central icon (placeholder - replace with actual bitmap if needed)
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        val iconSize = 48f // Adjust as needed
        canvas.drawRect(centerX - iconSize / 2, centerY - iconSize / 2 - 10, centerX + iconSize / 2, centerY + iconSize / 2 - 10, paint)
        // For a real icon, use canvas.drawBitmap(...)

        // Draw animated dots
        val dotRadius = radius - 20f // Slightly inside
        paint.color = Color.parseColor("#AA00FF")

        val currentBigIndex = (blinkProgress * bigDotCount).toInt()
        val blinkPhase = (blinkProgress * bigDotCount - currentBigIndex) // 0 to 1 for current blink

        for (i in 0 until dotCount) {
            val angle = (i * (360f / dotCount) + rotation) % 360
            val rad = Math.toRadians(angle.toDouble())
            val x = centerX + dotRadius * cos(rad).toFloat()
            val y = centerY + dotRadius * sin(rad).toFloat()

            var currentDotSize = if (i % bigDotEvery == bigDotEvery - 1) bigDotBaseSize else smallDotSize

            // If it's a big dot and currently blinking, apply scale
            if (i % bigDotEvery == bigDotEvery - 1) {
                val bigDotIdx = i / bigDotEvery
                if (bigDotIdx == currentBigIndex) {
                    val scale = 1f + (scaleAmplitude * Math.sin(blinkPhase * Math.PI).toFloat())
                    currentDotSize *= scale
                }
            }

            canvas.drawCircle(x, y, currentDotSize, paint)
        }
    }
}

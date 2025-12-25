package com.junkcleanerplus.antivirusplus.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import kotlin.math.cos
import kotlin.math.sin

data class PieChartData(
    val label: String,
    val value: Float,
    @ColorInt val color: Int
)

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val data = mutableListOf<PieChartData>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    
    private val rectF = RectF()
    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f
    
    fun setData(newData: List<PieChartData>) {
        data.clear()
        data.addAll(newData)
        invalidate()
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        
        val minSize = minOf(w, h)
        val padding = minSize * 0.1f
        radius = (minSize - padding * 2) / 2
        
        centerX = w / 2f
        centerY = h / 2f
        
        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (data.isEmpty()) return
        
        val total = data.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0) return
        
        var startAngle = -90f // Start from top
        
        data.forEach { item ->
            val sweepAngle = (item.value / total) * 360f
            
            paint.color = item.color
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)
            
            startAngle += sweepAngle
        }
    }
}


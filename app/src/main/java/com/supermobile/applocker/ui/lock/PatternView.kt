package com.supermobile.applocker.ui.lock

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.sqrt

class PatternView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val selectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6C63FF")
        style = Paint.Style.FILL
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6C63FF")
        strokeWidth = 8f
        style = Paint.Style.STROKE
    }

    private val GRID = 3
    private val dots = Array(GRID) { FloatArray(GRID) }
    private val selectedDots = mutableListOf<Int>()
    private var currentX = 0f
    private var currentY = 0f
    private var dotRadius = 20f
    private var hitRadius = 50f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val size = minOf(w, h).toFloat()
        val step = size / (GRID + 1)
        dotRadius = step * 0.15f
        hitRadius = step * 0.4f
        for (r in 0 until GRID) {
            for (c in 0 until GRID) {
                dots[r][c] = step * (c + 1)
            }
        }
        // Store y positions separately
        dotsY = Array(GRID) { r -> FloatArray(GRID) { step * (r + 1) } }
    }

    private var dotsY = Array(GRID) { FloatArray(GRID) }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Draw lines
        for (i in 0 until selectedDots.size - 1) {
            val a = selectedDots[i]; val b = selectedDots[i + 1]
            canvas.drawLine(dots[a / GRID][a % GRID], dotsY[a / GRID][a % GRID],
                dots[b / GRID][b % GRID], dotsY[b / GRID][b % GRID], linePaint)
        }
        // Draw to current touch
        if (selectedDots.isNotEmpty()) {
            val last = selectedDots.last()
            canvas.drawLine(dots[last / GRID][last % GRID], dotsY[last / GRID][last % GRID],
                currentX, currentY, linePaint)
        }
        // Draw dots
        for (r in 0 until GRID) {
            for (c in 0 until GRID) {
                val idx = r * GRID + c
                val paint = if (selectedDots.contains(idx)) selectedPaint else dotPaint
                canvas.drawCircle(dots[r][c], dotsY[r][c], dotRadius, paint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        currentX = event.x; currentY = event.y
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                checkHit(event.x, event.y)
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                currentX = -1f; currentY = -1f
                invalidate()
                patternListener?.invoke(getPattern())
            }
        }
        return true
    }

    private fun checkHit(x: Float, y: Float) {
        for (r in 0 until GRID) {
            for (c in 0 until GRID) {
                val idx = r * GRID + c
                if (!selectedDots.contains(idx)) {
                    val dx = x - dots[r][c]; val dy = y - dotsY[r][c]
                    if (sqrt(dx * dx + dy * dy) < hitRadius) {
                        selectedDots.add(idx)
                    }
                }
            }
        }
    }

    fun getPattern(): String = selectedDots.joinToString(",")

    fun reset() {
        selectedDots.clear()
        invalidate()
    }

    var patternListener: ((String) -> Unit)? = null
}

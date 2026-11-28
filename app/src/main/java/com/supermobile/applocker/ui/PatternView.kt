package com.supermobile.applocker.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.supermobile.applocker.R
import kotlin.math.sqrt

/**
 * Vista personalizada para dibujar un patrón de desbloqueo 3×3.
 */
class PatternView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // ─── Estado ───────────────────────────────────────────────────────────────
    private val cells = Array(3) { row -> Array(3) { col -> Cell(row, col) } }
    private val selectedCells = mutableListOf<Cell>()
    private var currentX = 0f
    private var currentY = 0f
    private var isError = false

    private var patternListener: ((List<Int>) -> Unit)? = null

    // ─── Pinturas ─────────────────────────────────────────────────────────────
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val dotRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }

    // Colores
    private val colorNormal = Color.parseColor("#78909C")
    private val colorSelected = Color.parseColor("#6C63FF")
    private val colorError = Color.parseColor("#F44336")

    data class Cell(val row: Int, val col: Int) {
        val id: Int get() = row * 3 + col
        var cx: Float = 0f
        var cy: Float = 0f
    }

    // ─── Layout ───────────────────────────────────────────────────────────────
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val cellW = w / 3f
        val cellH = h / 3f
        for (row in 0..2) {
            for (col in 0..2) {
                cells[row][col].cx = cellW * col + cellW / 2
                cells[row][col].cy = cellH * row + cellH / 2
            }
        }
    }

    // ─── Dibujo ───────────────────────────────────────────────────────────────
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val selectedColor = if (isError) colorError else colorSelected
        val dotRadius = width / 20f
        val ringRadius = width / 11f

        // Líneas entre puntos seleccionados
        linePaint.color = selectedColor.withAlpha(180)
        for (i in 0 until selectedCells.size - 1) {
            val from = selectedCells[i]
            val to = selectedCells[i + 1]
            canvas.drawLine(from.cx, from.cy, to.cx, to.cy, linePaint)
        }
        // Línea al dedo actual
        if (selectedCells.isNotEmpty() && currentX != 0f) {
            canvas.drawLine(selectedCells.last().cx, selectedCells.last().cy, currentX, currentY, linePaint)
        }

        // Puntos
        for (row in 0..2) {
            for (col in 0..2) {
                val cell = cells[row][col]
                val isSelected = selectedCells.contains(cell)
                if (isSelected) {
                    dotPaint.color = selectedColor
                    dotRingPaint.color = selectedColor.withAlpha(80)
                    canvas.drawCircle(cell.cx, cell.cy, ringRadius, dotRingPaint)
                } else {
                    dotPaint.color = colorNormal
                }
                canvas.drawCircle(cell.cx, cell.cy, dotRadius, dotPaint)
            }
        }
    }

    private fun Int.withAlpha(alpha: Int): Int {
        return Color.argb(alpha, Color.red(this), Color.green(this), Color.blue(this))
    }

    // ─── Toques ───────────────────────────────────────────────────────────────
    override fun onTouchEvent(event: MotionEvent): Boolean {
        currentX = event.x
        currentY = event.y

        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                detectCellHit(event.x, event.y)
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                if (selectedCells.isNotEmpty()) {
                    patternListener?.invoke(selectedCells.map { it.id })
                }
                currentX = 0f
                currentY = 0f
                invalidate()
            }
        }
        return true
    }

    private fun detectCellHit(x: Float, y: Float) {
        val threshold = width / 7f
        for (row in 0..2) {
            for (col in 0..2) {
                val cell = cells[row][col]
                val dist = sqrt((x - cell.cx) * (x - cell.cx) + (y - cell.cy) * (y - cell.cy))
                if (dist < threshold && !selectedCells.contains(cell)) {
                    selectedCells.add(cell)
                    break
                }
            }
        }
    }

    // ─── API pública ──────────────────────────────────────────────────────────
    fun setOnPatternDetected(listener: (List<Int>) -> Unit) {
        patternListener = listener
    }

    fun clearPattern() {
        selectedCells.clear()
        isError = false
        currentX = 0f
        currentY = 0f
        invalidate()
    }

    fun showError() {
        isError = true
        invalidate()
        postDelayed({
            isError = false
            invalidate()
        }, 1000)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val size = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(size, size)
    }
}

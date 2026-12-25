package rpt.tool.badpixelsearch.utils.view.touch

import rpt.tool.badpixelsearch.R
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.roundToInt
import androidx.core.content.ContextCompat

class EdgePerimeterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Edge { TOP, BOTTOM, LEFT, RIGHT }

    data class Cell(
        val rect: RectF,
        val edge: Edge,
        var touched: Boolean = false
    )

    var onCoverageChanged: ((touched: Int, total: Int, topPct: Int, bottomPct: Int, leftPct: Int, rightPct: Int) -> Unit)? = null

    private val cells = mutableListOf<Cell>()
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = ContextCompat.getColor(context, R.color.color_26ffffff)
    }
    private val touchedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.color_cc06b6d4)
    }

    private var horizontalCount = 12
    private var verticalCount = 20

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildCells(w, h)
    }

    private fun rebuildCells(w: Int, h: Int) {
        cells.clear()
        if (w <= 0 || h <= 0) return

        val bandThickness = (minOf(w, h) * 0.085f).coerceAtLeast(44f)
        val cellW = w.toFloat() / horizontalCount
        val cellH = (h - bandThickness * 2f) / verticalCount

        // Top
        for (i in 0 until horizontalCount) {
            cells += Cell(RectF(i * cellW, 0f, (i + 1) * cellW, bandThickness), Edge.TOP)
        }
        // Bottom
        for (i in 0 until horizontalCount) {
            cells += Cell(RectF(i * cellW, h - bandThickness, (i + 1) * cellW, h.toFloat()), Edge.BOTTOM)
        }
        // Left
        for (i in 0 until verticalCount) {
            val top = bandThickness + i * cellH
            cells += Cell(RectF(0f, top, bandThickness, top + cellH), Edge.LEFT)
        }
        // Right
        for (i in 0 until verticalCount) {
            val top = bandThickness + i * cellH
            cells += Cell(RectF(w - bandThickness, top, w.toFloat(), top + cellH), Edge.RIGHT)
        }

        notifyStats()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (cell in cells) {
            if (cell.touched) {
                canvas.drawRect(cell.rect, touchedPaint)
            }
            canvas.drawRect(cell.rect, borderPaint)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_MOVE,
            MotionEvent.ACTION_POINTER_DOWN -> {
                var changed = false
                for (pointerIndex in 0 until event.pointerCount) {
                    val x = event.getX(pointerIndex)
                    val y = event.getY(pointerIndex)
                    for (cell in cells) {
                        if (!cell.touched && cell.rect.contains(x, y)) {
                            cell.touched = true
                            changed = true
                        }
                    }
                }
                if (changed) {
                    invalidate()
                    notifyStats()
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun resetCells() {
        cells.forEach { it.touched = false }
        invalidate()
        notifyStats()
    }

    private fun notifyStats() {
        val total = cells.size
        val touched = cells.count { it.touched }

        fun pct(edge: Edge): Int {
            val list = cells.filter { it.edge == edge }
            if (list.isEmpty()) return 0
            return ((list.count { it.touched }.toFloat() / list.size) * 100f).roundToInt()
        }

        onCoverageChanged?.invoke(
            touched,
            total,
            pct(Edge.TOP),
            pct(Edge.BOTTOM),
            pct(Edge.LEFT),
            pct(Edge.RIGHT)
        )
    }
}

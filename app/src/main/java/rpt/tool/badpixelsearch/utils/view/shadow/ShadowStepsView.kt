package rpt.tool.badpixelsearch.utils.view.shadow

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class ShadowStepsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Mode {
        VERTICAL_LOW,
        VERTICAL_FULL,
        HORIZONTAL_LOW,
        HORIZONTAL_FULL
    }

    var mode: Mode = Mode.VERTICAL_LOW
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val paint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        paint.color = Color.BLACK
        canvas.drawRect(0f, 0f, w, h, paint)

        val isFull = mode == Mode.VERTICAL_FULL || mode == Mode.HORIZONTAL_FULL
        val maxGray = if (isFull) 86 else 34
        val steps = 16

        when (mode) {
            Mode.VERTICAL_LOW, Mode.VERTICAL_FULL -> drawVerticalBlocks(canvas, w, h, steps, maxGray)
            Mode.HORIZONTAL_LOW, Mode.HORIZONTAL_FULL -> drawHorizontalColumns(canvas, w, h,
                steps, maxGray)
        }
    }

    private fun drawVerticalBlocks(
        canvas: Canvas,
        w: Float,
        h: Float,
        steps: Int,
        maxGray: Int
    ) {
        val marginX = w * 0.10f
        val blockW = w - marginX * 2f
        val topMargin = h * 0.10f
        val gapY = h * 0.09f
        val blockH = h * 0.30f

        val tops = floatArrayOf(topMargin, topMargin + blockH + gapY)
        val stepW = blockW / steps

        for (top in tops) {
            for (i in 0 until steps) {
                val gray = ((i.toFloat() / (steps - 1)) * maxGray).toInt()
                paint.color = Color.rgb(gray, gray, gray)
                val left = marginX + i * stepW
                canvas.drawRect(left, top, left + stepW + 0.5f, top + blockH, paint)
            }
        }
    }

    private fun drawHorizontalColumns(
        canvas: Canvas,
        w: Float,
        h: Float,
        steps: Int,
        maxGray: Int
    ) {
        val topMargin = h * 0.14f
        val bottomMargin = h * 0.02f
        val colH = (h - topMargin - bottomMargin).coerceAtLeast(1f)
        val colW = w * 0.32f
        val gapX = w * 0.14f
        val leftCols = floatArrayOf(w * 0.075f, w * 0.075f + colW + gapX)
        val stepH = colH / steps

        for (left in leftCols) {
            for (i in 0 until steps) {
                val gray = ((i.toFloat() / (steps - 1)) * maxGray).toInt()
                paint.color = Color.rgb(gray, gray, gray)
                val top = topMargin + i * stepH
                canvas.drawRect(left, top, left + colW, top + stepH + 0.5f, paint)
            }
        }
    }
}
package rpt.tool.badpixelsearch.utils.view.stripes

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View


class RgbStripesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var stripeWidthPx: Int = 2
        set(value) {
            val clamped = value.coerceAtLeast(1)
            if (field != clamped) {
                field = clamped
                invalidate()
            }
        }

    private val colors = intArrayOf(
        Color.RED,
        Color.GREEN,
        Color.BLUE
    )

    private val paint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val midY = h * 0.5f
        val step = stripeWidthPx.toFloat()

        var x = 0f
        var colorIndex = 0
        while (x < w) {
            paint.color = colors[colorIndex % colors.size]
            canvas.drawRect(x, 0f, (x + step)
                .coerceAtMost(w), midY, paint)
            x += step
            colorIndex++
        }

        var y = midY
        colorIndex = 0
        while (y < h) {
            paint.color = colors[colorIndex % colors.size]
            canvas.drawRect(0f, y, w,
                (y + step).coerceAtMost(h), paint)
            y += step
            colorIndex++
        }
    }
}
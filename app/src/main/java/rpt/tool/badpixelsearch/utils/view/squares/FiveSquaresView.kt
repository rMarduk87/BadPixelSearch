package rpt.tool.badpixelsearch.utils.view.squares

import rpt.tool.badpixelsearch.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.min
import androidx.core.content.ContextCompat

class FiveSquaresView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var squareColor: Int = ContextCompat.getColor(context, R.color.color_121212)
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val squarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        squarePaint.color = squareColor

        val size = min(w, h) * 0.165f
        val marginX = w * 0.08f
        val topY = h * 0.12f
        val bottomY = h - topY - size
        val centerX = (w - size) * 0.5f
        val centerY = (h - size) * 0.5f

        canvas.drawRect(marginX, topY, marginX + size,
            topY + size, squarePaint)
        canvas.drawRect(w - marginX - size, topY, w - marginX,
            topY + size, squarePaint)
        canvas.drawRect(marginX, bottomY, marginX + size,
            bottomY + size, squarePaint)
        canvas.drawRect(w - marginX - size, bottomY, w -
                marginX, bottomY + size, squarePaint)
        canvas.drawRect(centerX, centerY, centerX + size,
            centerY + size, squarePaint)
    }
}

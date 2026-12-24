package rpt.tool.badpixelsearch.utils.view.circle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.min
import androidx.core.graphics.toColorInt

class ColorCirclesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var circleColor: Int = "#E5E7EB".toColorInt()
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        circlePaint.color = circleColor
        val radius = min(w, h) * 0.175f

        canvas.drawCircle(w * 0.775f, h * 0.165f, radius, circlePaint)
        canvas.drawCircle(w * 0.50f, h * 0.525f, radius, circlePaint)
        canvas.drawCircle(w * 0.225f, h * 0.895f, radius, circlePaint)
    }
}
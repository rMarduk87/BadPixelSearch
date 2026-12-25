package rpt.tool.badpixelsearch.utils.view.retention

import rpt.tool.badpixelsearch.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class ImageRetentionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class Phase {
        CHECKERBOARD,
        GRAY_CHECK
    }

    var phase: Phase = Phase.CHECKERBOARD
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    var columns: Int = 6
        set(value) {
            val clamped = value.coerceAtLeast(2)
            if (field != clamped) {
                field = clamped
                invalidate()
            }
        }

    var rows: Int = 6
        set(value) {
            val clamped = value.coerceAtLeast(2)
            if (field != clamped) {
                field = clamped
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

        when (phase) {
            Phase.CHECKERBOARD -> {
                val cellW = w / columns
                val cellH = h / rows
                for (r in 0 until rows) {
                    for (c in 0 until columns) {
                        paint.color = if ((r + c) % 2 == 0) {
                            ContextCompat.getColor(context, R.color.color_e2e8f0_2)
                        } else {
                            Color.BLACK
                        }
                        val left = c * cellW
                        val top = r * cellH
                        canvas.drawRect(left, top, left + cellW
                                + 0.5f, top + cellH + 0.5f, paint)
                    }
                }
            }

            Phase.GRAY_CHECK -> {
                paint.color = ContextCompat.getColor(context, R.color.color_737373)
                canvas.drawRect(0f, 0f, w, h, paint)
            }
        }
    }
}

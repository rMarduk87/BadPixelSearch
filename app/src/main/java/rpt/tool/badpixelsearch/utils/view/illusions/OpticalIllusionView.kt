package rpt.tool.badpixelsearch.utils.view.illusions

import rpt.tool.badpixelsearch.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class OpticalIllusionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class IllusionType {
        HERMANN_GRID,
        FRASER_SPIRAL,
        EBBINGHAUS_CIRCLES,
        CAFE_WALL,
        MULLER_LYER_LINES,
        OUCHI_RINGS
    }

    var illusionType: IllusionType = IllusionType.HERMANN_GRID
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val mortarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = androidx.core.content.ContextCompat.getColor(context, R.color.gray_80)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        when (illusionType) {
            IllusionType.HERMANN_GRID -> drawHermannGrid(canvas, w, h)
            IllusionType.FRASER_SPIRAL -> drawFraserSpiral(canvas, w, h)
            IllusionType.EBBINGHAUS_CIRCLES -> drawEbbinghausCircles(canvas, w, h)
            IllusionType.CAFE_WALL -> drawCafeWall(canvas, w, h)
            IllusionType.MULLER_LYER_LINES -> drawMullerLyerLines(canvas, w, h)
            IllusionType.OUCHI_RINGS -> drawOuchiRings(canvas, w, h)
        }
    }

    private fun drawHermannGrid(canvas: Canvas, w: Float, h: Float) {
        bgPaint.color = Color.BLACK
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val cols = 6
        val tile = w / cols
        val rows = (h / tile).toInt() + 1
        val gap = tile * 0.17f

        fgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.color_e2e8f0_2)
        for (r in 0..rows) {
            val y = r * tile
            canvas.drawRect(0f, y - gap * 0.5f, w, y + gap * 0.5f, fgPaint)
        }
        for (c in 0..cols) {
            val x = c * tile
            canvas.drawRect(x - gap * 0.5f, 0f, x + gap * 0.5f, h, fgPaint)
        }
    }

    private fun drawFraserSpiral(canvas: Canvas, w: Float, h: Float) {
        bgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.color_e2e8f0_2)
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val cx = w * 0.5f
        val cy = h * 0.5f
        val maxRadius = (min(w, h) * 0.48f).coerceAtLeast(hypotFallback(w, h) * 0.45f)
        val rings = 10
        val ringStep = maxRadius / rings
        val segments = 24

        strokePaint.strokeWidth = ringStep * 0.52f

        for (r in 1..rings) {
            val radius = r * ringStep
            val twist = (if (r % 2 == 0) 1f else -1f) * 10f
            val sweep = 360f / segments

            for (s in 0 until segments) {
                strokePaint.color = if (s % 2 == 0) Color.BLACK else Color.WHITE
                val startAngle = s * sweep + twist
                canvas.drawArc(
                    cx - radius,
                    cy - radius,
                    cx + radius,
                    cy + radius,
                    startAngle,
                    sweep * 0.92f,
                    false,
                    strokePaint
                )
            }
        }
    }

    private fun drawEbbinghausCircles(canvas: Canvas, w: Float, h: Float) {
        bgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.navy_midnight)
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val centerRadius = min(w, h) * 0.065f
        val topCenterY = h * 0.28f
        val bottomCenterY = h * 0.72f
        val cx = w * 0.5f

        fgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.color_38bdf8)
        canvas.drawCircle(cx, topCenterY, centerRadius, fgPaint)

        val smallOrbit = centerRadius * 2.2f
        val smallRadius = centerRadius * 0.34f
        fgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.color_e2e8f0)
        for (i in 0 until 8) {
            val angle = i * (2.0 * PI / 8.0)
            val x = cx + (cos(angle) * smallOrbit).toFloat()
            val y = topCenterY + (sin(angle) * smallOrbit).toFloat()
            canvas.drawCircle(x, y, smallRadius, fgPaint)
        }

        fgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.color_38bdf8)
        canvas.drawCircle(cx, bottomCenterY, centerRadius, fgPaint)

        val largeOrbit = centerRadius * 3.1f
        val largeRadius = centerRadius * 0.95f
        fgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.color_94a3b8)
        for (i in 0 until 6) {
            val angle = i * (2.0 * PI / 6.0)
            val x = cx + (cos(angle) * largeOrbit).toFloat()
            val y = bottomCenterY + (sin(angle) * largeOrbit).toFloat()
            canvas.drawCircle(x, y, largeRadius, fgPaint)
        }
    }

    private fun drawCafeWall(canvas: Canvas, w: Float, h: Float) {
        bgPaint.color = Color.WHITE
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val rows = 14
        val rowH = h / rows
        val brickW = w / 7f
        val shifts = floatArrayOf(0f, 0.25f, 0.5f, 0.25f)

        for (r in 0 until rows) {
            val top = r * rowH
            val bottom = top + rowH
            val shift = shifts[r % shifts.size] * brickW

            var x = -brickW + shift
            var isBlack = true
            while (x < w + brickW) {
                fgPaint.color = if (isBlack) Color.BLACK else Color.WHITE
                canvas.drawRect(x, top, x + brickW, bottom, fgPaint)
                isBlack = !isBlack
                x += brickW
            }
            canvas.drawRect(0f, bottom - 3f, w, bottom + 3f, mortarPaint)
        }
    }

    private fun drawMullerLyerLines(canvas: Canvas, w: Float, h: Float) {
        bgPaint.color = androidx.core.content.ContextCompat.getColor(context, R.color.navy_midnight)
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val pairs = 4
        val sectionH = h / pairs
        val marginX = w * 0.18f
        val wingLen = min(w, h) * 0.065f

        strokePaint.color = Color.WHITE
        strokePaint.strokeWidth = 6f

        for (i in 0 until pairs) {
            val y = sectionH * (i + 0.5f)
            val inward = i % 2 == 0
            val startX = marginX
            val endX = w - marginX

            canvas.drawLine(startX, y, endX, y, strokePaint)

            val dirStart = if (inward) 1f else -1f
            canvas.drawLine(startX, y, startX + wingLen * dirStart, y - wingLen, strokePaint)
            canvas.drawLine(startX, y, startX + wingLen * dirStart, y + wingLen, strokePaint)

            val dirEnd = if (inward) -1f else 1f
            canvas.drawLine(endX, y, endX + wingLen * dirEnd, y - wingLen, strokePaint)
            canvas.drawLine(endX, y, endX + wingLen * dirEnd, y + wingLen, strokePaint)
        }
    }

    private fun drawOuchiRings(canvas: Canvas, w: Float, h: Float) {
        bgPaint.color = Color.WHITE
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val cell = w / 16f
        val rows = (h / cell).toInt() + 1
        val cols = 16

        fgPaint.color = Color.BLACK
        for (r in 0..rows) {
            for (c in 0..cols) {
                if ((r + c) % 2 == 0) {
                    canvas.drawRect(c * cell, r * cell, (c + 1) * cell, (r + 1) * cell, fgPaint)
                }
            }
        }

        val cx = w * 0.5f
        val cy = h * 0.5f
        val ringRadius = min(w, h) * 0.30f
        val ringCell = cell * 0.85f

        canvas.save()
        canvas.clipPath(android.graphics.Path().apply {
            addCircle(cx, cy, ringRadius, android.graphics.Path.Direction.CW)
        })
        bgPaint.color = Color.WHITE
        canvas.drawRect(cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius, bgPaint)

        val startR = ((cy - ringRadius) / ringCell).toInt() - 1
        val endR = ((cy + ringRadius) / ringCell).toInt() + 1
        val startC = ((cx - ringRadius) / ringCell).toInt() - 1
        val endC = ((cx + ringRadius) / ringCell).toInt() + 1

        for (r in startR..endR) {
            for (c in startC..endC) {
                if ((r + c) % 2 == 0) {
                    canvas.drawRect(
                        c * ringCell,
                        r * ringCell,
                        (c + 1) * ringCell,
                        (r + 1) * ringCell,
                        fgPaint
                    )
                }
            }
        }
        canvas.restore()
    }

    private fun hypotFallback(w: Float, h: Float): Float = kotlin.math.hypot(w, h)
}

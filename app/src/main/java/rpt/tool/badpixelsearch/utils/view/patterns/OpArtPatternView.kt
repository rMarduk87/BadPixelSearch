package rpt.tool.badpixelsearch.utils.view.patterns

import rpt.tool.badpixelsearch.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin

class OpArtPatternView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    enum class PatternType {
        PINWHEEL,
        DENSITY_WAVES,
        INTERLOCKED_WAVES,
        CONCENTRIC_DIAMONDS,
        WARPED_STRIPES,
        RADIAL_MOIRE
    }

    var patternType: PatternType = PatternType.PINWHEEL
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = androidx.core.content.ContextCompat.getColor(context, R.color.color_e2e8f0_2)
    }

    private val fgFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.BLACK
    }

    private val fgStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.BLACK
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val path = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        when (patternType) {
            PatternType.PINWHEEL -> drawPinwheel(canvas, w, h)
            PatternType.DENSITY_WAVES -> drawDensityWaves(canvas, w, h)
            PatternType.INTERLOCKED_WAVES -> drawInterlockedWaves(canvas, w, h)
            PatternType.CONCENTRIC_DIAMONDS -> drawConcentricDiamonds(canvas, w, h)
            PatternType.WARPED_STRIPES -> drawWarpedStripes(canvas, w, h)
            PatternType.RADIAL_MOIRE -> drawRadialMoire(canvas, w, h)
        }
    }

    private fun drawPinwheel(canvas: Canvas, w: Float, h: Float) {
        val cols = 6
        val cell = w / cols
        val rows = (h / cell).toInt() + 2
        val half = cell * 0.5f

        for (r in -1 until rows) {
            for (c in -1..cols) {
                val cx = c * cell + half
                val cy = r * cell + half

                canvas.save()
                canvas.translate(cx, cy)
                for (i in 0 until 4) {
                    canvas.rotate(90f)
                    path.reset()
                    path.moveTo(0f, 0f)
                    path.quadTo(half * 0.85f, -half * 0.25f, half, -half)
                    path.lineTo(0f, -half)
                    path.close()
                    canvas.drawPath(path, fgFillPaint)
                }
                canvas.restore()
            }
        }
    }

    private fun drawDensityWaves(canvas: Canvas, w: Float, h: Float) {
        val rows = 28
        val rowH = h / rows
        val cols = 13
        val colW = w / cols

        for (r in -1..rows) {
            val y = r * rowH
            val shift = if (r % 2 == 0) 0f else colW * 0.5f
            for (c in -1..cols) {
                val x = c * colW + shift
                val normDist = abs((x - w * 0.5f) / (w * 0.5f)).coerceIn(0f, 1f)
                val thickness = (1f - normDist * 0.82f)
                val radiusX = colW * (0.34f + 0.36f * thickness)
                val radiusY = rowH * (0.45f + 0.35f * thickness)

                path.reset()
                path.moveTo(x - radiusX, y + radiusY * 0.6f)
                path.quadTo(x, y - radiusY * (0.4f + 0.7f * thickness), x + radiusX, y + radiusY * 0.6f)
                path.quadTo(x, y + radiusY * 0.15f, x - radiusX, y + radiusY * 0.6f)
                path.close()
                canvas.drawPath(path, fgFillPaint)
            }
        }
    }

    private fun drawInterlockedWaves(canvas: Canvas, w: Float, h: Float) {
        val cols = 6
        val cellW = w / cols
        val cellH = cellW * 0.95f
        val rows = (h / cellH).toInt() + 3

        fgStrokePaint.strokeWidth = cellW * 0.24f

        for (r in -1..rows) {
            val baseY = r * cellH
            for (c in -1..cols) {
                val x = c * cellW
                path.reset()
                path.moveTo(x, baseY)
                path.cubicTo(
                    x + cellW * 0.25f, baseY - cellH * 0.65f,
                    x + cellW * 0.75f, baseY - cellH * 0.65f,
                    x + cellW, baseY
                )
                canvas.drawPath(path, fgStrokePaint)

                path.reset()
                path.moveTo(x, baseY + cellH * 0.5f)
                path.cubicTo(
                    x + cellW * 0.25f, baseY + cellH * 1.15f,
                    x + cellW * 0.75f, baseY + cellH * 1.15f,
                    x + cellW, baseY + cellH * 0.5f
                )
                canvas.drawPath(path, fgStrokePaint)
            }
        }
    }

    private fun drawConcentricDiamonds(canvas: Canvas, w: Float, h: Float) {
        val cols = 2
        val cellW = w / cols
        val cellH = cellW * 1.45f
        val rows = (h / cellH).toInt() + 3
        val rings = 5

        fgStrokePaint.strokeWidth = max(4f, cellW * 0.045f)

        for (r in -1..rows) {
            val offsetX = if (r % 2 == 0) 0f else cellW * 0.5f
            val cy = r * cellH * 0.5f
            for (c in -1..cols) {
                val cx = c * cellW + offsetX
                for (k in 1..rings) {
                    val scale = k.toFloat() / rings
                    val rx = cellW * 0.52f * scale
                    val ry = cellH * 0.52f * scale

                    path.reset()
                    path.moveTo(cx, cy - ry)
                    path.lineTo(cx + rx, cy)
                    path.lineTo(cx, cy + ry)
                    path.lineTo(cx - rx, cy)
                    path.close()
                    canvas.drawPath(path, fgStrokePaint)
                }
            }
        }
    }

    private fun drawWarpedStripes(canvas: Canvas, w: Float, h: Float) {
        val stripeCount = 18
        val step = w / stripeCount
        val yStep = 18f

        for (i in 0 until stripeCount step 2) {
            val xLeftBase = i * step
            val xRightBase = (i + 1) * step

            path.reset()
            var y = 0f
            var first = true
            while (y <= h + yStep) {
                val ny = y / h
                val wave = (
                        sin(ny * PI * 3.0 + i * 0.45) * 18.0 +
                                cos(ny * PI * 5.0 - i * 0.25) * 8.0
                        ) * (0.4 + 0.6 * exp(-((ny - 0.55) * 2.5).let { it * it }))
                val x = (xLeftBase + wave).toFloat()
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                y += yStep
            }

            y = h
            while (y >= -yStep) {
                val ny = y / h
                val wave = (
                        sin(ny * PI * 3.0 + (i + 1) * 0.45) * 18.0 +
                                cos(ny * PI * 5.0 - (i + 1) * 0.25) * 8.0
                        ) * (0.4 + 0.6 * exp(-((ny - 0.55) * 2.5).let { it * it }))
                val x = (xRightBase + wave).toFloat()
                path.lineTo(x, y)
                y -= yStep
            }

            path.close()
            canvas.drawPath(path, fgFillPaint)
        }
    }

    private fun drawRadialMoire(canvas: Canvas, w: Float, h: Float) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = max(w, h) * 0.9f
        val sectors = 48
        val sweep = 360f / sectors

        for (i in 0 until sectors step 2) {
            val startAngle = i * sweep
            canvas.drawArc(
                cx - radius,
                cy - radius,
                cx + radius,
                cy + radius,
                startAngle,
                sweep,
                true,
                fgFillPaint
            )
        }
    }
}

package rpt.tool.badpixelsearch.utils.view.twod

import rpt.tool.badpixelsearch.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Choreographer
import android.view.View
import kotlin.math.min
import androidx.core.content.ContextCompat

class FluidMotionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs), Choreographer.FrameCallback {

    private data class MotionSquare(
        var x: Float,
        val yFraction: Float,
        val speedPxPerSec: Float,
        val size: Float,
        val color: Int
    )

    var onFpsUpdated: ((fps: Int) -> Unit)? = null

    private val squarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }


    private val squares = mutableListOf<MotionSquare>()
    private var lastFrameTimeNanos = 0L
    private var fpsAccumTimeNanos = 0L
    private var fpsFrameCount = 0
    private var isAnimating = false
    private var initialized = false

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        val size = (min(w, h) * 0.17f).coerceAtLeast(64f)
        val speed = w * 0.22f

        if (!initialized) {
            squares.clear()
            squares += MotionSquare(w * 0.44f, 0.28f, speed, size,
                ContextCompat.getColor(context, R.color.blue_pale_1))
            squares += MotionSquare(w * 0.68f, 0.46f, speed, size,
                ContextCompat.getColor(context, R.color.blue_pale_2))
            squares += MotionSquare(w * 0.18f, 0.66f, speed, size,
                ContextCompat.getColor(context, R.color.blue_pale_3))
            initialized = true
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startAnimation()
    }

    override fun onDetachedFromWindow() {
        stopAnimation()
        super.onDetachedFromWindow()
    }

    fun startAnimation() {
        if (isAnimating) return
        isAnimating = true
        lastFrameTimeNanos = 0L
        fpsAccumTimeNanos = 0L
        fpsFrameCount = 0
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stopAnimation() {
        isAnimating = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!isAnimating) return

        if (lastFrameTimeNanos != 0L) {
            val dtNanos = (frameTimeNanos - lastFrameTimeNanos).coerceAtMost(
                100_000_000L)
            val dtSec = dtNanos / 1_000_000_000f
            updateSquares(dtSec)
            invalidate()

            fpsAccumTimeNanos += dtNanos
            fpsFrameCount++
            if (fpsAccumTimeNanos >= 500_000_000L) {
                val fps = ((fpsFrameCount * 1_000_000_000.0) / fpsAccumTimeNanos).toInt()
                    .coerceAtLeast(1)
                onFpsUpdated?.invoke(fps)
                fpsAccumTimeNanos = 0L
                fpsFrameCount = 0
            }
        }

        lastFrameTimeNanos = frameTimeNanos
        Choreographer.getInstance().postFrameCallback(this)
    }

    private fun updateSquares(dtSec: Float) {
        val w = width.toFloat()
        if (w <= 0f) return

        for (s in squares) {
            s.x += s.speedPxPerSec * dtSec
            if (s.x > w) {
                s.x -= (w + s.size)
            } else if (s.x + s.size < 0f) {
                s.x += (w + s.size)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        for (s in squares) {
            squarePaint.color = s.color
            val top = h * s.yFraction - s.size * 0.5f
            val left = s.x
            canvas.drawRect(left, top, left + s.size, top + s.size, squarePaint)
            if (left + s.size > w) {
                val wrappedLeft = left - (w + s.size)
                canvas.drawRect(wrappedLeft, top, wrappedLeft + s.size,
                    top + s.size, squarePaint)
            }
        }
    }
}

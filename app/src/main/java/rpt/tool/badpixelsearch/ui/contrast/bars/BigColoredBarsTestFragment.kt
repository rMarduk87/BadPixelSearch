package rpt.tool.badpixelsearch.ui.contrast.bars

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.FragmentBigColoredBarsBinding
import kotlin.math.abs

class BigColoredBarsTestFragment : BaseFragment<FragmentBigColoredBarsBinding>(
    FragmentBigColoredBarsBinding::inflate
) {

    private enum class BarMode {
        GRAYSCALE,
        RED,
        GREEN,
        BLUE,
        MAGENTA,
        YELLOW,
        MULTICOLOR
    }

    private val modes = BarMode.entries
    private var currentIndex = 0
    private var isNavigatingAway = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(R.string.big_colored_bars),
            trackTestCompletion = true
        )

        hideSystemBars()

        val gestureDetector = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    advanceOrFinish()
                    return true
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    if (e1 == null) return false
                    val dx = e2.x - e1.x
                    val dy = e2.y - e1.y
                    // Scrolling (swipe) verso destra
                    if (dx > 120f && abs(dx) > abs(dy) && abs(velocityX) > 80f) {
                        advanceOrFinish()
                        return true
                    }
                    return false
                }
            }
        )

        val touchListener = View.OnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                v.performClick()
            }
            gestureDetector.onTouchEvent(event)
            true
        }

        binding.mainLayout.setOnTouchListener(touchListener)
        binding.levelsContainer.setOnTouchListener(touchListener)

        currentIndex = 0
        renderCurrentMode()
    }

    override fun onDestroyView() {
        showSystemBars()
        super.onDestroyView()
    }

    private fun advanceOrFinish() {
        if (isNavigatingAway) return
        if (currentIndex < modes.lastIndex) {
            currentIndex++
            renderCurrentMode()
        } else {
            isNavigatingAway = true
            findNavController().popBackStack()
        }
    }

    private fun renderCurrentMode() {
        val colors = getColorsForMode(modes[currentIndex])
        val container = binding.levelsContainer
        container.removeAllViews()

        val bandCount = colors.size
        for (color in colors) {
            val band = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f / bandCount
                )
                setBackgroundColor(color)
                isClickable = false
                isFocusable = false
            }
            container.addView(band)
        }
    }

    private fun getColorsForMode(mode: BarMode): IntArray {
        val steps = 7
        return when (mode) {
            BarMode.GRAYSCALE -> IntArray(steps) { i ->
                val v = (224 - i * 32).coerceAtLeast(16)
                Color.rgb(v, v, v)
            }
            BarMode.RED -> IntArray(steps) { i ->
                val r = (235 - i * 30).coerceAtLeast(24)
                Color.rgb(r, 0, 0)
            }
            BarMode.GREEN -> IntArray(steps) { i ->
                val g = (235 - i * 30).coerceAtLeast(24)
                Color.rgb(0, g, 0)
            }
            BarMode.BLUE -> IntArray(steps) { i ->
                val b = (235 - i * 30).coerceAtLeast(24)
                Color.rgb(0, 0, b)
            }
            BarMode.MAGENTA -> IntArray(steps) { i ->
                val c = (235 - i * 30).coerceAtLeast(24)
                Color.rgb(c, 0, c)
            }
            BarMode.YELLOW -> IntArray(steps) { i ->
                val c = (235 - i * 30).coerceAtLeast(24)
                Color.rgb(c, c, 0)
            }
            BarMode.MULTICOLOR -> intArrayOf(
                Color.rgb(224, 224, 224), // grigio chiaro / bianco
                Color.rgb(235, 235, 0),   // giallo
                Color.rgb(0, 220, 220),   // ciano
                Color.rgb(0, 225, 0),     // verde
                Color.rgb(225, 0, 225),   // magenta
                Color.rgb(225, 0, 0),     // rosso
                Color.rgb(0, 0, 225)      // blu
            )
        }
    }

    private fun hideSystemBars() {
        val window = requireActivity().window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun showSystemBars() {
        val window = requireActivity().window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.systemBars())
    }
}
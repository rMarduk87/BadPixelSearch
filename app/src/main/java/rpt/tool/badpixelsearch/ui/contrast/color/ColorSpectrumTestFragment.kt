package rpt.tool.badpixelsearch.ui.contrast.color

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.R
import kotlin.math.abs
import rpt.tool.badpixelsearch.databinding.FragmentColorSpectrumBinding

class ColorSpectrumTestFragment : BaseFragment<FragmentColorSpectrumBinding>(
    FragmentColorSpectrumBinding::inflate
) {

    private val spectra: List<IntArray> = listOf(

        intArrayOf(
            Color.rgb(220, 0, 0),
            Color.rgb(235, 165, 0),
            Color.rgb(0, 215, 75),
            Color.rgb(0, 195, 225),
            Color.rgb(20, 40, 210),
            Color.rgb(95, 10, 175),
            Color.rgb(215, 70, 235)
        ),

        intArrayOf(
            Color.rgb(225, 0, 0),
            Color.rgb(235, 110, 0),
            Color.rgb(235, 210, 0),
            Color.rgb(65, 225, 0)
        ),

        intArrayOf(
            Color.rgb(0, 230, 30),
            Color.rgb(0, 190, 155),
            Color.rgb(0, 120, 220),
            Color.rgb(0, 20, 215)
        ),

        intArrayOf(
            Color.rgb(0, 15, 220),
            Color.rgb(105, 10, 185),
            Color.rgb(195, 10, 105),
            Color.rgb(230, 0, 20)
        )
    )

    private var currentIndex = 0
    private var isNavigatingAway = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(R.string.color_spectrum),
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

        binding.rootContainer.setOnTouchListener(touchListener)
        binding.spectrumView.setOnTouchListener(touchListener)

        currentIndex = 0
        renderSpectrum()
    }

    override fun onDestroyView() {
        showSystemBars()
        super.onDestroyView()
    }

    private fun advanceOrFinish() {
        if (isNavigatingAway) return
        if (currentIndex < spectra.lastIndex) {
            currentIndex++
            renderSpectrum()
        } else {
            isNavigatingAway = true
            findNavController().popBackStack()
        }
    }

    private fun renderSpectrum() {
        val drawable = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            spectra[currentIndex]
        ).apply {
            gradientType = GradientDrawable.LINEAR_GRADIENT
        }
        binding.spectrumView.background = drawable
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
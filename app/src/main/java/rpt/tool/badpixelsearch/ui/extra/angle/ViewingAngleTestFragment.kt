package rpt.tool.badpixelsearch.ui.extra.angle

import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentViewingAngleBinding
import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.annotation.StringRes
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.R
import kotlin.math.abs
import androidx.core.content.ContextCompat

class ViewingAngleTestFragment : BaseFragment<FragmentViewingAngleBinding>(
    FragmentViewingAngleBinding::inflate
) {

    private data class ColorStep(
        @StringRes val labelRes: Int,
        val color: Int
    )

    private val steps = listOf(
        ColorStep(R.string.color_white, ContextCompat.getColor(requireContext(), R.color.color_e2e8f0_2)),
        ColorStep(R.string.color_black, Color.BLACK),
        ColorStep(R.string.color_red, Color.RED),
        ColorStep(R.string.color_green, Color.GREEN),
        ColorStep(R.string.color_blue, Color.BLUE),
        ColorStep(R.string.color_cyan, Color.CYAN),
        ColorStep(R.string.color_magenta, Color.MAGENTA),
        ColorStep(R.string.color_yellow, Color.YELLOW)
    )

    private var currentIndex = 0
    private var isNavigatingAway = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            "",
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
        binding.circlesView.setOnTouchListener(touchListener)

        currentIndex = 0
        renderStep()
    }

    override fun onDestroyView() {
        showSystemBars()
        super.onDestroyView()
    }

    private fun advanceOrFinish() {
        if (isNavigatingAway) return
        if (currentIndex < steps.lastIndex) {
            currentIndex++
            renderStep()
        } else {
            isNavigatingAway = true
            findNavController().popBackStack()
        }
    }

    private fun renderStep() {
        val step = steps[currentIndex]
        binding.circlesView.circleColor = step.color
        binding.tvColorLabel.text = getString(step.labelRes)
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
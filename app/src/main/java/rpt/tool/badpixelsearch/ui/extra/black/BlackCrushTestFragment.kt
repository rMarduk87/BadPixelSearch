package rpt.tool.badpixelsearch.ui.extra.black

import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentBlackCrushBinding
import android.annotation.SuppressLint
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
import rpt.tool.badpixelsearch.utils.view.shadow.ShadowStepsView

import kotlin.math.abs

class BlackCrushTestFragment :
    BaseFragment<FragmentBlackCrushBinding>(FragmentBlackCrushBinding::inflate) {

    private data class Step(
        @StringRes val titleRes: Int,
        val mode: ShadowStepsView.Mode
    )

    private val steps = listOf(
        Step(R.string.shadow_vertical_low, ShadowStepsView.Mode.VERTICAL_LOW),
        Step(R.string.shadow_vertical_full, ShadowStepsView.Mode.VERTICAL_FULL),
        Step(R.string.shadow_horizontal_low, ShadowStepsView.Mode.HORIZONTAL_LOW),
        Step(R.string.shadow_horizontal_full, ShadowStepsView.Mode.HORIZONTAL_FULL)
    )

    private var currentIndex = 0
    private var isNavigatingAway = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(steps.first().titleRes),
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
        binding.shadowStepsView.setOnTouchListener(touchListener)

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
        binding.shadowStepsView.mode = step.mode
        binding.toolbar.menuTitle.text = getString(step.titleRes)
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

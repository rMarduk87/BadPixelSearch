package rpt.tool.badpixelsearch.ui.contrast.patterns

import android.os.Bundle
import android.view.View
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentVisualPatternsBinding
import android.annotation.SuppressLint
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.utils.view.patterns.OpArtPatternView
import kotlin.math.abs

class VisualPatternsTestFragment : BaseFragment<FragmentVisualPatternsBinding>(
    FragmentVisualPatternsBinding::inflate
) {

    private val patterns = OpArtPatternView.PatternType.entries
    private var currentIndex = 0
    private var isNavigatingAway = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(R.string.visual_patterns),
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
        binding.patternView.setOnTouchListener(touchListener)

        currentIndex = 0
        binding.patternView.patternType = patterns[currentIndex]
    }

    override fun onDestroyView() {
        showSystemBars()
        super.onDestroyView()
    }

    private fun advanceOrFinish() {
        if (isNavigatingAway) return
        if (currentIndex < patterns.lastIndex) {
            currentIndex++
            binding.patternView.patternType = patterns[currentIndex]
        } else {
            isNavigatingAway = true
            findNavController().popBackStack()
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
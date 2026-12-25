package rpt.tool.badpixelsearch.ui.extra.fluid

import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentFluidMotionBinding
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.R
import kotlin.math.abs

class FluidMotionTestFragment :
    BaseFragment<FragmentFluidMotionBinding>(FragmentFluidMotionBinding::inflate) {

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

        binding.fluidMotionView.onFpsUpdated = { fps ->
            binding.tvFpsBadge.text = getString(R.string.fps_format, fps)
        }

        val gestureDetector = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    finishTest()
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
                        finishTest()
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
        binding.fluidMotionView.setOnTouchListener(touchListener)
    }

    override fun onResume() {
        super.onResume()
        binding.fluidMotionView.startAnimation()
    }

    override fun onPause() {
        binding.fluidMotionView.stopAnimation()
        super.onPause()
    }

    override fun onDestroyView() {
        showSystemBars()
        super.onDestroyView()
    }

    private fun finishTest() {
        if (isNavigatingAway) return
        isNavigatingAway = true
        findNavController().popBackStack()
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
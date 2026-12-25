package rpt.tool.badpixelsearch.ui.extra.ghosting

import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentGhostingBinding
import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.utils.view.retention.ImageRetentionView
import kotlin.math.abs

class GhostingTestFragment :
    BaseFragment<FragmentGhostingBinding>(FragmentGhostingBinding::inflate) {

    private val handler = Handler(Looper.getMainLooper())
    private var currentPhase = ImageRetentionView.Phase.CHECKERBOARD
    private var isNavigatingAway = false

    private val switchToGrayRunnable = Runnable {
        if (isAdded && !isNavigatingAway) {
            showGrayPhase()
        }
    }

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
        binding.retentionView.setOnTouchListener(touchListener)

        showCheckerboardPhase()
        handler.postDelayed(switchToGrayRunnable, WAIT_DURATION_MS)
    }

    override fun onDestroyView() {
        handler.removeCallbacks(switchToGrayRunnable)
        showSystemBars()
        super.onDestroyView()
    }

    private fun showCheckerboardPhase() {
        currentPhase = ImageRetentionView.Phase.CHECKERBOARD
        binding.retentionView.phase = currentPhase
        binding.tvPromptBadge.text = getString(R.string.retention_wait_then_gray)
    }

    private fun showGrayPhase() {
        handler.removeCallbacks(switchToGrayRunnable)
        currentPhase = ImageRetentionView.Phase.GRAY_CHECK
        binding.retentionView.phase = currentPhase
        binding.tvPromptBadge.text = getString(R.string.retention_any_retained_image)
    }

    private fun advanceOrFinish() {
        if (isNavigatingAway) return
        if (currentPhase == ImageRetentionView.Phase.CHECKERBOARD) {
            showGrayPhase()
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

    companion object {
        private const val WAIT_DURATION_MS = 5_000L
    }
}
package rpt.tool.badpixelsearch.ui.extra.light

import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentLightBleedBinding
import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import androidx.annotation.StringRes
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.ImageViewCompat
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.R
import kotlin.math.abs
import androidx.core.content.ContextCompat

class LightBleedTestFragment :
    BaseFragment<FragmentLightBleedBinding>(FragmentLightBleedBinding::inflate) {

    private data class Step(
        @StringRes val titleRes: Int,
        val color: Int,
        val isLightStep: Boolean = false
    )

    private val steps = listOf(
        Step(R.string.level_1, ContextCompat.getColor(requireContext(), R.color.color_080808)),
        Step(R.string.level_2, ContextCompat.getColor(requireContext(), R.color.color_0e0e0e)),
        Step(R.string.level_3, ContextCompat.getColor(requireContext(), R.color.color_151515)),
        Step(R.string.color_red, Color.RED),
        Step(R.string.color_green, Color.GREEN),
        Step(R.string.color_blue, Color.BLUE),
        Step(R.string.color_magenta, Color.MAGENTA),
        Step(R.string.color_cyan, Color.CYAN),
        Step(R.string.color_yellow, Color.YELLOW),
        Step(R.string.color_white, Color.WHITE, isLightStep = false)
    )

    private var currentIndex = 0
    private var isNavigatingAway = false
    private var defaultTitleColor: Int = Color.WHITE
    private var defaultBackTint: ColorStateList? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(steps.first().titleRes),
            trackTestCompletion = true
        )

        defaultTitleColor = binding.toolbar.menuTitle.currentTextColor
        defaultBackTint = (binding.toolbar.btnBack as? ImageView)?.let {
            ImageViewCompat.getImageTintList(it)
        }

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
        binding.squaresView.setOnTouchListener(touchListener)

        currentIndex = 0
        renderStep()
    }

    override fun onDestroyView() {
        updateToolbarContrast(isLight = false)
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
        binding.squaresView.squareColor = step.color
        binding.toolbar.menuTitle.text = getString(step.titleRes)
        updateToolbarContrast(step.isLightStep)
    }

    private fun updateToolbarContrast(isLight: Boolean) {
        val contrastColor = if (isLight) {
            ContextCompat.getColor(requireContext(), R.color.black)
        } else {
            defaultTitleColor
        }
        binding.toolbar.menuTitle.setTextColor(contrastColor)
        (binding.toolbar.btnBack as? ImageView)?.let { backIcon ->
            val tint = if (isLight) {
                ColorStateList.valueOf(contrastColor)
            } else {
                defaultBackTint ?: ColorStateList.valueOf(contrastColor)
            }
            ImageViewCompat.setImageTintList(backIcon, tint)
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
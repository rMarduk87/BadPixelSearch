package rpt.tool.badpixelsearch.ui.extra.menu

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import rpt.com.base.navigation.safeNavController
import rpt.com.base.navigation.safeNavigate
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.TestsMenuSixBinding
import rpt.tool.badpixelsearch.ui.color.menu.ColorTestMenuFragmentDirections
import rpt.tool.badpixelsearch.ui.wiki.TestGuidelinesDialogFragment
import rpt.tool.badpixelsearch.utils.managers.SharedPreferencesManager

class ExtraTestMenuFragment : BaseFragment<TestsMenuSixBinding>(TestsMenuSixBinding::inflate,
    false) {

    companion object {
        private const val PULSE_DURATION = 2500L
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(binding.toolbar.btnBack, binding.toolbar.menuTitle,
            getString(R.string.extra_tests))

        binding.iconAnimated.setImageResource(R.drawable.ic_extra)

        binding.text1.text = requireContext().getString(R.string.rgb_layout)
        binding.text2.text = requireContext().getString(R.string.viewing_angle)
        binding.text3.text = requireContext().getString(R.string.fluid_motion)
        binding.text4.text = requireContext().getString(R.string.light_bleed)
        binding.text5.text = requireContext().getString(R.string.black_crush)
        binding.text6.text = requireContext().getString(R.string.ghosting)

        setupNumbers()

        ObjectAnimator.ofFloat(binding.iconAnimated, "alpha", 1f,
            0f).apply {
            duration = PULSE_DURATION
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }

        binding.option1.setOnClickListener{
            executeWithSound {
                binding.touch1.visibility = View.VISIBLE
                SharedPreferencesManager.rgbLayout = true
                SharedPreferencesManager.typeMode = 0
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ExtraTestMenuFragmentDirections
                        .actionExtraMenuFragmentToRgbLayoutFragment()
                )
            }
        }

        binding.option2.setOnClickListener {
            executeWithSound {
                binding.touch2.visibility = View.VISIBLE
                SharedPreferencesManager.viewAngle = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ExtraTestMenuFragmentDirections
                        .actionExtraMenuFragmentToViewingAngleFragment()
                )
            }
        }

        binding.option3.setOnClickListener {
            executeWithSound {
                binding.touch3.visibility = View.VISIBLE
                SharedPreferencesManager.fluidMotion = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ExtraTestMenuFragmentDirections
                        .actionExtraMenuFragmentToFluidMotionFragment()
                    )
            }
        }

        binding.option4.setOnClickListener {
            executeWithSound {
                binding.touch4.visibility = View.VISIBLE
                SharedPreferencesManager.lightBleed = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ExtraTestMenuFragmentDirections.
                    actionExtraMenuFragmentToLightBleedFragment()
                )
            }
        }

        binding.option5.setOnClickListener {
            executeWithSound {
                binding.touch5.visibility = View.VISIBLE
                SharedPreferencesManager.blackCrush = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ExtraTestMenuFragmentDirections
                        .actionExtraMenuFragmentToBlackCrushFragment()
                )
            }
        }

        binding.option6.setOnClickListener {
            executeWithSound {
                binding.touch6.visibility = View.VISIBLE
                SharedPreferencesManager.ghosting = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ExtraTestMenuFragmentDirections
                        .actionExtraMenuFragmentToGhostingFragment())
            }
        }

        binding.toolbar.wikiTitle.setOnClickListener {
            TestGuidelinesDialogFragment.show(
                fragmentManager = childFragmentManager,
                sectionTitle = getString(R.string.extra_tests),
                bodyText = getString(R.string.guidelines_extra_tests)
            )
        }
    }

    private fun setupNumbers() {
        if (SharedPreferencesManager.rgbLayout) {
            binding.touch1.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.viewAngle) {
            binding.touch2.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.fluidMotion) {
            binding.touch3.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.lightBleed) {
            binding.touch4.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.blackCrush) {
            binding.touch5.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.ghosting) {
            binding.touch6.visibility = View.VISIBLE
        }
    }

    private fun executeWithSound(action: () -> Unit) {
        if (SharedPreferencesManager.sound) {
            try {
                val mediaPlayer = MediaPlayer.create(requireContext(),
                    R.raw.click_sound)
                mediaPlayer?.setOnCompletionListener {
                    it.release()
                }
                mediaPlayer?.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        action()
    }
}
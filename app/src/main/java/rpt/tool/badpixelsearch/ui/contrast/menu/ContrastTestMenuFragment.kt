package rpt.tool.badpixelsearch.ui.contrast.menu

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

class ContrastTestMenuFragment : BaseFragment<TestsMenuSixBinding>(TestsMenuSixBinding::inflate,
    false) {

    companion object {
        private const val PULSE_DURATION = 2500L
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(binding.toolbar.btnBack, binding.toolbar.menuTitle,
            getString(R.string.contrast_tests))

        binding.iconAnimated.setImageResource(R.drawable.ic_contrast)

        binding.text1.text = requireContext().getString(R.string.big_colored_bars)
        binding.text2.text = requireContext().getString(R.string.color_spectrum)
        binding.text3.text = requireContext().getString(R.string.animal_pictures)
        binding.text4.text = requireContext().getString(R.string.flower_pictures)
        binding.text5.text = requireContext().getString(R.string.visual_patterns)
        binding.text6.text = requireContext().getString(R.string.optical_illusions)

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
                SharedPreferencesManager.bigColoredBars = true
                SharedPreferencesManager.typeMode = 0
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ContrastTestMenuFragmentDirections
                        .actionContrastMenuFragmentToBigColoredBarsFragment()
                )
            }
        }

        binding.option2.setOnClickListener {
            executeWithSound {
                binding.touch2.visibility = View.VISIBLE
                SharedPreferencesManager.colorSpectrum = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ContrastTestMenuFragmentDirections
                        .actionContrastMenuFragmentToColorSpectrumFragment()
                )
            }
        }

        binding.option3.setOnClickListener {
            executeWithSound {
                binding.touch3.visibility = View.VISIBLE
                SharedPreferencesManager.animalPictures = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ContrastTestMenuFragmentDirections
                        .actionContrastMenuFragmentToAnimalPicturesFragment())
            }
        }

        binding.option4.setOnClickListener {
            executeWithSound {
                binding.touch4.visibility = View.VISIBLE
                SharedPreferencesManager.flowerPictures = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ContrastTestMenuFragmentDirections
                        .actionContrastMenuFragmentToFlowerPicturesFragment()
                )
            }
        }

        binding.option5.setOnClickListener {
            executeWithSound {
                binding.touch5.visibility = View.VISIBLE
                SharedPreferencesManager.visualPatterns = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ContrastTestMenuFragmentDirections
                        .actionContrastMenuFragmentToVisualPatternsFragment())
            }
        }

        binding.option6.setOnClickListener {
            executeWithSound {
                binding.touch6.visibility = View.VISIBLE
                SharedPreferencesManager.opticalIllusion = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    ContrastTestMenuFragmentDirections
                        .actionContrastMenuFragmentToOpticalIllusionFragment())
            }
        }

        binding.toolbar.wikiTitle.setOnClickListener {
            TestGuidelinesDialogFragment.show(
                fragmentManager = childFragmentManager,
                sectionTitle = getString(R.string.contrast_tests),
                bodyText = getString(R.string.guidelines_contrast_tests)
            )
        }
    }

    private fun setupNumbers() {
        if (SharedPreferencesManager.bigColoredBars) {
            binding.touch1.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.colorSpectrum) {
            binding.touch2.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.animalPictures) {
            binding.touch3.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.flowerPictures) {
            binding.touch4.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.visualPatterns) {
            binding.touch5.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.opticalIllusion) {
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
package rpt.tool.badpixelsearch.ui.animation.menu

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import rpt.com.base.navigation.safeNavController
import rpt.com.base.navigation.safeNavigate
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.TestsMenuSixBinding
import rpt.tool.badpixelsearch.ui.wiki.TestGuidelinesDialogFragment
import rpt.tool.badpixelsearch.utils.managers.SharedPreferencesManager

class AnimationMenuFragment: BaseFragment<TestsMenuSixBinding>
    (TestsMenuSixBinding::inflate,false) {

    companion object {
        const val PULSE_DURATION = 2500L
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(binding.toolbar.btnBack, binding.toolbar.menuTitle, getString(R.string.animation_test_full))

        binding.iconAnimated.setImageResource(R.drawable.ic_animation_tests)

        binding.text1.text = requireContext().getString(R.string.two)
        binding.text2.text = requireContext().getString(R.string.threed)
        binding.text3.text = requireContext().getString(R.string.two_gravity)
        binding.text4.text = requireContext().getString(R.string.three_gravity)
        binding.text5.text = requireContext().getString(R.string.moving_bars)
        binding.text6.text = requireContext().getString(R.string.rotation)

        setupNumbers()

        ObjectAnimator.ofFloat(binding.iconAnimated, "alpha", 1f,
            0f).apply {
            duration = PULSE_DURATION
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }

        binding.option1.setOnClickListener {
            executeWithSound {
                binding.touch1.visibility = View.VISIBLE
                SharedPreferencesManager.animTest2D = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    AnimationMenuFragmentDirections
                        .actionAnimationMenuFragmentToTwoDTestFragment()
                )
            }
        }

        binding.option2.setOnClickListener{
            executeWithSound {
                binding.touch2.visibility = View.VISIBLE
                SharedPreferencesManager.animTest3D = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    AnimationMenuFragmentDirections
                        .actionAnimationMenuFragmentToThreeDTestFragment()
                )
            }
        }

        binding.option3.setOnClickListener {
            executeWithSound {
                binding.touch3.visibility = View.VISIBLE
                SharedPreferencesManager.animTest2DGravity = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    AnimationMenuFragmentDirections
                        .actionAnimationMenuFragmentTo2dGravityFragment()
                )
            }
        }

        binding.option4.setOnClickListener {
            executeWithSound {
                binding.touch4.visibility = View.VISIBLE
                SharedPreferencesManager.animTest3DGravity = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    AnimationMenuFragmentDirections
                        .actionAnimationMenuFragmentTo3dGravityFragment())
            }
        }

        binding.option5.setOnClickListener {
            executeWithSound {
                binding.touch5.visibility = View.VISIBLE
                SharedPreferencesManager.animTestMovingBars = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    AnimationMenuFragmentDirections
                        .actionAnimationMenuFragmentToMovingBarsFragment())
            }
        }

        binding.option6.setOnClickListener {
            executeWithSound {
                binding.touch6.visibility = View.VISIBLE
                SharedPreferencesManager.animTestRotation = true
                safeNavController(R.id.main_activity_nav_host_fragment)?.safeNavigate(
                    AnimationMenuFragmentDirections
                        .actionAnimationMenuFragmentToRotationFragment())
            }
        }

        binding.toolbar.wikiTitle.setOnClickListener {
            TestGuidelinesDialogFragment.show(
                fragmentManager = childFragmentManager,
                sectionTitle = getString(R.string.animation_test_full),
                bodyText = getString(R.string.guidelines_animation_tests)
            )
        }

    }

    private fun setupNumbers() {
        if (SharedPreferencesManager.animTest2D) {
            binding.touch1.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.animTest3D) {
            binding.touch2.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.animTest2DGravity) {
            binding.touch3.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.animTest3DGravity) {
            binding.touch4.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.animTestMovingBars) {
            binding.touch5.visibility = View.VISIBLE
        }
        if (SharedPreferencesManager.animTestRotation) {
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

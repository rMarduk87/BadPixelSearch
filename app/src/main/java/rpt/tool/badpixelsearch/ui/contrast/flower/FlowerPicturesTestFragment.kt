package rpt.tool.badpixelsearch.ui.contrast.flower

import android.os.Bundle
import android.view.View
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.FragmentFlowerPicturesBinding

class FlowerPicturesTestFragment : BaseFragment<FragmentFlowerPicturesBinding>(
    FragmentFlowerPicturesBinding::inflate
) {

    private var currentPhotoIndex = 0

    private val photos = intArrayOf(
        R.drawable.foto7,
        R.drawable.foto8,
        R.drawable.foto9,
        R.drawable.foto10,
        R.drawable.foto11,
        R.drawable.foto12
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.blocksContainer.visibility = View.GONE
        binding.blocksContainer.removeAllViews()
        binding.blocksContainer.background = null
        binding.photoView.visibility = View.VISIBLE

        updateUI()

        binding.rootContainer.setOnClickListener {
            if (currentPhotoIndex >= photos.lastIndex) {
                parentFragmentManager.popBackStack()
            } else {
                currentPhotoIndex++
                updateUI()
            }
        }
    }

    private fun updateUI() {
        binding.photoView.setImageResource(photos[currentPhotoIndex])
    }
}
package rpt.tool.badpixelsearch.ui.contrast.animal

import android.os.Bundle
import android.view.View
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.FragmentAnimalPicturesBinding

class AnimalPicturesTestFragment : BaseFragment<FragmentAnimalPicturesBinding>(
    FragmentAnimalPicturesBinding::inflate
) {

    private var currentPhotoIndex = 0

    private val photos = intArrayOf(
        R.drawable.foto1,
        R.drawable.foto2,
        R.drawable.foto3,
        R.drawable.foto4,
        R.drawable.foto5,
        R.drawable.foto6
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
package rpt.tool.badpixelsearch.ui.touch.edge

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.databinding.FragmentEdgeSensitivityTestBinding

class TouchEdgeSensitivityTestFragment : BaseFragment<FragmentEdgeSensitivityTestBinding>(
    FragmentEdgeSensitivityTestBinding::inflate
) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            "",
            trackTestCompletion = true
        )

        binding.edgePerimeterView.onCoverageChanged = { touched, total, top, bottom, left, right ->
            val pct = if (total == 0) 0f else (touched * 100f) / total
            binding.tvCoverageCount.text = buildString {
        append(touched)
        append(" / ")
        append(total)
    }
            binding.tvCoveragePercent.text = buildString {
        append("%.1f%%")
    }.format(pct)
            binding.progressCoverage.progress = pct.toInt()

            binding.tvTopPercent.text = buildString {
        append(top)
        append("%")
    }
            binding.tvBottomPercent.text = buildString {
        append(bottom)
        append("%")
    }
            binding.tvLeftPercent.text = buildString {
        append(left)
        append("%")
    }
            binding.tvRightPercent.text = buildString {
        append(right)
        append("%")
    }
        }

        binding.btnReset.setOnClickListener {
            binding.edgePerimeterView.resetCells()
        }

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnFinish.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
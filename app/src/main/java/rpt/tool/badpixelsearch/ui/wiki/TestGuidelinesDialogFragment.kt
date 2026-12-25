package rpt.tool.badpixelsearch.ui.wiki

import android.app.Dialog
import android.os.Bundle
import android.os.Parcelable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import kotlinx.parcelize.Parcelize
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.DialogTestGuidelineBinding
import android.os.Build
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.updatePadding

class TestGuidelinesDialogFragment : DialogFragment() {

    @Parcelize
    data class CameraSpec(
        val name: String,
        val type: String,
        val focalLength: String,
        val resolution: String,
        val opticalZoom: String,
        val aperture: String,
        val autofocus: String,
        val isoRange: String,
        val ois: String,
        val blackAndWhite: String,
        val sensorSize: String,
        val fov: String,
        val flash: String
    ) : Parcelable

    private var _binding: DialogTestGuidelineBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_FRAME, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.let { win ->
                win.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                win.setBackgroundDrawableResource(android.R.color.black)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    win.attributes = win.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                WindowCompat.setDecorFitsSystemWindows(win, false)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogTestGuidelineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applyCutoutAndSystemBarInsets()
        hideSystemBars()

        val sectionTitle = arguments?.getString(ARG_SECTION_TITLE).orEmpty()
        val bodyText = arguments?.getString(ARG_BODY_TEXT).orEmpty()
        val isCameraDialog = arguments?.getBoolean(ARG_IS_CAMERA) == true
        val cameraSpecs = arguments?.getParcelableArrayList<CameraSpec>(ARG_CAMERA_SPECS).orEmpty()

        binding.btnBack.setOnClickListener { dismiss() }
        binding.tvSectionTitle.text = sectionTitle
        binding.tvBodyText.text = formatGuidelinesText(bodyText)

        if (isCameraDialog) {
            binding.cameraDetailsContainer.visibility = View.VISIBLE
            binding.tvCameraSpecs.text = buildCameraSpecsSpannable(cameraSpecs)
        } else {
            binding.cameraDetailsContainer.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun formatGuidelinesText(raw: String): CharSequence {
        val builder = SpannableStringBuilder()
        var i = 0
        val accentColor = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.color_e07a3f)

        while (i < raw.length) {
            when {
                raw.startsWith("**", i) -> {
                    val end = raw.indexOf("**", i + 2)
                    if (end != -1) {
                        val content = raw.substring(i + 2, end)
                        val start = builder.length
                        builder.append(content)
                        builder.setSpan(
                            StyleSpan(Typeface.BOLD),
                            start,
                            builder.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        builder.setSpan(
                            ForegroundColorSpan(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.color_f1f5f9)),
                            start,
                            builder.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        i = end + 2
                        continue
                    }
                }
                raw.startsWith("[[", i) -> {
                    val end = raw.indexOf("]]", i + 2)
                    if (end != -1) {
                        val content = raw.substring(i + 2, end)
                        val start = builder.length
                        builder.append(content)
                        builder.setSpan(
                            ForegroundColorSpan(accentColor),
                            start,
                            builder.length,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                        i = end + 2
                        continue
                    }
                }
            }
            builder.append(raw[i])
            i++
        }
        return builder
    }

    private fun buildCameraSpecsSpannable(specs: List<CameraSpec>): CharSequence {
        val builder = SpannableStringBuilder()
        if (specs.isEmpty()) {
            builder.append(getString(R.string.no_camera_specs))
            return builder
        }

        specs.forEachIndexed { index, spec ->
            if (index > 0) {
                builder.append("\n\n")
            }

            val titleStart = builder.length
            builder.append(spec.name)
            builder.setSpan(
                StyleSpan(Typeface.BOLD),
                titleStart,
                builder.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            builder.setSpan(
                ForegroundColorSpan(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.color_f8fafc)),
                titleStart,
                builder.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            builder.append("\n\n")

            val linesBuilder = StringBuilder()
                .appendLine(getString(
                    R.string.camera_spec_type, spec.type))
                .appendLine(getString(
                    R.string.camera_spec_focal_length, spec.focalLength))
                .appendLine(getString(
                    R.string.camera_spec_resolution, spec.resolution))
                .appendLine(getString(
                    R.string.camera_spec_optical_zoom, spec.opticalZoom))
                .appendLine(getString(
                    R.string.camera_spec_aperture, spec.aperture))
                .appendLine(getString(
                    R.string.camera_spec_autofocus, spec.autofocus))
                .appendLine(getString(
                    R.string.camera_spec_iso, spec.isoRange))
                .appendLine(getString(
                    R.string.camera_spec_ois, spec.ois))
                .appendLine(getString(
                    R.string.camera_spec_bw, spec.blackAndWhite))
                .appendLine(getString(
                    R.string.camera_spec_sensor, spec.sensorSize))
                .appendLine(getString(

                    R.string.camera_spec_fov, spec.fov))
                .append(getString(R.string.camera_spec_flash, spec.flash))

            builder.append(linesBuilder.toString())
        }

        return builder
    }

    private fun applyCutoutAndSystemBarInsets() {
        val baseTopPad = binding.topBar.paddingTop
        val baseBottomPad = binding.scrollView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { _, insets ->
            val status = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars())

            val topInset = maxOf(status.top, cutout.top)
            val bottomInset = maxOf(nav.bottom, cutout.bottom)

            binding.topBar.updatePadding(top = baseTopPad + topInset)
            binding.scrollView.updatePadding(bottom = baseBottomPad + bottomInset)

            binding.btnBack.visibility = View.VISIBLE
            binding.tvHeaderTitle.visibility = View.VISIBLE
            binding.btnBack.alpha = 1f
            binding.tvHeaderTitle.alpha = 1f

            insets
        }

        binding.rootContainer.post {
            ViewCompat.requestApplyInsets(binding.rootContainer)
        }
    }

    private fun hideSystemBars() {
        val window = dialog?.window ?: return
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    companion object {
        private const val TAG = "TestGuidelinesDialog"
        private const val ARG_SECTION_TITLE = "arg_section_title"
        private const val ARG_BODY_TEXT = "arg_body_text"
        private const val ARG_IS_CAMERA = "arg_is_camera"
        private const val ARG_CAMERA_SPECS = "arg_camera_specs"

        fun show(
            fragmentManager: FragmentManager,
            sectionTitle: String,
            bodyText: String
        ) {
            TestGuidelinesDialogFragment().apply {
                arguments = bundleOf(
                    ARG_SECTION_TITLE to sectionTitle,
                    ARG_BODY_TEXT to bodyText,
                    ARG_IS_CAMERA to false
                )
            }.show(fragmentManager, TAG)
        }

        fun showCamera(
            fragmentManager: FragmentManager,
            sectionTitle: String,
            bodyText: String,
            cameraSpecs: List<CameraSpec>
        ) {
            TestGuidelinesDialogFragment().apply {
                arguments = bundleOf(
                    ARG_SECTION_TITLE to sectionTitle,
                    ARG_BODY_TEXT to bodyText,
                    ARG_IS_CAMERA to true,
                    ARG_CAMERA_SPECS to ArrayList(cameraSpecs)
                )
            }.show(fragmentManager, TAG)
        }
    }
}
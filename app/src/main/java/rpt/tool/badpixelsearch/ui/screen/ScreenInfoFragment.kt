package rpt.tool.badpixelsearch.ui.screen

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.provider.Settings.SettingNotFoundException
import android.view.View
import android.view.WindowManager
import androidx.core.view.WindowInsetsCompat
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.MainActivity
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.FragmentScreenInfoBinding
import rpt.tool.badpixelsearch.utils.AppUtils
import rpt.tool.badpixelsearch.utils.extensions.roundToString
import rpt.tool.badpixelsearch.utils.extensions.toEscapedString
import rpt.tool.badpixelsearch.utils.extensions.toNewLineString
import kotlin.math.sqrt

@Suppress("DEPRECATION")
class ScreenInfoFragment :
    BaseFragment<FragmentScreenInfoBinding>(FragmentScreenInfoBinding::inflate, false) {

    private var fullResolution = ""
    private var currentResolution = ""
    private var visualResolution = ""
    private var screenScale = ""
    private var pixelDensity = ""
    private var screenSize = ""
    private var refreshRate = ""
    private var screenType = ""
    private var aspectRatio = ""
    private var screenBrightness = ""
    private var wideColorGamut = ""
    private var hdrScreen = ""
    private var pixelFormat = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val wm = requireContext().getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        val display = wm.defaultDisplay

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(R.string.screen_info_title)
        )
        binding.toolbar.btnShare.visibility = View.VISIBLE

        val (fullW, fullH) = getFullScreenSize(wm)
        val (safeW, safeH) = getSafeScreenSize(wm, fullW, fullH)

        fullResolution = "$fullW X $fullH px".toNewLineString()
        currentResolution = "$fullW X $fullH px".toNewLineString()
        visualResolution = "$safeW X $safeH px".toNewLineString()
        screenScale = getScreenScale(fullW, fullH)
        pixelDensity = getPixelDensity()
        screenSize = getScreenSize()
        refreshRate = display.refreshRate.roundToString() + " Hz"
        screenType = display.name.toEscapedString()
        aspectRatio = getAspectRatio(fullW, fullH)
        screenBrightness = getScreenBrightness()
        wideColorGamut = if (display.isWideColorGamut) {
            requireContext().getString(R.string.yes)
        } else {
            requireContext().getString(R.string.no)
        }
        hdrScreen = if (display.isHdr) {
            requireContext().getString(R.string.yes)
        } else {
            requireContext().getString(R.string.no)
        }
        pixelFormat = "RGBA_8888"

        binding.textView2.text = fullResolution
        binding.textView22.text = currentResolution
        binding.textView32.text = visualResolution
        binding.textView42.text = screenScale
        binding.textView52.text = pixelDensity
        binding.textView62.text = screenSize
        binding.textView72.text = refreshRate
        binding.textView82.text = screenType
        binding.textView92.text = aspectRatio
        binding.textView102.text = screenBrightness
        binding.textView112.text = wideColorGamut
        binding.textView122.text = hdrScreen
        binding.textView132.text = pixelFormat

        binding.toolbar.btnShare.setOnClickListener {
            val infoList = listOf(
                getString(R.string.full_resolution) to fullResolution,
                getString(R.string.current_resolution) to currentResolution,
                getString(R.string.visual_resolution) to visualResolution,
                getString(R.string.screen_scale) to screenScale,
                getString(R.string.pixel_density) to pixelDensity,
                getString(R.string.screen_size) to screenSize,
                getString(R.string.refresh_rate) to refreshRate,
                getString(R.string.screen_type) to screenType,
                getString(R.string.aspect_ratio) to aspectRatio,
                getString(R.string.screen_brightness) to screenBrightness,
                getString(R.string.wide_color_gamut) to wideColorGamut,
                getString(R.string.hdr_screen) to hdrScreen,
                getString(R.string.pixel_format) to pixelFormat
            )
            rpt.tool.badpixelsearch.utils.PdfUtils.shareInfoAsPdf(
                requireContext(),
                getString(R.string.screen_info_title),
                infoList
            )
        }

        binding.btnCopySpecs.setOnClickListener {
            val specsText = buildString {
                appendLine(getString(R.string.screen_info_title))
                appendLine("${getString(R.string.full_resolution)}: $fullResolution")
                appendLine("${getString(R.string.current_resolution)}: $currentResolution")
                appendLine("${getString(R.string.visual_resolution)}: $visualResolution")
                appendLine("${getString(R.string.screen_scale)}: $screenScale")
                appendLine("${getString(R.string.pixel_density)}: $pixelDensity")
                appendLine("${getString(R.string.screen_size)}: $screenSize")
                appendLine("${getString(R.string.aspect_ratio)}: $aspectRatio")
                appendLine("${getString(R.string.refresh_rate)}: $refreshRate")
                appendLine("${getString(R.string.screen_type)}: $screenType")
                appendLine("${getString(R.string.screen_brightness)}: $screenBrightness")
                appendLine("${getString(R.string.wide_color_gamut)}: $wideColorGamut")
                appendLine("${getString(R.string.hdr_screen)}: $hdrScreen")
                append("${getString(R.string.pixel_format)}: $pixelFormat")
            }
            AppUtils.copyToClipboard(getString(R.string.screen_info_title), specsText,
                requireContext())
        }
    }

    private fun finish() {
        startActivity(Intent(requireContext(), MainActivity::class.java))
    }

    private fun getFullScreenSize(wm: WindowManager): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val metrics = android.util.DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
    }

    private fun getSafeScreenSize(wm: WindowManager, fullW: Int, fullH: Int): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics = wm.currentWindowMetrics
            val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
                android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout()
            )
            val w = (metrics.bounds.width() - insets.left - insets.right).coerceAtLeast(0)
            val h = (metrics.bounds.height() - insets.top - insets.bottom).coerceAtLeast(0)
            w to h
        } else {
            val decorInsets = requireActivity().window?.decorView?.let { decor ->
                androidx.core.view.ViewCompat.getRootWindowInsets(decor)
                    ?.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            }
            val w = (fullW - (decorInsets?.left ?: 0) - (decorInsets?.right ?: 0)).coerceAtLeast(0)
            val h = (fullH - (decorInsets?.top ?: 0) - (decorInsets?.bottom ?: 0)).coerceAtLeast(0)
            w to h
        }
    }

    private fun getScreenScale(fullW: Int, fullH: Int): String {
        val metrics = requireContext().resources.displayMetrics
        val w = if (metrics.widthPixels > 0) metrics.widthPixels else fullW
        val h = if (metrics.heightPixels > 0) metrics.heightPixels else fullH
        val ratio = h.toFloat() / w.toFloat()
        return "%.2f".format(ratio)
    }

    private fun getPixelDensity(): String {
        val metrics = resources.displayMetrics
        val densityDpi = (metrics.density * 160f).toInt()
        return "$densityDpi dpi"
    }

    private fun getScreenSize(): String {
        return try {
            val displayMetrics = requireActivity().resources.displayMetrics
            val yInches = displayMetrics.heightPixels / displayMetrics.ydpi
            val xInches = displayMetrics.widthPixels / displayMetrics.xdpi
            val diagonalInches = "%.2f".format(sqrt((xInches * xInches + yInches * yInches).toDouble()))
            "$diagonalInches inches"
        } catch (e: Exception) {
            "-1"
        }
    }

    private fun getAspectRatio(w: Int, h: Int): String {
        val aspect = AppUtils.getAspectRatio(w, h)
        return if (aspect != "strings") aspect else requireContext().getString(R.string.unknown)
    }

    private fun getScreenBrightness(): String {
        var brightness = 0f
        var mode = 0
        try {
            brightness = Settings.System.getInt(
                requireContext().contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            ).toFloat()
            mode = Settings.System.getInt(
                requireContext().contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE
            )
        } catch (e: SettingNotFoundException) {
            e.printStackTrace()
        }

        return AppUtils.getScreenBrightness(brightness) + "\n" + (
                if (mode == 0) requireContext().getString(R.string.manualMode)
                else requireContext().getString(R.string.automaticMode)
                ) + ")"
    }
}
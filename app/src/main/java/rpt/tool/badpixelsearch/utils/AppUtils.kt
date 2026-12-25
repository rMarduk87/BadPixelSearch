package rpt.tool.badpixelsearch.utils

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.os.Build
import android.view.Window
import android.widget.Toast
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.tasks.await
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.ui.wiki.TestGuidelinesDialogFragment
import rpt.tool.badpixelsearch.utils.extensions.roundToString
import java.util.Locale
import kotlin.math.roundToInt
import android.hardware.camera2.CameraManager
import android.hardware.camera2.params.StreamConfigurationMap
import android.util.Size
import androidx.annotation.RequiresApi
import kotlin.math.atan
import kotlin.math.hypot
import kotlin.math.max


class AppUtils {
    companion object {
        fun getAspectRatio(w: Int, h: Int): String {
            return if( h/w >= (4/3)  ) { // 4:3
                "4:3"
            } else if( h/w >= (16/9)  ) { // 16:9
                "16:9"
            } else if( h/w >= (16/10) ) { // 16:10
                "16:10"
            } else if(h/w >= (21/9) ) { // 21:9
                "21:9"
            } else if(h/w >= (3/2) ) { // 3:2
                "3:2"
            }else {
                "strings"
            }
        }

        fun getScreenBrightness(brightness: Float): String {
            return brightness.roundToString() + " (" + (brightness*100/250).roundToString() + " %, "
        }

        fun getText(value: Int,context: Context): String{
            var text = ""
            when(value){
                0->text = context.getString(R.string.color_loop)
                1->text = context.getString(R.string.black_and_white)
                2->text = context.getString(R.string.noise)
                3->text = context.getString(R.string.horizontal_line)
                4->text = context.getString(R.string.vertical_line)
                5->text = context.getString(R.string.horizontal_rectangle)
                6->text = context.getString(R.string.vertical_rectangle)
                7->text = context.getString(R.string.gradient)
            }

            return text
        }


        const val USERS_SHARED_PREF : String = "user_pref"
        const val FIRST_RUN_KEY : String = "firstrun"
        const val DELAY_KEY : String = "delay"
        const val ACTION_KEY : String = "action"
        const val MODE_KEY: String  = "scrolling_mode"
        const val VELOCITY_KEY: String = "scrolling_speed"
        const val INTERVAL_KEY: String = "interval"
        const val FULL_BRIGHTNESS_KEY: String = "full_brightness"
        const val TYPE_MODE_KEY: String = "type_mode"
        const val IS_VERTICAL: String = "is_vertical"
        const val NOISE_COLORED: String = "noise_colored"
        const val IS_BOLD: String = "is_bold"
        const val IS_BOLD_ITALIC: String = "is_bold_italic"
        const val RGB_OPTION: String = "rgb_option"
        const val SOUND_ON: String = "sound_on"

        const val COLOR_TEST_PURITY: String = "color_test_purity"
        const val COLOR_TEST_GRADIENT: String = "color_test_gradient"
        const val COLOR_TEST_SCALES: String = "color_test_scales"
        const val COLOR_TEST_SHADES: String = "color_test_shades"
        const val COLOR_TEST_GAMMA: String = "color_test_gamma"
        const val COLOR_TEST_LINE: String = "color_test_line"
        const val COLOR_TEST_DEAD_PIXEL: String = "color_test_dead_pixel"

        const val ANIM_TEST_2D: String = "anim_test_2d"
        const val ANIM_TEST_3D: String = "anim_test_3d"
        const val ANIM_TEST_2D_GRAVITY: String = "anim_test_2d_gravity"
        const val ANIM_TEST_3D_GRAVITY: String = "anim_test_3d_gravity"
        const val ANIM_TEST_MOVING_BARS: String = "anim_test_moving_bars"
        const val ANIM_TEST_ROTATION: String = "anim_test_rotation"

        const val CAMERA_TEST_1: String = "camera_test_1"
        const val CAMERA_TEST_2: String = "camera_test_2"

        const val FONT_TEST_NORMAL: String = "font_test_normal"
        const val FONT_TEST_ITALIC: String = "font_test_italic"
        const val FONT_TEST_FAMILIES: String = "font_test_families"
        const val FONT_TEST_READING: String = "font_test_reading"

        const val RGB_TEST_RED: String = "rgb_test_red"
        const val RGB_TEST_GREEN: String = "rgb_test_green"
        const val RGB_TEST_BLUE: String = "rgb_test_blue"
        const val RGB_TEST_GRAY: String = "rgb_test_gray"
        const val RGB_TEST_ALL: String = "rgb_test_all"
        const val RGB_TEST_MIXER: String = "rgb_test_mixer"

        const val FIX_TEST_BW: String = "fix_test_bw"
        const val FIX_TEST_NOISE: String = "fix_test_noise"
        const val FIX_TEST_SNOW: String = "fix_test_snow"
        const val FIX_TEST_HOR_LINE: String = "fix_test_hor_line"
        const val FIX_TEST_VER_LINE: String = "fix_test_ver_line"
        const val FIX_TEST_HOR_RECT: String = "fix_test_hor_rect"
        const val FIX_TEST_VER_RECT: String = "fix_test_ver_rect"
        const val TOUCH_TEST_SINGLE: String = "touch_test_single"
        const val TOUCH_TWO_TEST_SINGLE: String = "touch_two_test_single"
        const val TOUCH_TEST_MULTI: String = "touch_test_multi"
        const val TOUCH_TWO_TEST_MULTI: String = "touch_two_test_multi"
        const val TOUCH_TEST_ZOOM: String = "touch_test_zoom"
        const val TOUCH_TEST_RESPONSE: String = "touch_test_response"
        const val TOUCH_TEST_EDGE: String = "touch_test_edge"
        const val DRAWING_NORMAL_TEST: String = "drawing_normal_test"
        const val DRAWING_NORMAL_TWO_TEST: String = "drawing_normal_two_test"
        const val DRAWING_FADING_TEST: String = "drawing_fading_test"
        const val DRAWING_FADING_TWO_TEST: String = "drawing_fading_two_test"
        const val DRAWING_STYLUS_TEST: String = "drawing_stylus_test"
        const val DRAWING_COLOR_TEST: String = "drawing_color_test"
        const val FIX_TEST_FIX: String = "fix_test_fix"
        const val DRAWING_OPTION: String = "drawing_option"

        const val KEY_COMPLETED_TESTS: String = "completed_tests"
        const val KEY_LAST_PROMPT_MS: String = "last_prompt_ms"

        const val BIG_COLORED_BARS: String = "big_colored_bars"
        const val COLOR_SPECTRUM: String = "color_spectrum"
        const val ANIMAL_PICTURES: String = "animal_pictures"
        const val FLOWER_PICTURES: String = "flower_pictures"
        const val VISUAL_PATTERNS: String = "visual_patterns"
        const val OPTICAL_ILLUSION: String = "optical_illusion"
        const val RGB_LAYOUT: String = "rgb_layout"
        const val VIEW_ANGLE: String = "view_angle"
        const val FLUID_MOTION: String = "fluid_motion"
        const val LIGHT_BLEED: String = "light_bleed"
        const val BLACK_CRUSH: String = "black_crush"
        const val GHOSTING: String = "ghosting"

        fun hasNotchOrFrontCamera(context: Context, window: Window?): Boolean {
            // Check for display cutout (notch/punch hole) which is what matters for UI overlap
            val hasNotch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window?.decorView?.rootWindowInsets?.displayCutout != null
            } else false

            // We only care about front camera if it's embedded in the screen (cutout).
            // Many tablets have cameras in the bezel where they don't interfere.
            return hasNotch
        }

        suspend fun requestInAppReview(activity: Activity) {
            val reviewManager = ReviewManagerFactory.create(activity)
            try {
                val reviewInfo = reviewManager.requestReviewFlow().await()
                reviewManager.launchReviewFlow(activity, reviewInfo).await()
            } catch (e: Exception) {
                Toast.makeText(activity,""+e.message,
                    Toast.LENGTH_LONG).show()
            }
        }

        fun copyToClipboard(label: String, text: String, context: Context) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
            Toast.makeText(
                context,
                context.getString(R.string.copied_to_clipboard),
                Toast.LENGTH_SHORT
            ).show()
        }

        @RequiresApi(Build.VERSION_CODES.Q)
        fun buildCameraSpecs(context: Context): List<TestGuidelinesDialogFragment.CameraSpec> {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val specs = mutableListOf<TestGuidelinesDialogFragment.CameraSpec>()

            val allIds = cameraManager.cameraIdList.toList()
            val frontIds = allIds.filter { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) ==
                        CameraCharacteristics.LENS_FACING_FRONT
            }
            val backIds = allIds.filter { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) ==
                        CameraCharacteristics.LENS_FACING_BACK
            }.take(6)

            val orderedIds = (frontIds + backIds).distinct()

            orderedIds.forEachIndexed { index, cameraId ->
                val chars = cameraManager.getCameraCharacteristics(cameraId)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)

                val focalMm = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                    ?.firstOrNull()
                val aperture = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
                    ?.firstOrNull()
                val sensorSize = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
                val isoRange = chars.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
                val pixelArray = chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
                val map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)

                val resolutionText = formatResolution(map, pixelArray)
                val sensorText = if (sensorSize != null) {
                    String.format(Locale.getDefault(), "%.2fx%.2fmm", sensorSize.width, sensorSize.height)
                } else {
                    context.getString(R.string.spec_unavailable)
                }

                val fovDeg = calculateHorizontalFovDeg(focalMm, sensorSize?.width)
                val fovText = if (fovDeg != null) {
                    String.format(Locale.getDefault(), "%d deg", fovDeg.roundToInt())
                } else {
                    context.getString(R.string.spec_unavailable)
                }

                val focalText = if (focalMm != null) {
                    val eq35 = calculate35mmEquivalent(focalMm, sensorSize)
                    if (eq35 != null) {
                        String.format(Locale.getDefault(), "%.2fmm (35mm: %dmm)", focalMm, eq35.roundToInt())
                    } else {
                        String.format(Locale.getDefault(), "%.2fmm", focalMm)
                    }
                } else {
                    context.getString(R.string.spec_unavailable)
                }

                val typeText = resolveCameraType(context, facing, focalMm, fovDeg)
                val zoomText = resolveOpticalZoom(chars, focalMm, backIds, cameraManager)

                val afModes = chars.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)
                val hasAf = afModes?.any { it != CameraCharacteristics.CONTROL_AF_MODE_OFF } == true

                val oisModes = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)
                val hasOis = oisModes?.any { it != CameraCharacteristics.LENS_OPTICAL_STABILIZATION_MODE_OFF } == true

                val colorFilterArrangement = chars.get(CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT)
                val isMono = colorFilterArrangement == CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT_MONO

                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true

                val isoText = isoRange?.let { "${it.lower}-${it.upper}" }
                    ?: context.getString(R.string.spec_unavailable)

                val apertureText = aperture?.let { String.format(Locale.getDefault(), "f/%.1f", it) }
                    ?: context.getString(R.string.spec_unavailable)

                specs += TestGuidelinesDialogFragment.CameraSpec(
                    name = context.getString(R.string.camera_index_title, index + 1),
                    type = typeText,
                    focalLength = focalText,
                    resolution = resolutionText,
                    opticalZoom = zoomText,
                    aperture = apertureText,
                    autofocus = context.getString(if (hasAf) R.string.yes else R.string.no),
                    isoRange = isoText,
                    ois = context.getString(if (hasOis) R.string.yes else R.string.no),
                    blackAndWhite = context.getString(if (isMono) R.string.yes else R.string.no),
                    sensorSize = sensorText,
                    fov = fovText,
                    flash = context.getString(if (hasFlash) R.string.yes else R.string.no)
                )
            }

            return specs
        }

        private fun formatResolution(map: StreamConfigurationMap?, pixelArray: android.util.Size?): String {
            val largestJpeg: Size? = map?.getOutputSizes(ImageFormat.JPEG)?.maxByOrNull { it.width.toLong() * it.height }
            val w = largestJpeg?.width ?: pixelArray?.width ?: return "0MP"
            val h = largestJpeg?.height ?: pixelArray?.height ?: return "0MP"
            val mp = (w.toLong() * h.toLong()) / 1_000_000.0
            return if (mp >= 1.0) {
                "${mp.roundToInt()}MP"
            } else {
                String.format(Locale.getDefault(), "%.1fMP", mp)
            }
        }

        private fun calculateHorizontalFovDeg(focalMm: Float?, sensorWidthMm: Float?): Double? {
            if (focalMm == null || focalMm <= 0f || sensorWidthMm == null || sensorWidthMm <= 0f) return null
            val rad = 2.0 * atan(sensorWidthMm / (2.0 * focalMm))
            return Math.toDegrees(rad)
        }

        private fun calculate35mmEquivalent(
            focalMm: Float,
            sensorSize: android.util.SizeF?
        ): Double? {
            if (sensorSize == null || sensorSize.width <= 0f || sensorSize.height <= 0f) return null
            val fullFrameDiag = hypot(36.0, 24.0)
            val sensorDiag = hypot(sensorSize.width.toDouble(), sensorSize.height.toDouble())
            if (sensorDiag <= 0.0) return null
            return focalMm * (fullFrameDiag / sensorDiag)
        }

        private fun resolveCameraType(
            context: Context,
            facing: Int?,
            focalMm: Float?,
            fovDeg: Double?
        ): String {
            if (facing == CameraCharacteristics.LENS_FACING_FRONT) {
                return context.getString(R.string.camera_type_front)
            }
            if (facing == CameraCharacteristics.LENS_FACING_EXTERNAL) {
                return context.getString(R.string.camera_type_external)
            }
            return when {
                fovDeg != null && fovDeg >= 95.0 -> context.getString(R.string.camera_type_ultrawide)
                focalMm != null && focalMm >= 8.0f -> context.getString(R.string.camera_type_telephoto)
                else -> context.getString(R.string.camera_type_wide)
            }
        }

        private fun resolveOpticalZoom(
            chars: CameraCharacteristics,
            focalMm: Float?,
            backIds: List<String>,
            cameraManager: CameraManager
        ): String {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val minZoom = chars.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)?.lower
                if (minZoom != null && minZoom > 0f) {
                    return String.format(Locale.getDefault(), "%.1fx", minZoom)
                }
            }

            val baseFocal = backIds.firstNotNullOfOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                    ?.firstOrNull()
            }

            if (focalMm != null && baseFocal != null && baseFocal > 0f) {
                val ratio = max(0.5f, focalMm / baseFocal)
                return String.format(Locale.getDefault(), "%.1fx", ratio)
            }
            return "1.0x"
        }
    }
}
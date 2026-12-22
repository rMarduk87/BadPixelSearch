package rpt.tool.badpixelsearch.ui.device

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.MainActivity
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.FragmentDeviceInfoBinding
import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import rpt.tool.badpixelsearch.utils.AppUtils

class DeviceInfoFragment :
    BaseFragment<FragmentDeviceInfoBinding>(FragmentDeviceInfoBinding::inflate, false) {

    private var model = ""
    private var manufacturer = ""
    private var product = ""
    private var device = ""
    private var brand = ""
    private var board = ""
    private var hardware = ""
    private var architecture = ""
    private var cpuABI = ""
    private var deviceID = ""
    private var display = ""
    private var android = ""
    private var sdk = ""

    @SuppressLint("HardwareIds")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(R.string.device_info_title)
        )
        binding.toolbar.btnShare.visibility = View.VISIBLE

        val abis = Build.SUPPORTED_ABIS?.joinToString(", ").orEmpty()
        @Suppress("DEPRECATION")
        val legacyAbi2 = Build.CPU_ABI2.orEmpty()

        model = Build.MODEL
        manufacturer = Build.MANUFACTURER
        product = Build.PRODUCT
        device = Build.DEVICE
        brand = Build.BRAND
        board = Build.BOARD
        hardware = Build.HARDWARE
        architecture = System.getProperty("os.arch").orEmpty() + if (abis.isNotEmpty()) ", $abis" else ""
        cpuABI = abis.ifEmpty { legacyAbi2 }
        deviceID = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ).orEmpty()
        this.display = Build.DISPLAY
        android = Build.VERSION.RELEASE
        sdk = Build.VERSION.SDK_INT.toString()

        binding.textView2.text = model
        binding.textView22.text = manufacturer
        binding.textView32.text = product
        binding.textView42.text = device
        binding.textView52.text = brand
        binding.textView62.text = board
        binding.textView72.text = hardware
        binding.textView82.text = architecture
        binding.textView92.text = cpuABI
        binding.textView102.text = deviceID
        binding.textView112.text = this.display
        binding.textView122.text = android
        binding.textView132.text = sdk

        binding.toolbar.btnShare.setOnClickListener {
            val infoList = listOf(
                getString(R.string.model) to model,
                getString(R.string.manufacturer) to manufacturer,
                getString(R.string.productor) to product,
                getString(R.string.device) to device,
                getString(R.string.brand) to brand,
                getString(R.string.board) to board,
                getString(R.string.hardware) to hardware,
                getString(R.string.architecture) to architecture,
                getString(R.string.cpu) to cpuABI,
                getString(R.string.device_id) to deviceID,
                getString(R.string.display) to display,
                getString(R.string.android) to android,
                getString(R.string.sdk) to sdk
            )
            rpt.tool.badpixelsearch.utils.PdfUtils.shareInfoAsPdf(
                requireContext(),
                getString(R.string.device_info_title),
                infoList
            )
        }

        binding.btnCopySpecs.setOnClickListener {
            val specsText = buildString {
                appendLine(getString(R.string.device_info_title))
                appendLine("${getString(R.string.model)}: $model")
                appendLine("${getString(R.string.manufacturer)}: $manufacturer")
                appendLine("${getString(R.string.productor)}: $product")
                appendLine("${getString(R.string.device)}: $device")
                appendLine("${getString(R.string.brand)}: $brand")
                appendLine("${getString(R.string.device_id)}: $deviceID")
                appendLine("${getString(R.string.board)}: $board")
                appendLine("${getString(R.string.hardware)}: $hardware")
                appendLine("${getString(R.string.architecture)}: $architecture")
                appendLine("${getString(R.string.cpu)}: $cpuABI")
                appendLine("${getString(R.string.display)}: ${this@DeviceInfoFragment.display}")
                appendLine("${getString(R.string.android)}: $android")
                append("${getString(R.string.sdk)}: $sdk")
            }
            AppUtils.copyToClipboard(getString(R.string.device_info_title), specsText,
                requireContext())
        }
    }

    private fun finish() {
        startActivity(Intent(requireContext(), MainActivity::class.java))
    }
}
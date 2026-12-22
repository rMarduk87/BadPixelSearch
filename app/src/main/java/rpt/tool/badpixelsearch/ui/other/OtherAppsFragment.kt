package rpt.tool.badpixelsearch.ui.other

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import rpt.com.base.navigation.safeNavController
import rpt.com.base.navigation.safeNavigate
import rpt.tool.badpixelsearch.BaseFragment
import rpt.tool.badpixelsearch.R
import rpt.tool.badpixelsearch.databinding.FragmentOtherAppsBinding

class OtherAppsFragment :
    BaseFragment<FragmentOtherAppsBinding>(FragmentOtherAppsBinding::inflate, false) {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(
            binding.toolbar.btnBack,
            binding.toolbar.menuTitle,
            getString(R.string.other_apps)
        )

        val developerUrl = getString(R.string.play_google)

        binding.playStoreWebView.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val host = uri.host.orEmpty()
                    if (host.contains("play.google.com") ||
                        host.contains("googleusercontent.com")) {
                        return false
                    }
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return true
                }
            }
            loadUrl(developerUrl)
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (binding.playStoreWebView.canGoBack()) {
                        binding.playStoreWebView.goBack()
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    override fun onDestroyView() {
        binding.playStoreWebView.apply {
            stopLoading()
            webChromeClient = null
            destroy()
        }
        super.onDestroyView()
    }

    private fun finish() {
        safeNavController(R.id.main_activity_nav_host_fragment)
            ?.safeNavigate(
                OtherAppsFragmentDirections.actionOtherAppsFragmentToMenuFragment()
            )
    }
}
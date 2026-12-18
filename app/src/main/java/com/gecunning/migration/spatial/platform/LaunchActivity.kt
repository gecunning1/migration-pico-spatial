package com.gecunning.migration.spatial.platform

import android.annotation.SuppressLint
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

/** Planar Android View content inside the official Spatial SDK activity. WebXR owns immersion. */
class LaunchActivity : SpatialLaunchActivity() {
    private var game: WebView? = null
    private val origin = "appassets.androidplatform.net"

    private fun local(url: Uri): Boolean =
        url.scheme == "https" && url.host == origin && url.port == -1 && url.userInfo == null &&
            url.path?.startsWith("/game/") == true

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val assets = WebViewAssetLoader.Builder()
            .setDomain(origin)
            .addPathHandler("/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        val view = WebView(this)
        game = view
        view.setBackgroundColor(Color.BLACK)
        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mediaPlaybackRequiresUserGesture = true
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                !local(request.url)
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse =
                if (local(request.url) && request.method == "GET") {
                    assets.shouldInterceptRequest(request.url)
                        ?: WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), null)
                } else {
                    WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", emptyMap(), null)
                }
            override fun onPageFinished(view: WebView, url: String) {
                if (!local(Uri.parse(url))) return
                view.evaluateJavascript(
                    "(async()=>({secure:isSecureContext,hasXR:!!navigator.xr,immersive:await navigator.xr?.isSessionSupported('immersive-vr').catch(()=>false)}))().then(r=>console.info('[XR_SPIKE] '+JSON.stringify(r)));",
                    null
                )
            }
        }
        view.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                if (message.message().startsWith("[XR_SPIKE]")) Log.i("MigrationSpatialXR", message.message())
                return true
            }
        }
        setContentView(view)
        view.loadUrl("https://$origin/game/index.html")
    }

    override fun onResume() {
        super.onResume()
        game?.onResume()
    }
    override fun onPause() {
        game?.onPause()
        super.onPause()
    }
    override fun onDestroy() {
        game?.let { view ->
            (view.parent as? android.view.ViewGroup)?.removeView(view)
            view.stopLoading()
            view.destroy()
        }
        game = null
        super.onDestroy()
    }
}

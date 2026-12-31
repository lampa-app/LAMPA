package top.rootu.lampa.browser

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JsResult
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebView.setWebContentsDebuggingEnabled
import androidx.annotation.RequiresApi
import androidx.webkit.WebResourceErrorCompat
import androidx.webkit.WebViewClientCompat
import androidx.webkit.WebViewFeature
import top.rootu.lampa.App
import top.rootu.lampa.BuildConfig
import top.rootu.lampa.MainActivity
import top.rootu.lampa.R
import top.rootu.lampa.helpers.Helpers.isTelegramInstalled
import top.rootu.lampa.helpers.Helpers.debugLog
import top.rootu.lampa.helpers.getNetworkErrorString
import top.rootu.lampa.helpers.isAttachedToWindowCompat

// https://developer.android.com/develop/ui/views/layout/webapps/webview#kotlin
class SysView(override val mainActivity: MainActivity, override val viewResId: Int) : Browser {
    private var browser: WebView? = null
    override var isDestroyed = false

    companion object {
        const val LOG_TAG = "WEB CONSOLE"
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun initialize() {
        browser = mainActivity.findViewById(viewResId)
        browser?.apply {
            isFocusable = true
            isFocusableInTouchMode = true
            keepScreenOn = true
            scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
            // No Scrollbars at ALL
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            isScrollContainer = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
            }
        }
        setFocus()

        val settings = browser?.settings
        @Suppress("DEPRECATION")
        settings?.apply {
            javaScriptEnabled = true
            builtInZoomControls = false
            domStorageEnabled = true
            databaseEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            cacheMode = WebSettings.LOAD_NO_CACHE
            setRenderPriority(WebSettings.RenderPriority.HIGH)
            setNeedInitialFocus(false)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings?.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            settings?.mediaPlaybackRequiresUserGesture = false
        }

        browser?.webViewClient = object : WebViewClientCompat() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                mainActivity.onBrowserPageFinished(view, url)
            }

            // Without this the system kills the whole app together with the renderer
            @RequiresApi(Build.VERSION_CODES.O)
            override fun onRenderProcessGone(
                view: WebView,
                detail: RenderProcessGoneDetail
            ): Boolean {
                Log.e("SysView", "WebView renderer is gone, crashed: ${detail.didCrash()}")
                // This WebView is unusable now, it can only be removed and destroyed
                isDestroyed = true
                (view.parent as? ViewGroup)?.removeView(view)
                view.destroy()
                return mainActivity.onBrowserGone(detail.didCrash())
            }

            // https://developer.android.com/reference/android/webkit/WebViewClient#shouldOverrideUrlLoading(android.webkit.WebView,%20java.lang.String)
            @Deprecated("Deprecated in Java")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                debugLog("shouldOverrideUrlLoading(view, url) view $view url $url")
                url?.let {
                    // tg: / tg:// — Handle Telegram link (WebView canonicalizes tg:// to tg:)
                    if (handleTelegramLink(it)) {
                        return true // Indicate that the URL has been handled
                    }
                    // t.me login landing page — hand it to the system, keep Lampa loaded
                    if (handleTelegramWebLink(it)) {
                        return true
                    }
                    // market:// — open system store chooser (Play/F-Droid/…)
                    if (it.startsWith("market://")) {
                        try {
                            mainActivity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: ActivityNotFoundException) {
                            // fallback: web version of Play Store
                            mainActivity.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/apps/details?id=org.telegram.messenger")
                                )
                            )
                        }
                        return true
                    }
                    // intent:// — standard intent-URI parsing (Play Store pages redirect to them)
                    if (it.startsWith("intent://")) {
                        try {
                            val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                            mainActivity.startActivity(intent)
                        } catch (_: Exception) {
                            // ignore — WebView will continue as it can
                        }
                        return true
                    }
                }
                return false // Load the URL in the WebView for other links
                // this will fail for non-http(s) links like lampa:// intent:// etc
                //return super.shouldOverrideUrlLoading(view, url)
            }

            // https://developer.android.com/reference/android/webkit/WebViewClient#shouldOverrideUrlLoading(android.webkit.WebView,%20android.webkit.WebResourceRequest)
            @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                debugLog("shouldOverrideUrlLoading(view, request) view $view request $request")
                val url = request.url.toString()
                // tg: / tg:// — Handle Telegram link (WebView canonicalizes tg:// to tg:)
                if (handleTelegramLink(url)) {
                    return true // Indicate that the URL has been handled
                }
                // t.me login landing page — hand it to the system, keep Lampa loaded
                if (handleTelegramWebLink(url)) {
                    return true
                }
                // market:// — open system store chooser (Play/F-Droid/…)
                if (url.startsWith("market://")) {
                    try {
                        mainActivity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: ActivityNotFoundException) {
                        // fallback: web version of Play Store
                        mainActivity.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://play.google.com/store/apps/details?id=org.telegram.messenger")
                            )
                        )
                    }
                    return true
                }
                // intent:// — standard intent-URI parsing (Play Store pages redirect to them)
                if (url.startsWith("intent://")) {
                    try {
                        val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                        mainActivity.startActivity(intent)
                    } catch (_: Exception) {
                        // ignore — WebView will continue as it can
                    }
                    return true
                }
                return false // Load the URL in the WebView for other links
                // this will fail for non-http(s) links like lampa:// intent:// etc
                //return super.shouldOverrideUrlLoading(view, request)
            }


            // t.me/<bot>?start=tg_... is a landing page whose only job is to jump to
            // tg://. Loading it in the main WebView replaces Lampa's document and
            // destroys the JS that polls the login state, so nothing can refresh the
            // page after the user confirms the login in Telegram. Hand it to the
            // system browser/Telegram instead and keep Lampa alive.
            private fun handleTelegramWebLink(url: String): Boolean {
                if (!isTelegramWebUrl(url)) return false
                try {
                    mainActivity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    debugLog("Telegram web link handed to system: $url")
                } catch (e: ActivityNotFoundException) {
                    debugLog("No activity for Telegram web link $url: ${e.message}")
                    return false // let WebView do its best
                }
                return true
            }

            // Returns true for any tg: URL so WebView never tries to load it
            // (that is what produced net::ERR_UNKNOWN_URL_SCHEME).
            private fun handleTelegramLink(url: String): Boolean {
                if (!isTelegramUrl(url)) return false
                val normalized = normalizeTelegramUrl(url)
                    ?: return true // bare "tg:" — nothing to open, but still swallow it
                debugLog("Telegram link handled: $normalized")
                if (isTelegramInstalled(mainActivity)) {
                    try {
                        mainActivity.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
                        )
                    } catch (e: ActivityNotFoundException) {
                        // Telegram is present but has no handler for this deep link.
                        // Do not send the user to the store for an installed app.
                        debugLog("No activity for Telegram link $normalized: ${e.message}")
                    }
                } else {
                    // App.toast("Telegram app is not installed. Get in on Google Play.")
                    redirectToTelegramPlayStore()
                }
                return true // Indicate that the URL has been handled
            }

            private fun redirectToTelegramPlayStore() {
                // Open the Telegram app page on the Play Store
                val playStoreIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=org.telegram.messenger")
                )
                try {
                    mainActivity.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=org.telegram.messenger")
                        )
                    )
                } catch (_: ActivityNotFoundException) {
                    mainActivity.startActivity(playStoreIntent)
                }
            }

            @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
            override fun onReceivedError( // Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceErrorCompat
            ) {
                if (WebViewFeature.isFeatureSupported(
                        WebViewFeature.WEB_RESOURCE_ERROR_GET_CODE
                    ) &&
                    WebViewFeature.isFeatureSupported(
                        WebViewFeature.WEB_RESOURCE_ERROR_GET_DESCRIPTION
                    )
                ) {
                    debugLog("ERROR ${error.errorCode} ${error.description} on load ${request.url}")
                    if (request.url.toString().trimEnd('/')
                            .equals(MainActivity.LAMPA_URL, true)
                    ) {
                        view.loadUrl("about:blank")
                        // net::ERR_NAME_NOT_RESOLVED [-2]
                        // net::ERR_TIMED_OUT [-8]
                        // ...
                        val reason =
                            view.context.getNetworkErrorString(error.description.toString())
                        val msg = "${
                            view.context.getString(R.string.download_failed_message)
                        } ${MainActivity.LAMPA_URL} – $reason"
                        // net::ERR_INTERNET_DISCONNECTED [-2]
                        val noInternetErr = "net::ERR_INTERNET_DISCONNECTED"
                        if (error.description == noInternetErr) {
                            val html =
                                createErrorHtmlPage(view.context.getNetworkErrorString(noInternetErr))
                            view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                            view.invalidate()
                        } else
                            mainActivity.showUrlInputDialog(msg)
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onReceivedError( // Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                debugLog("ERROR $errorCode $description on load $failingUrl")
                if (failingUrl.toString().trimEnd('/').equals(MainActivity.LAMPA_URL, true)) {
                    view?.loadUrl("about:blank")
                    val reason = App.context.getNetworkErrorString(description.toString())
                    val msg =
                        "${App.context.getString(R.string.download_failed_message)} ${MainActivity.LAMPA_URL} – $reason"
                    val noInternetErr = "net::ERR_INTERNET_DISCONNECTED"
                    if (description == noInternetErr) {
                        view?.apply {
                            val html =
                                createErrorHtmlPage(this.context.getNetworkErrorString(noInternetErr))
                            loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                            invalidate()
                        }
                    } else
                        mainActivity.showUrlInputDialog(msg)
                }
            }

            @SuppressLint("WebViewClientOnReceivedSslError")
            override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?
            ) {
                debugLog("Ignore SSL error: $error")
                handler?.proceed() // Ignore SSL certificate errors
            }
        }

        if (BuildConfig.DEBUG)
            browser?.webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                    when (consoleMessage.messageLevel()) {
                        ConsoleMessage.MessageLevel.LOG -> Log.v(LOG_TAG, consoleMessage.message())
                        ConsoleMessage.MessageLevel.WARNING -> Log.w(LOG_TAG, consoleMessage.message())
                        ConsoleMessage.MessageLevel.ERROR -> Log.e(LOG_TAG, consoleMessage.message())
                        ConsoleMessage.MessageLevel.DEBUG -> Log.d(LOG_TAG, consoleMessage.message())
                        else -> Log.i(LOG_TAG,  consoleMessage.message())
                    }
                    return true
                }

                override fun onJsAlert(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    if (message != null) {
                        App.toast(message)
                    }
                    return false
                }
            }
        

        mainActivity.onBrowserInitCompleted()
    }

    override fun setUserAgentString(ua: String?) {
        browser?.settings?.userAgentString = ua
    }

    override fun getUserAgentString(): String? {
        return browser?.settings?.userAgentString
    }

    @SuppressLint("AddJavascriptInterface", "JavascriptInterface")
    override fun addJavascriptInterface(jsObject: Any, name: String) {
        browser?.addJavascriptInterface(jsObject, name)
    }

    override fun loadUrl(url: String) {
        browser?.loadUrl(url)
    }

    override fun pauseTimers() {
        if (!isDestroyed)
            browser?.pauseTimers()
    }

    override fun resumeTimers() {
        browser?.resumeTimers()
    }

    @RequiresApi(Build.VERSION_CODES.KITKAT)
    override fun evaluateJavascript(script: String, resultCallback: (String) -> Unit) {
        if (!isDestroyed) // late HTTP replies may come after destroy()
            browser?.evaluateJavascript(script, resultCallback)
    }

    override fun clearCache(includeDiskFiles: Boolean) {
        browser?.clearCache(includeDiskFiles)
    }

    override fun setKeepVisible(keep: Boolean) {
        (browser as? LampaWebView)?.keepVisible = keep
    }

    override fun destroy() {
        browser?.let {
            // Remove from parent if attached
            if (it.isAttachedToWindowCompat())
                (it.parent as? ViewGroup)?.removeView(it)
        }
        browser?.stopLoading()
        browser?.destroy()
        isDestroyed = true
    }

    override fun setBackgroundColor(color: Int) {
        browser?.setBackgroundColor(color)
    }

    override fun canGoBack(): Boolean {
        return browser?.canGoBack() == true
    }

    override fun goBack() {
        browser?.goBack()
    }

    override fun setFocus() {
        browser?.requestFocus(View.FOCUS_DOWN)
    }

    override fun getView(): View? {
        return browser
    }

    private fun createErrorHtmlPage(
        errorMessage: String,
        iconColor: String = "#D72828",
        textColor: String = "#E6E6E6"
    ): String {
        return """
        <html>
            <body style="margin:0;padding:0;overflow:hidden;">
                <div style="display:table;width:100%;height:100vh;overflow:hidden;">
                    <div align="center" style="display:table-cell;vertical-align:middle;">
                        <svg width="120" height="120" 
                             style="overflow:visible;enable-background:new 0 0 120 120" 
                             viewBox="0 0 32 32" 
                             xmlns="http://www.w3.org/2000/svg">
                            <g>
                                <circle cx="16" cy="16" r="16" style="fill:$iconColor;"/>
                                <path d="M14.5,25h3v-3h-3V25z M14.5,6v13h3V6H14.5z" 
                                      style="fill:$textColor;"/>
                            </g>
                        </svg>
                        <br/><br/>
                        <p style="color:$textColor;">$errorMessage</p>
                    </div>
                </div>
            </body>
        </html>
        """.trimIndent()
    }
}

/**
 * Whether [url] uses the `tg` scheme.
 *
 * WebView canonicalizes `tg://resolve?...` into `tg:resolve?...` (a single colon),
 * so the scheme — not the `tg://` prefix — must be matched. The scheme is the text
 * before the first colon, which is exactly what `Uri.parse(url).scheme` returns;
 * doing it on the String keeps this pure and unit testable on the JVM.
 */
internal fun isTelegramUrl(url: String): Boolean =
    url.substringBefore(':', "").equals("tg", ignoreCase = true)

/**
 * Normalizes a Telegram deep link to the `tg://` form Telegram expects:
 * `tg:resolve?x` and `tg://resolve?x` both become `tg://resolve?x`.
 * Query and its encoding are kept verbatim.
 *
 * @return the normalized `tg://...` URL, or null when [url] is not a `tg` link
 *         or carries no target at all (bare `tg:`).
 */
internal fun normalizeTelegramUrl(url: String): String? {
    if (!isTelegramUrl(url)) return null
    val rest = url.substringAfter(':', "").trimStart('/')
    if (rest.isEmpty()) return null
    return "tg://$rest"
}

/**
 * Whether [url] is a t.me landing page carrying a Telegram login payload
 * (`t.me/<bot>?start=tg_...`).
 *
 * Such a page only redirects to `tg://`; loading it in the main WebView replaces
 * the Lampa document and kills the login polling, so it must be opened externally.
 * Ordinary t.me links (channels, posts) are left to the WebView.
 */
internal fun isTelegramWebUrl(url: String): Boolean {
    val rest = url.substringAfter("://", "")
    if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) return false
    val host = rest.substringBefore('/').substringBefore('?').substringBefore('#').lowercase()
    if (host != "t.me" && host != "telegram.me" && host != "telegram.dog") return false
    val query = rest.substringAfter('?', "")
    return query.split('&').any { param ->
        val name = param.substringBefore('=')
        name == "start" && (
            param.substringAfter('=', "").startsWith("tg_") ||
                param.substringAfter('=', "").startsWith("qr_")
            )
    }
}

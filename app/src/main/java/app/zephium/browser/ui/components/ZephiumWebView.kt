package app.zephium.browser.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.http.SslError
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import app.zephium.browser.data.AppSettings
import app.zephium.browser.data.BlockerEngine
import app.zephium.browser.data.BrowserTab
import app.zephium.browser.data.ReaderArticle
import app.zephium.browser.data.SearchPolicy
import app.zephium.browser.data.SitePermissionRequest
import app.zephium.browser.data.SslWarningState
import app.zephium.browser.viewmodel.BrowserViewModel
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.util.Locale

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private const val READER_EXTRACTION_JS = """
(function() {
  try {
    var root = document.querySelector('article') || document.querySelector('main') || document.body;
    var title = document.title || '';
    var authorEl = document.querySelector('meta[name="author"], [rel="author"]');
    var byline = authorEl ? (authorEl.getAttribute('content') || authorEl.textContent || '').trim() : '';
    var siteEl = document.querySelector('meta[property="og:site_name"]');
    var siteName = siteEl ? (siteEl.getAttribute('content') || '').trim() : location.hostname.replace(/^www\./, '');
    var blocks = root.querySelectorAll('h1, h2, h3, p, li, blockquote');
    var paragraphs = [];
    for (var i = 0; i < blocks.length && paragraphs.length < 180; i++) {
      var t = (blocks[i].innerText || '').trim();
      if (t.length >= 25) paragraphs.push(t);
    }
    return JSON.stringify({ title: title, byline: byline, siteName: siteName, url: location.href, paragraphs: paragraphs });
  } catch (e) {
    return JSON.stringify({ title: document.title || '', byline: '', siteName: location.hostname, url: location.href, paragraphs: [] });
  }
})();
"""

private const val PAGE_TEXT_JS = """
(function() {
  try {
    return ((document.querySelector('article') || document.querySelector('main') || document.body).innerText || '').slice(0, 12000);
  } catch (e) {
    return '';
  }
})();
"""

private fun buildFocusBlockedHtml(domain: String): String = """
<!doctype html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1" />
<style>
  body { margin: 0; font-family: -apple-system, sans-serif; background: #1a1a1d; color: #f4f4f6;
         display: flex; align-items: center; justify-content: center; min-height: 100vh; padding: 24px; box-sizing: border-box; }
  .card { max-width: 360px; background: #26262a; border: 1px solid rgba(255,255,255,0.1);
          border-radius: 22px; padding: 28px; text-align: center; }
  h1 { font-size: 22px; margin: 0 0 10px; font-weight: 600; }
  p { color: rgba(244,244,246,0.7); font-size: 14px; line-height: 1.5; margin: 0; }
  .pill { display: inline-block; margin-top: 16px; padding: 6px 12px; border-radius: 999px;
          background: rgba(127,179,245,0.16); color: #7fb3f5; font-size: 12px; font-weight: 600; }
</style>
</head>
<body>
  <div class="card">
    <h1>Paused for Focus</h1>
    <p><strong>${domain.replace("<", "&lt;").replace(">", "&gt;")}</strong> is paused until your Zephium focus round ends.</p>
    <div class="pill">Stay with what matters</div>
  </div>
</body>
</html>
""".trimIndent()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ZephiumWebViewHost(
    tab: BrowserTab,
    settings: AppSettings,
    blocker: BlockerEngine,
    isFocusBlocked: (String) -> Boolean,
    webCommand: BrowserViewModel.WebCommand?,
    onCommandConsumed: () -> Unit,
    onStateUpdate: (
        url: String?,
        title: String?,
        progress: Int?,
        isLoading: Boolean?,
        canGoBack: Boolean?,
        canGoForward: Boolean?,
    ) -> Unit,
    onBlocked: (requestUrl: String) -> Unit,
    onDownload: (url: String, contentDisposition: String?, mimeType: String?) -> Unit,
    onFindMatches: (activeOrdinal: Int, count: Int) -> Unit,
    onReaderExtracted: (ReaderArticle) -> Unit,
    onPageTextExtracted: (String) -> Unit,
    onSslWarning: (SslWarningState) -> Unit,
    onPermissionRequest: (SitePermissionRequest) -> Unit,
    onFullscreenViewChanged: (View?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Hold a per-tab WebView map so switching tabs feels instant and preserves scroll/DOM state
    val webViewHolder = remember(tab.id) {
        createConfiguredWebView(
            context = context,
            tab = tab,
            settings = settings,
            blocker = blocker,
            isFocusBlocked = isFocusBlocked,
            onStateUpdate = onStateUpdate,
            onBlocked = onBlocked,
            onDownload = onDownload,
            onFindMatches = onFindMatches,
            onSslWarning = onSslWarning,
            onPermissionRequest = onPermissionRequest,
            onFullscreenViewChanged = onFullscreenViewChanged,
        )
    }

    DisposableEffect(tab.id) {
        onDispose {
            if (tab.isPrivate) {
                webViewHolder.clearHistory()
                webViewHolder.clearCache(true)
                webViewHolder.clearFormData()
            }
            webViewHolder.stopLoading()
            webViewHolder.destroy()
        }
    }

    // Re-apply dynamic settings when changed
    LaunchedEffect(
        settings.javascriptEnabled,
        settings.blockThirdPartyCookies,
        settings.forceDarkWebPages,
        tab.isDesktopSite,
        tab.isPrivate,
    ) {
        applySettings(webViewHolder, tab, settings)
    }

    // Trigger load when the tab URL changes externally
    LaunchedEffect(tab.url, tab.id) {
        val current = webViewHolder.url.orEmpty()
        if (tab.url.isNotBlank() && tab.url != "zephium://newtab" && current != tab.url) {
            if (isFocusBlocked(tab.url)) {
                val host = SearchPolicy.displayHost(tab.url)
                webViewHolder.loadDataWithBaseURL(
                    tab.url,
                    buildFocusBlockedHtml(host),
                    "text/html",
                    "utf-8",
                    null,
                )
            } else {
                val headers = if (settings.doNotTrack) mapOf("DNT" to "1", "Sec-GPC" to "1") else emptyMap()
                webViewHolder.loadUrl(tab.url, headers)
            }
        }
    }

    // Dispatch one-shot commands from BrowserViewModel
    LaunchedEffect(webCommand) {
        when (webCommand) {
            null -> return@LaunchedEffect
            BrowserViewModel.WebCommand.GoBack -> if (webViewHolder.canGoBack()) webViewHolder.goBack()
            BrowserViewModel.WebCommand.GoForward -> if (webViewHolder.canGoForward()) webViewHolder.goForward()
            BrowserViewModel.WebCommand.Reload -> webViewHolder.reload()
            BrowserViewModel.WebCommand.Stop -> webViewHolder.stopLoading()
            is BrowserViewModel.WebCommand.FindAll -> {
                if (webCommand.query.isBlank()) {
                    webViewHolder.clearMatches()
                    onFindMatches(0, 0)
                } else {
                    webViewHolder.findAllAsync(webCommand.query)
                }
            }
            is BrowserViewModel.WebCommand.FindNext -> webViewHolder.findNext(webCommand.forward)
            BrowserViewModel.WebCommand.ClearFind -> webViewHolder.clearMatches()
            BrowserViewModel.WebCommand.ExtractReader -> {
                webViewHolder.evaluateJavascript(READER_EXTRACTION_JS) { raw ->
                    val article = parseReaderResult(raw, tab.url, tab.title)
                    onReaderExtracted(article)
                }
            }
            BrowserViewModel.WebCommand.ExtractPageText -> {
                webViewHolder.evaluateJavascript(PAGE_TEXT_JS) { raw ->
                    val cleaned = unquoteJsString(raw)
                    onPageTextExtracted(cleaned)
                }
            }
            BrowserViewModel.WebCommand.ClearBrowsingData -> {
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                WebStorage.getInstance().deleteAllData()
                webViewHolder.clearCache(true)
                webViewHolder.clearHistory()
            }
        }
        onCommandConsumed()
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = {
            (webViewHolder.parent as? ViewGroup)?.removeView(webViewHolder)
            webViewHolder
        },
        update = { },
    )
}

@SuppressLint("SetJavaScriptEnabled")
private fun createConfiguredWebView(
    context: Context,
    tab: BrowserTab,
    settings: AppSettings,
    blocker: BlockerEngine,
    isFocusBlocked: (String) -> Boolean,
    onStateUpdate: (String?, String?, Int?, Boolean?, Boolean?, Boolean?) -> Unit,
    onBlocked: (String) -> Unit,
    onDownload: (String, String?, String?) -> Unit,
    onFindMatches: (Int, Int) -> Unit,
    onSslWarning: (SslWarningState) -> Unit,
    onPermissionRequest: (SitePermissionRequest) -> Unit,
    onFullscreenViewChanged: (View?) -> Unit,
): WebView {
    val webView = WebView(context)
    webView.layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
    )
    applySettings(webView, tab, settings)

    webView.setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
        onFindMatches(activeMatchOrdinal, numberOfMatches)
    }

    webView.setDownloadListener { url, _, contentDisposition, mimeType, _ ->
        if (url != null) {
            onDownload(url, contentDisposition, mimeType)
        }
    }

    webView.webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            onStateUpdate(
                view?.url,
                view?.title,
                newProgress,
                newProgress < 100,
                view?.canGoBack(),
                view?.canGoForward(),
            )
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            onStateUpdate(view?.url, title, null, null, view?.canGoBack(), view?.canGoForward())
        }

        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
            onFullscreenViewChanged(view)
        }

        override fun onHideCustomView() {
            onFullscreenViewChanged(null)
        }

        override fun onPermissionRequest(request: PermissionRequest?) {
            if (request == null) return
            val origin = request.origin?.host ?: "this site"
            val readable = request.resources.map {
                when (it) {
                    PermissionRequest.RESOURCE_VIDEO_CAPTURE -> "Camera"
                    PermissionRequest.RESOURCE_AUDIO_CAPTURE -> "Microphone"
                    PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID -> "Protected media"
                    else -> "Device access"
                }
            }.distinct()
            onPermissionRequest(
                SitePermissionRequest(
                    origin = origin,
                    permissions = readable,
                    onGrant = { request.grant(request.resources) },
                    onDeny = { request.deny() },
                ),
            )
        }
    }

    webView.webViewClient = object : WebViewClient() {
        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?,
        ): WebResourceResponse? {
            val reqUrl = request?.url?.toString() ?: return null
            if (request.isForMainFrame) return null
            val pageUrl = view?.url
            val shouldBlock = blocker.shouldBlock(
                requestUrl = reqUrl,
                pageUrl = pageUrl,
                blockerEnabled = settings.blockerEnabled,
                pausedSites = settings.pausedBlockerSites,
            )
            if (shouldBlock) {
                onBlocked(reqUrl)
                return WebResourceResponse(
                    "text/plain",
                    "utf-8",
                    204,
                    "Blocked by Zephium Shield",
                    emptyMap(),
                    ByteArrayInputStream(ByteArray(0)),
                )
            }
            return null
        }

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
        ): Boolean {
            val targetUrl = request?.url?.toString() ?: return true
            val scheme = request.url?.scheme?.lowercase(Locale.ROOT) ?: return true
            if (scheme != "http" && scheme != "https") {
                return true
            }
            if (isFocusBlocked(targetUrl)) {
                val host = SearchPolicy.displayHost(targetUrl)
                view?.loadDataWithBaseURL(
                    targetUrl,
                    buildFocusBlockedHtml(host),
                    "text/html",
                    "utf-8",
                    null,
                )
                return true
            }
            return false
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            onStateUpdate(url, view?.title, 10, true, view?.canGoBack(), view?.canGoForward())
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            onStateUpdate(url, view?.title, 100, false, view?.canGoBack(), view?.canGoForward())
            val pageHost = url?.let { SearchPolicy.displayHost(it) }.orEmpty()
            val paused = pageHost.isNotBlank() && blocker.isHostPaused(pageHost, settings.pausedBlockerSites)
            if (settings.blockerEnabled && !paused) {
                blocker.buildCosmeticHidingScript()?.let { script ->
                    view?.evaluateJavascript(script, null)
                }
            }
        }

        override fun onReceivedSslError(
            view: WebView?,
            handler: SslErrorHandler?,
            error: SslError?,
        ) {
            if (handler == null) return
            onSslWarning(
                SslWarningState(
                    url = error?.url ?: view?.url.orEmpty(),
                    errorCode = error?.primaryError ?: -1,
                    onProceed = { handler.proceed() },
                    onCancel = { handler.cancel() },
                ),
            )
        }
    }

    return webView
}

@SuppressLint("SetJavaScriptEnabled")
private fun applySettings(webView: WebView, tab: BrowserTab, settings: AppSettings) {
    val ws = webView.settings
    ws.javaScriptEnabled = settings.javascriptEnabled
    ws.domStorageEnabled = !tab.isPrivate
    ws.databaseEnabled = !tab.isPrivate
    ws.setSupportZoom(true)
    ws.builtInZoomControls = true
    ws.displayZoomControls = false
    ws.useWideViewPort = true
    ws.loadWithOverviewMode = true
    ws.javaScriptCanOpenWindowsAutomatically = false
    ws.allowFileAccess = false
    ws.allowContentAccess = false
    ws.mediaPlaybackRequiresUserGesture = true
    ws.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    ws.cacheMode = if (tab.isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
    ws.userAgentString = if (tab.isDesktopSite) DESKTOP_USER_AGENT else null

    val cookies = CookieManager.getInstance()
    cookies.setAcceptCookie(!tab.isPrivate)
    cookies.setAcceptThirdPartyCookies(webView, !tab.isPrivate && !settings.blockThirdPartyCookies)

    if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
        WebSettingsCompat.setSafeBrowsingEnabled(ws, true)
    }
    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
        WebSettingsCompat.setAlgorithmicDarkeningAllowed(ws, settings.forceDarkWebPages)
    }
}

private fun unquoteJsString(raw: String?): String {
    if (raw.isNullOrBlank() || raw == "null") return ""
    return runCatching {
        JSONObject("{\"v\":$raw}").getString("v")
    }.getOrDefault(raw.trim('"'))
}

private fun parseReaderResult(raw: String?, fallbackUrl: String, fallbackTitle: String): ReaderArticle {
    val jsonText = unquoteJsString(raw)
    return runCatching {
        val obj = JSONObject(jsonText)
        val arr = obj.optJSONArray("paragraphs")
        val paragraphs = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        }
        ReaderArticle(
            title = obj.optString("title").ifBlank { fallbackTitle },
            byline = obj.optString("byline"),
            siteName = obj.optString("siteName").ifBlank { SearchPolicy.displayHost(fallbackUrl) },
            paragraphs = paragraphs.ifEmpty { listOf("No readable article text was detected on this page.") },
            url = obj.optString("url").ifBlank { fallbackUrl },
        )
    }.getOrElse {
        ReaderArticle(
            title = fallbackTitle,
            byline = "",
            siteName = SearchPolicy.displayHost(fallbackUrl),
            paragraphs = listOf("Unable to extract reader view for this page."),
            url = fallbackUrl,
        )
    }
}

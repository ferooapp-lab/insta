package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.JsResult
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.automation.InstagramAutomationEngine
import com.example.data.model.AutomationMode
import com.example.data.model.AutomationSettings
import com.example.data.repository.ScriptOverrideStore
import java.util.Locale

const val INSTAGRAM_HOME_URL = "https://www.instagram.com/"
const val INSTAGRAM_STORIES_HINT = "https://www.instagram.com/"
const val BUNDLED_SCRIPT_ASSET = "instagram_unfollower.js"

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private const val MOBILE_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

private class TakipWebBridge(
    private val context: Context,
    private val webViewRef: () -> WebView?,
    private val onCopied: (String) -> Unit,
    private val onSaveLiveScan: (String) -> Unit,
    private val onAutomationEvent: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun isTrustedOrigin(): Boolean {
        val currentHost = webViewRef()?.url?.let { runCatching { Uri.parse(it).host?.lowercase(Locale.ROOT) }.getOrNull() }
        return currentHost == "www.instagram.com"
    }

    @JavascriptInterface
    fun copyText(text: String) {
        mainHandler.post {
            if (!isTrustedOrigin()) return@post
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return@post
            cm.setPrimaryClip(ClipData.newPlainText("Instagram Takip Etmeyenler", text))
            val count = text.lines().count { it.isNotBlank() }
            onCopied("$count kullanıcı adı panoya kopyalandı.")
        }
    }

    @JavascriptInterface
    fun saveLiveScan(jsonPayload: String) {
        mainHandler.post {
            if (!isTrustedOrigin()) return@post
            onSaveLiveScan(jsonPayload)
        }
    }

    @JavascriptInterface
    fun onAutomationEvent(jsonPayload: String) {
        mainHandler.post {
            if (!isTrustedOrigin()) return@post
            onAutomationEvent(jsonPayload)
        }
    }
}

private data class PendingAutomationStart(
    val settings: AutomationSettings,
    val dailyActionsUsed: Int,
    val whitelist: Set<String>,
    val overrideMode: String? = null,
    val initialLikes: Int = 0,
    val initialFeedLikes: Int = 0,
    val initialStoryLikes: Int = 0,
    val initialSkipped: Int = 0
)

@Stable
class InstagramWebController(
    private val context: Context,
    private val scriptStore: ScriptOverrideStore,
    private val onMessage: (String, Boolean) -> Unit,
    private val onLiveScanCaptured: (String) -> Unit,
    private val onAutomationEvent: (String) -> Unit,
    private val onAutomationInterrupted: (String) -> Unit = {}
) {
    var webView: WebView? = null
        private set

    var currentUrl by mutableStateOf(INSTAGRAM_HOME_URL)
        private set

    var loadProgress by mutableIntStateOf(0)
        private set

    var isLoading by mutableStateOf(true)
        private set

    var hasSessionCookie by mutableStateOf(false)
        private set

    var isDesktopMode by mutableStateOf(false)
        private set

    var panelInjected by mutableStateOf(false)
        private set

    var jsAlertMessage by mutableStateOf<String?>(null)
    var jsConfirmMessage by mutableStateOf<Pair<String, JsResult>?>(null)
    var loadErrorMessage by mutableStateOf<String?>(null)
    var showLogoutDialog by mutableStateOf(false)

    private var pendingAutomationStart: PendingAutomationStart? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    fun refreshSessionState() {
        val cookies = CookieManager.getInstance().getCookie(INSTAGRAM_HOME_URL).orEmpty()
        hasSessionCookie = cookies.contains("ds_user_id=") && cookies.contains("csrftoken=")
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun obtainWebView(): WebView {
        webView?.let { return it }

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)

        val wv = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                useWideViewPort = isDesktopMode
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                userAgentString = if (isDesktopMode) DESKTOP_USER_AGENT else MOBILE_USER_AGENT
                mediaPlaybackRequiresUserGesture = true
            }
            cm.setAcceptThirdPartyCookies(this, true)

            addJavascriptInterface(
                TakipWebBridge(
                    context = context.applicationContext,
                    webViewRef = { webView },
                    onCopied = { msg -> onMessage(msg, false) },
                    onSaveLiveScan = onLiveScanCaptured,
                    onAutomationEvent = onAutomationEvent
                ),
                "TakipAnalizBridge"
            )

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    loadProgress = newProgress
                    isLoading = newProgress in 1..99
                    if (newProgress == 100) {
                        refreshSessionState()
                    }
                }

                override fun onJsAlert(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    jsAlertMessage = message ?: ""
                    result?.confirm()
                    return true
                }

                override fun onJsConfirm(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    if (result != null) {
                        jsConfirmMessage = (message ?: "") to result
                        return true
                    }
                    return false
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
                    if (scheme != "https" && scheme != "http") {
                        return true
                    }
                    val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
                    val allowedInWebView =
                        host == "instagram.com" ||
                            host.endsWith(".instagram.com") ||
                            host == "facebook.com" ||
                            host.endsWith(".facebook.com") ||
                            host == "meta.com" ||
                            host.endsWith(".meta.com")
                    return if (allowedInWebView) {
                        false
                    } else {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }
                        true
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    if (!url.isNullOrBlank()) {
                        currentUrl = url
                    }
                    loadErrorMessage = null
                    isLoading = true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    if (!url.isNullOrBlank()) {
                        currentUrl = url
                    }
                    isLoading = false
                    refreshSessionState()
                    CookieManager.getInstance().flush()
                    if (isOnInstagramWww()) {
                        view?.evaluateJavascript(
                            InstagramAutomationEngine.buildBridgeBootstrapJs(),
                            null
                        )
                        val pending = pendingAutomationStart
                        if (pending != null) {
                            pendingAutomationStart = null
                            mainHandler.postDelayed({
                                val activeWv = webView
                                if (activeWv != null && isOnInstagramWww() && hasSessionCookie) {
                                    injectAutomationScript(activeWv, pending)
                                } else {
                                    onAutomationInterrupted("Sayfa yüklenemediği için otomasyon başlatılamadı.")
                                }
                            }, 900L)
                        }
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        isLoading = false
                        pendingAutomationStart = null
                        onAutomationInterrupted("Bağlantı hatası nedeniyle otomasyon durduruldu.")
                        loadErrorMessage = error?.description?.toString()
                            ?: "Instagram sayfası yüklenemedi. İnternet bağlantınızı kontrol edin."
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    panelInjected = false
                    isLoading = false
                    pendingAutomationStart = null
                    webView = null
                    onAutomationInterrupted("Tarayıcı yeniden başlatıldığı için otomasyon durduruldu.")
                    loadErrorMessage = "Tarayıcı motoru yeniden başlatıldı. Tekrar denemek için Yenile'ye dokunun."
                    runCatching { view?.destroy() }
                    return true
                }
            }

            loadUrl(INSTAGRAM_HOME_URL)
        }

        webView = wv
        return wv
    }

    fun isOnInstagramWww(): Boolean {
        val host = runCatching { Uri.parse(currentUrl).host?.lowercase(Locale.ROOT) }.getOrNull()
        return host == "www.instagram.com"
    }

    fun launchUnfollowerPanel() {
        val wv = webView ?: return
        refreshSessionState()

        if (!isOnInstagramWww()) {
            onMessage("Önce www.instagram.com sayfasına gidiliyor, açılınca tekrar Paneli Aç'a dokunun.", false)
            wv.loadUrl(INSTAGRAM_HOME_URL)
            return
        }

        if (!hasSessionCookie) {
            onMessage("Önce Instagram hesabınıza giriş yapın, ardından Paneli Aç'a dokunun.", true)
            return
        }

        val (script, isCustom) = try {
            scriptStore.loadActiveUnfollowerJs()
        } catch (e: Exception) {
            onMessage("Betik okunamadı: ${e.localizedMessage}", true)
            return
        }

        wv.evaluateJavascript(InstagramAutomationEngine.buildBridgeBootstrapJs()) {
            wv.evaluateJavascript(script) {
                panelInjected = true
                val label = if (isCustom) "Özel JS paneli açıldı." else "Instagram Takip Etmeyenler v2.5.2 paneli açıldı."
                onMessage(label, false)
            }
        }
    }

    fun pullLastScanFromWebView() {
        val wv = webView ?: run {
            onMessage("Önce Tara sekmesini açın.", true)
            return
        }
        if (!isOnInstagramWww()) {
            onMessage("Tarama sonucu yalnızca www.instagram.com açıkken alınabilir.", true)
            return
        }
        wv.evaluateJavascript(InstagramAutomationEngine.buildBridgeBootstrapJs()) {
            wv.evaluateJavascript(InstagramAutomationEngine.buildPullLastScanJs()) { result ->
                when (result?.trim('"')) {
                    "empty" -> onMessage("Henüz tamamlanmış canlı tarama sonucu bulunamadı.", false)
                    "not_ready" -> onMessage("Instagram oturumu hazır değil.", true)
                    "error" -> onMessage("Tarama sonucu okunurken hata oluştu.", true)
                    else -> Unit
                }
            }
        }
    }

    fun currentProfileUsernameOrNull(): String? {
        val path = runCatching { Uri.parse(currentUrl).path.orEmpty() }.getOrDefault("")
        val match = Regex("""^/([A-Za-z0-9._]{1,30})(?:/(?:followers|following)?)?/?$""").find(path)
        val user = match?.groupValues?.getOrNull(1)?.lowercase(Locale.ROOT) ?: return null
        val reserved = setOf("explore", "reels", "stories", "direct", "accounts", "p", "reel", "about", "developer")
        return if (user in reserved) null else user
    }

    private fun injectAutomationScript(wv: WebView, req: PendingAutomationStart) {
        val customJs = scriptStore.loadCustomAutomationJsOrNull()
        val js = if (customJs != null && req.overrideMode == null) {
            InstagramAutomationEngine.buildCustomAutomationWrapperJs(
                settings = req.settings,
                dailyActionsUsed = req.dailyActionsUsed,
                whitelist = req.whitelist,
                customJs = customJs
            )
        } else {
            InstagramAutomationEngine.buildStartAutomationJs(
                settings = req.settings,
                dailyActionsUsed = req.dailyActionsUsed,
                whitelist = req.whitelist,
                overrideMode = req.overrideMode,
                initialLikes = req.initialLikes,
                initialFeedLikes = req.initialFeedLikes,
                initialStoryLikes = req.initialStoryLikes,
                initialSkipped = req.initialSkipped
            )
        }
        wv.evaluateJavascript(InstagramAutomationEngine.buildBridgeBootstrapJs()) {
            wv.evaluateJavascript(js, null)
        }
    }

    fun continueComboToFeed(
        settings: AutomationSettings,
        dailyActionsUsed: Int,
        whitelist: Set<String>,
        likesSoFar: Int,
        feedLikesSoFar: Int,
        storyLikesSoFar: Int,
        skippedSoFar: Int
    ) {
        val wv = webView ?: return
        val req = PendingAutomationStart(
            settings = settings,
            dailyActionsUsed = dailyActionsUsed,
            whitelist = whitelist,
            overrideMode = "FEED",
            initialLikes = likesSoFar,
            initialFeedLikes = feedLikesSoFar,
            initialStoryLikes = storyLikesSoFar,
            initialSkipped = skippedSoFar
        )
        pendingAutomationStart = req
        wv.loadUrl(INSTAGRAM_HOME_URL)
    }

    fun startAutomation(
        settings: AutomationSettings,
        dailyActionsUsed: Int,
        whitelist: Set<String>
    ): Boolean {
        val wv = webView ?: obtainWebView()
        refreshSessionState()
        val req = PendingAutomationStart(settings, dailyActionsUsed, whitelist)
        val path = runCatching { Uri.parse(currentUrl).path.orEmpty() }.getOrDefault("")

        if (!isOnInstagramWww()) {
            val targetUrl = if (settings.mode == AutomationMode.PROFILE_FOLLOW && settings.targetUsername.isNotBlank()) {
                "https://www.instagram.com/${settings.targetUsername.trim().removePrefix("@").lowercase(Locale.ROOT)}/"
            } else {
                INSTAGRAM_HOME_URL
            }
            pendingAutomationStart = req
            onMessage("Instagram açılıyor; yüklendiğinde otomasyon otomatik başlayacak.", false)
            wv.loadUrl(targetUrl)
            return true
        }

        if (!hasSessionCookie) {
            onMessage("Önce Instagram hesabınıza giriş yapın, ardından otomasyonu başlatın.", true)
            return false
        }

        when (settings.mode) {
            AutomationMode.FEED -> {
                if (path.isNotEmpty() && path != "/") {
                    pendingAutomationStart = req
                    onMessage("Instagram ana sayfasına geçiliyor…", false)
                    wv.loadUrl(INSTAGRAM_HOME_URL)
                    return true
                }
            }
            AutomationMode.STORIES, AutomationMode.COMBO -> {
                val alreadyInStories = path.startsWith("/stories/")
                val onHome = path.isEmpty() || path == "/"
                if (!alreadyInStories && !onHome) {
                    pendingAutomationStart = req
                    onMessage("Instagram ana sayfasına geçiliyor, ardından hikayeler açılacak…", false)
                    wv.loadUrl(INSTAGRAM_HOME_URL)
                    return true
                }
            }
            AutomationMode.PROFILE_FOLLOW -> {
                val desiredUser = settings.targetUsername.trim().removePrefix("@").lowercase(Locale.ROOT)
                val currentProfile = currentProfileUsernameOrNull()
                if (desiredUser.isNotBlank() && currentProfile != desiredUser) {
                    pendingAutomationStart = req
                    onMessage("@$desiredUser profiline gidiliyor…", false)
                    wv.loadUrl("https://www.instagram.com/$desiredUser/")
                    return true
                }
                if (desiredUser.isBlank() && currentProfile == null) {
                    onMessage("Otomatik takip için bir profil adı girin veya önce Tara'da bir profile girin.", true)
                    return false
                }
            }
        }

        pendingAutomationStart = null
        injectAutomationScript(wv, req)
        return true
    }

    fun pauseAutomation() {
        webView?.evaluateJavascript(InstagramAutomationEngine.PAUSE_JS, null)
    }

    fun resumeAutomation() {
        webView?.evaluateJavascript(InstagramAutomationEngine.RESUME_JS, null)
    }

    fun stopAutomation() {
        pendingAutomationStart = null
        webView?.evaluateJavascript(InstagramAutomationEngine.STOP_JS, null)
    }

    fun reload() {
        panelInjected = false
        pendingAutomationStart = null
        loadErrorMessage = null
        onAutomationInterrupted("Sayfa yenilendiği için otomasyon durduruldu.")
        val wv = webView
        if (wv != null) wv.reload() else obtainWebView()
    }

    fun goHome() {
        panelInjected = false
        pendingAutomationStart = null
        loadErrorMessage = null
        val wv = webView
        if (wv != null) wv.loadUrl(INSTAGRAM_HOME_URL) else obtainWebView()
    }

    fun toggleDesktopMode() {
        isDesktopMode = !isDesktopMode
        panelInjected = false
        pendingAutomationStart = null
        onAutomationInterrupted("Görünüm değiştirildiği için otomasyon durduruldu.")
        webView?.apply {
            settings.userAgentString = if (isDesktopMode) DESKTOP_USER_AGENT else MOBILE_USER_AGENT
            settings.useWideViewPort = isDesktopMode
            reload()
        }
        onMessage(
            if (isDesktopMode) "Masaüstü görünümüne geçildi." else "Mobil görünüme geçildi.",
            false
        )
    }

    fun clearSessionAndCookies() {
        stopAutomation()
        onAutomationInterrupted("Oturum kapatıldığı için otomasyon durduruldu.")
        val cm = CookieManager.getInstance()
        cm.removeAllCookies {
            cm.flush()
            hasSessionCookie = false
            panelInjected = false
            webView?.apply {
                clearCache(true)
                clearHistory()
                evaluateJavascript(
                    "try { localStorage.clear(); sessionStorage.clear(); } catch (_) {}",
                    null
                )
                loadUrl(INSTAGRAM_HOME_URL)
            }
            onMessage("Oturum çerezleri ve yerel veriler temizlendi.", false)
        }
    }

    fun setTabVisible(visible: Boolean, keepJsAlive: Boolean) {
        val wv = webView ?: return
        if (visible) {
            wv.onResume()
        } else {
            // Pause active HTML5 video decoders so Chromium's ImageReader queue never overflows
            wv.evaluateJavascript(
                "try { document.querySelectorAll('video').forEach(v => { v.pause(); v.preload = 'none'; }); } catch (_) {}",
                null
            )
            if (!keepJsAlive) {
                wv.onPause()
            }
        }
    }

    fun canGoBack(): Boolean = webView?.canGoBack() == true

    fun goBack() {
        webView?.goBack()
    }

    fun destroy() {
        mainHandler.removeCallbacksAndMessages(null)
        stopAutomation()
        webView?.apply {
            evaluateJavascript(
                "try { document.querySelectorAll('video').forEach(v => v.pause()); } catch (_) {}",
                null
            )
            stopLoading()
            onPause()
            removeJavascriptInterface("TakipAnalizBridge")
            destroy()
        }
        webView = null
    }
}

@Composable
fun LiveScannerScreen(
    controller: InstagramWebController,
    activeScriptBadge: String,
    isAutomationRunning: Boolean,
    activeAutomationMode: AutomationMode,
    automationStatusText: String,
    sessionCount: Int,
    sessionLimit: Int,
    onStopAutomation: () -> Unit,
    onOpenScanResults: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onBackToLanding: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (controller.jsAlertMessage != null) {
        AlertDialog(
            onDismissRequest = { controller.jsAlertMessage = null },
            title = { Text("Instagram Panel Uyarısı") },
            text = { Text(controller.jsAlertMessage.orEmpty()) },
            confirmButton = {
                TextButton(onClick = { controller.jsAlertMessage = null }) {
                    Text("Tamam")
                }
            }
        )
    }

    controller.jsConfirmMessage?.let { (message, jsResult) ->
        AlertDialog(
            onDismissRequest = {
                jsResult.cancel()
                controller.jsConfirmMessage = null
            },
            title = { Text("Onay") },
            text = { Text(message) },
            confirmButton = {
                TextButton(
                    onClick = {
                        jsResult.confirm()
                        controller.jsConfirmMessage = null
                    }
                ) {
                    Text("Tamam")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        jsResult.cancel()
                        controller.jsConfirmMessage = null
                    }
                ) {
                    Text("İptal")
                }
            }
        )
    }

    if (controller.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { controller.showLogoutDialog = false },
            title = { Text("Oturumu Kapat") },
            text = {
                Text("Bu uygulama içindeki Instagram çerezleri ve geçici tarama kayıtları temizlenecek. Devam edilsin mi?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        controller.showLogoutDialog = false
                        controller.clearSessionAndCookies()
                    }
                ) {
                    Text("Temizle ve Çık", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { controller.showLogoutDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        val accentGradient = Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary
            )
        )

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBackToLanding,
                        modifier = Modifier.testTag("back_to_landing_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Ana sayfaya dön",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "TakipAnaliz",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (controller.hasSessionCookie) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.secondary
                                        }
                                    )
                            )
                            Text(
                                text = if (controller.hasSessionCookie) "Oturum Açık · $activeScriptBadge" else "Instagram'a giriş yapın · $activeScriptBadge",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (controller.hasSessionCookie) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    // Gradient launch CTA pill
                    Surface(
                        onClick = { controller.launchUnfollowerPanel() },
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .background(accentGradient)
                            .testTag("launch_unfollower_panel_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.live_panel_launch),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isAutomationRunning) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 8.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                MaterialTheme.shapes.medium
                            )
                            .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeAutomationMode == AutomationMode.PROFILE_FOLLOW) Icons.Filled.PersonAdd else Icons.Filled.Favorite,
                                    contentDescription = "İşlem sayacı",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "$sessionCount/$sessionLimit",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = automationStatusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onStopAutomation,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "Durdur",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Clean sleek action pill row (all 48dp touch targets)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = if (controller.isDesktopMode) "Masaüstü" else "Mobil",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Row {
                        IconButton(
                            onClick = { controller.goHome() },
                            modifier = Modifier.testTag("webview_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = "Instagram ana sayfası",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { controller.reload() },
                            modifier = Modifier.testTag("webview_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Sayfayı yenile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { controller.toggleDesktopMode() },
                            modifier = Modifier.testTag("webview_ua_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (controller.isDesktopMode) Icons.Outlined.Smartphone else Icons.Outlined.DesktopWindows,
                                contentDescription = if (controller.isDesktopMode) "Mobil görünüme geç" else "Masaüstü görünüme geç",
                                tint = if (controller.isDesktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenScanResults,
                            modifier = Modifier.testTag("open_scan_results_from_live")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Assessment,
                                contentDescription = "Tarama sonuçlarını görüntüle",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier.testTag("open_admin_panel_from_live")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Code,
                                contentDescription = "Admin paneli ve JS kodu yönetimi",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { controller.showLogoutDialog = true },
                            modifier = Modifier.testTag("webview_logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Logout,
                                contentDescription = "Oturumu kapat ve çerezleri temizle",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = controller.isLoading) {
                    LinearProgressIndicator(
                        progress = { (controller.loadProgress / 100f).coerceIn(0.05f, 1f) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                    )
                }
                if (!controller.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (controller.loadErrorMessage == null) {
                AndroidView(
                    factory = { controller.obtainWebView() },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("instagram_live_webview")
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Sayfa Yüklenemedi",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = controller.loadErrorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { controller.reload() },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("webview_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tekrar Dene")
                    }
                }
            }
        }
    }
}

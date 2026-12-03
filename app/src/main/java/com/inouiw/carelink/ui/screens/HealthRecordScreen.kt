package com.inouiw.carelink.ui.screens

// What it does: shows the test results and GP health record web page inside the app.

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.PrimaryButton
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.HealthRecordIntent
import com.inouiw.carelink.ui.viewmodel.HealthRecordUiState
import com.inouiw.carelink.ui.viewmodel.HealthRecordViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.ui.theme.Border
import com.inouiw.carelink.ui.theme.Body
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Magenta
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.OnPurpleSoft
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.PurpleChip
import com.inouiw.carelink.ui.theme.PurpleTint
import com.inouiw.carelink.ui.theme.SurfaceWhite
import org.json.JSONObject

// Where the web page lives. HOSTED_URL is the GitHub Pages link.
// trustedOrigins lists the sites allowed to talk to the app's bridge.
/**
 * Where the partner web page lives.
 * Leave HOSTED_URL empty to use the copy bundled in app/src/main/assets/web,
 * served over https://appassets.androidplatform.net by WebViewAssetLoader.
 * After deploying the /hosting folder (Firebase Hosting / GitHub Pages), paste the URL here.
 */
object WebContent {
    const val HOSTED_URL = "https://manojmourya2505.github.io/carelink-android/"
    private val BUNDLED_URL = "https://${WebViewAssetLoader.DEFAULT_DOMAIN}/assets/web/index.html"

    val baseUrl: String get() = HOSTED_URL.ifBlank { BUNDLED_URL }

    /** Origins allowed to talk to the native bridge. Nothing else can call it. */
    val trustedOrigins: Set<String>
        get() = buildSet {
            add("https://${WebViewAssetLoader.DEFAULT_DOMAIN}")
            if (HOSTED_URL.isNotBlank()) Uri.parse(HOSTED_URL).let { add("${it.scheme}://${it.host}") }
        }
}

// The two sections of the web page. Each one jumps to an anchor on the page.
enum class WebSection(val anchor: String, val title: String) {
    Results("results", "Test results"),
    Record("record", "Health record"),
}

// Connects the web page screen to its ViewModel.
@Composable
fun HealthRecordRoute(
    section: WebSection,
    onBack: () -> Unit,
    onOpenAppointments: () -> Unit,
    viewModel: HealthRecordViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HealthRecordScreen(
        section = section,
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onOpenAppointments = onOpenAppointments,
    )
}

// Draws the purple header, the loading bar, the page (or an error with Try again), and the footer.
@Composable
fun HealthRecordScreen(
    section: WebSection,
    state: HealthRecordUiState,
    onIntent: (HealthRecordIntent) -> Unit,
    onBack: () -> Unit,
    onOpenAppointments: () -> Unit,
) {
    StatusBarIcons(lightIcons = true)

    Column(Modifier.fillMaxSize().background(SurfaceWhite)) {
        // ---- Native header
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(Purple)
                .statusBarsPadding()
                .padding(start = 4.dp, end = 4.dp, bottom = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(56.dp)) {
                IconButton(onClick = onBack) { CareIcon(R.drawable.ic_back, "Back", Color.White) }
                Text(
                    section.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                IconButton(onClick = onBack) { CareIcon(R.drawable.ic_close, "Close", Color.White, size = 22.dp) }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .fillMaxWidth()
                    .background(PurpleChip, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                CareIcon(R.drawable.ic_lock, null, OnPurpleSoft, size = 16.dp)
                Text("Secure page from your GP's online service", style = MaterialTheme.typography.bodySmall, color = OnPurpleSoft)
            }
        }
        LinearProgressIndicator(
            progress = { if (state.progress >= 1f) 1f else state.progress },
            color = Magenta,
            trackColor = PurpleTint,
            modifier = Modifier.fillMaxWidth().height(3.dp)
        )

        // ---- Web content
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                LocalInspectionMode.current ->
                    Text("WebView (shows on device)", color = Muted, modifier = Modifier.align(Alignment.Center))
                state.loadFailed -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.align(Alignment.Center).padding(32.dp)
                ) {
                    Text(
                        "We couldn't load this page. Check your connection and try again.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Body,
                        textAlign = TextAlign.Center
                    )
                    PrimaryButton("Try again", onClick = { onIntent(HealthRecordIntent.TryAgain) })
                }
                else -> PartnerWebView(
                    url = "${WebContent.baseUrl}#${section.anchor}",
                    reloadKey = state.reloadKey,
                    onProgress = { onIntent(HealthRecordIntent.PageProgress(it)) },
                    onError = { onIntent(HealthRecordIntent.PageFailed) },
                    onBridgeClose = onBack,
                    onBridgeOpenAppointments = onOpenAppointments,
                )
            }
        }

        // ---- Native footer
        HorizontalDivider(color = Border)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            CareIcon(R.drawable.ic_code, null, Muted, size = 16.dp)
            Text("Shown inside CareLink · web page talks to the app via a secure bridge", style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

// The WebView itself. JavaScript is on, but the app's bridge only answers trusted addresses.
// Any other link opens in the browser, never inside the app.
@SuppressLint("SetJavaScriptEnabled", "RequiresFeature")
@Composable
private fun PartnerWebView(
    url: String,
    reloadKey: Int,
    onProgress: (Float) -> Unit,
    onError: () -> Unit,
    onBridgeClose: () -> Unit,
    onBridgeOpenAppointments: () -> Unit,
) {
    val close by rememberUpdatedState(onBridgeClose)
    val openAppointments by rememberUpdatedState(onBridgeOpenAppointments)
    val trusted = WebContent.trustedOrigins

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            val assetLoader = WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                .build()

            WebView(context).apply {
                settings.javaScriptEnabled = true          // needed for the bridge; only trusted origins can use it
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                        assetLoader.shouldInterceptRequest(request.url)

                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val origin = "${request.url.scheme}://${request.url.host}"
                        if (origin in trusted) return false
                        // Anything else opens in the browser, never inside the app.
                        runCatching { view.context.startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                        return true
                    }

                    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                        if (request.isForMainFrame) onError()
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) = onProgress(newProgress / 100f)
                }

                // Native bridge: origin-scoped, so a page from another site can't call it.
                if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
                    WebViewCompat.addWebMessageListener(this, "CareLinkBridge", trusted) { _, message, _, isMainFrame, _ ->
                        if (!isMainFrame) return@addWebMessageListener
                        val action = runCatching { JSONObject(message.data.orEmpty()).optString("action") }.getOrNull()
                        when (action) {
                            "close" -> close()
                            "openAppointments" -> openAppointments()
                        }
                    }
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.tag != reloadKey) {
                if (webView.tag != null) webView.reload()
                webView.tag = reloadKey
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HealthRecordPreview() {
    CareLinkTheme {
        HealthRecordScreen(WebSection.Results, HealthRecordUiState(), onIntent = {}, onBack = {}, onOpenAppointments = {})
    }
}

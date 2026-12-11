package com.morphic.studio.ui.explore

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.ui.MorphicV2State
import com.morphic.studio.ui.components.MechanicalSearchBar
import com.morphic.studio.ui.components.mechanicalClick
import com.morphic.studio.ui.theme.MechColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ExploreScreen(
    uiState: MorphicV2State,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String, DesignSource) -> Unit,
    onSwitchSource: (DesignSource) -> Unit,
    onBrowserNavigated: (String, String?) -> Unit,
    onBookmarkPage: () -> Unit,
    onScanViewport: (Bitmap, String, String) -> Unit
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedToken by remember { mutableStateOf(-1L) }
    var loadProgress by remember { mutableIntStateOf(100) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Search Input Bar
        MechanicalSearchBar(
            value = uiState.exploreQuery,
            onValueChange = onQueryChange,
            placeholder = "Search millions of designs (e.g. habit tracker iOS)...",
            onSubmit = { onSubmitSearch(uiState.exploreQuery, uiState.activeSource) }
        )

        // Source Switcher Rail
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DesignSource.entries.forEach { src ->
                val active = uiState.activeSource == src
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) MechColors.SignalOrange else MechColors.Chassis)
                        .border(
                            1.dp,
                            if (active) MechColors.SignalOrange else MechColors.Hairline,
                            RoundedCornerShape(6.dp)
                        )
                        .mechanicalClick { onSwitchSource(src) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = src.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color(0xFF0A0B0D) else MechColors.TextPrimary
                    )
                    Text(
                        text = src.scaleBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF0A0B0D).copy(alpha = 0.72f) else MechColors.TextMuted
                    )
                }
            }
        }

        // Browser Navigation + SCAN SPECS Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MechColors.Chassis)
                .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BrowserIconBtn(Icons.AutoMirrored.Rounded.ArrowBack, "Back") {
                    if (webViewRef?.canGoBack() == true) webViewRef?.goBack()
                }
                BrowserIconBtn(Icons.AutoMirrored.Rounded.ArrowForward, "Forward") {
                    if (webViewRef?.canGoForward() == true) webViewRef?.goForward()
                }
                BrowserIconBtn(Icons.Rounded.Refresh, "Reload") {
                    webViewRef?.reload()
                }
                BrowserIconBtn(Icons.Rounded.BookmarkAdd, "Bookmark") {
                    onBookmarkPage()
                }
            }

            // One-Tap Live Viewport Spec Deconstructor
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MechColors.SignalOrange)
                    .mechanicalClick(enabled = !uiState.isAnalyzingScreen) {
                        val wv = webViewRef ?: return@mechanicalClick
                        val bmp = captureWebViewViewport(wv) ?: return@mechanicalClick
                        onScanViewport(bmp, uiState.activeSource.title, uiState.currentBrowserUrl)
                    }
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (uiState.isAnalyzingScreen) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(13.dp),
                        strokeWidth = 1.8.dp,
                        color = Color(0xFF0A0B0D)
                    )
                    Text(
                        text = "SCANNING...",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF0A0B0D)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.DocumentScanner,
                        contentDescription = "Scan Specs",
                        tint = Color(0xFF0A0B0D),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "SCAN SPECS",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF0A0B0D)
                    )
                }
            }
        }

        // Hardware-Accelerated Endless WebView Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(MechColors.RecessedWell)
                .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(10.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            builtInZoomControls = true
                            displayZoomControls = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            userAgentString =
                                "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (!url.isNullOrBlank()) {
                                    onBrowserNavigated(url, view?.title)
                                }
                            }
                        }
                        lastLoadedToken = uiState.exploreLoadToken
                        loadUrl(uiState.exploreUrl)
                        webViewRef = this
                    }
                },
                update = { wv ->
                    webViewRef = wv
                    if (lastLoadedToken != uiState.exploreLoadToken) {
                        lastLoadedToken = uiState.exploreLoadToken
                        wv.loadUrl(uiState.exploreUrl)
                    }
                }
            )

            if (loadProgress in 1..98) {
                LinearProgressIndicator(
                    progress = { loadProgress / 100f },
                    color = MechColors.SignalOrange,
                    trackColor = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun BrowserIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MechColors.Plate)
            .border(1.dp, MechColors.Hairline, RoundedCornerShape(6.dp))
            .mechanicalClick { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = MechColors.TextPrimary,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun captureWebViewViewport(webView: WebView): Bitmap? {
    val w = webView.width
    val h = webView.height
    if (w <= 0 || h <= 0) return null
    return runCatching {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.translate(-webView.scrollX.toFloat(), -webView.scrollY.toFloat())
        webView.draw(canvas)
        bmp
    }.getOrNull()
}

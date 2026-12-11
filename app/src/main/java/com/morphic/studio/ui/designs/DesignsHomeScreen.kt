package com.morphic.studio.ui.designs

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.OpenInNew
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.ui.MorphicV3State
import com.morphic.studio.ui.components.CleanSearchField
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.theme.StudioColors

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DesignsHomeScreen(
    uiState: MorphicV3State,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String, DesignSource) -> Unit,
    onSelectTopic: (String) -> Unit,
    onSwitchSource: (DesignSource) -> Unit,
    onBrowserNavigated: (String, String?) -> Unit,
    onBookmarkPage: () -> Unit,
    onScanViewport: (Bitmap, String, String) -> Unit
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastToken by remember { mutableStateOf(-1L) }
    var progress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Minimal Search Bar
        CleanSearchField(
            value = uiState.searchQuery,
            onValueChange = onQueryChange,
            placeholder = "Search food tracker, habit app, fintech...",
            onSearch = { onSubmitSearch(uiState.searchQuery, uiState.activeSource) },
            modifier = Modifier.padding(horizontal = 14.dp)
        )

        // Clean Source Tabs + Topic Chips in 2 slim uncluttered rows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DesignSource.entries.forEach { src ->
                val active = uiState.activeSource == src
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) StudioColors.InkWhite else StudioColors.Surface)
                        .border(
                            1.dp,
                            if (active) StudioColors.InkWhite else StudioColors.Border,
                            CircleShape
                        )
                        .tactileClick { onSwitchSource(src) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = src.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) StudioColors.InkDark else StudioColors.TextSecondary
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DesignCatalog.quickTopics.forEach { topic ->
                val selected = uiState.activeTopicLabel == topic.label
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) StudioColors.Elevated else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) StudioColors.BorderActive else StudioColors.Border,
                            RoundedCornerShape(8.dp)
                        )
                        .tactileClick { onSelectTopic(topic.label) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = topic.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selected) StudioColors.TextPrimary else StudioColors.TextMuted
                    )
                }
            }
        }

        // Full-Bleed Live Visual Design Gallery
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Border, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.parseColor("#111318"))
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            builtInZoomControls = true
                            displayZoomControls = false
                            javaScriptCanOpenWindowsAutomatically = true
                            mediaPlaybackRequiresUserGesture = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val u = request?.url?.toString().orEmpty()
                                return !(u.startsWith("http://") || u.startsWith("https://"))
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                canGoBack = view?.canGoBack() == true
                                if (!url.isNullOrBlank()) onBrowserNavigated(url, view?.title)
                            }
                        }
                        lastToken = uiState.feedLoadToken
                        loadUrl(uiState.feedUrl)
                        webViewRef = this
                    }
                },
                update = { wv ->
                    webViewRef = wv
                    if (lastToken != uiState.feedLoadToken) {
                        lastToken = uiState.feedLoadToken
                        progress = 8
                        wv.loadUrl(uiState.feedUrl)
                    }
                }
            )

            // Crisp Top Loading Indicator
            if (progress in 1..96) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = StudioColors.IceAccent,
                    trackColor = StudioColors.Surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .align(Alignment.TopCenter)
                )
            }

            // Floating Minimal Action Dock (Bottom Overlay — zero wasted header space!)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioColors.Canvas.copy(alpha = 0.92f))
                        .border(1.dp, StudioColors.BorderActive, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canGoBack) {
                        FloatingMiniIcon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") {
                            webViewRef?.goBack()
                        }
                    }
                    FloatingMiniIcon(Icons.Rounded.Refresh, "Reload") {
                        webViewRef?.reload()
                    }
                    FloatingMiniIcon(Icons.Rounded.BookmarkBorder, "Save") {
                        onBookmarkPage()
                    }
                    FloatingMiniIcon(Icons.Rounded.OpenInNew, "Browser") {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uiState.currentBrowserUrl)))
                        }
                    }
                }

                // Clean Crisp White Floating Specs Scanner Pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioColors.InkWhite)
                        .tactileClick(enabled = !uiState.isAnalyzingScreen) {
                            val wv = webViewRef ?: return@tactileClick
                            val bmp = captureViewport(wv) ?: return@tactileClick
                            onScanViewport(bmp, uiState.activeSource.title, uiState.currentBrowserUrl)
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (uiState.isAnalyzingScreen) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = StudioColors.InkDark
                        )
                        Text(
                            text = "Scanning",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioColors.InkDark
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.DocumentScanner,
                            contentDescription = "Inspect Specs",
                            tint = StudioColors.InkDark,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Specs",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioColors.InkDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingMiniIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .tactileClick { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = StudioColors.TextPrimary,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun captureViewport(wv: WebView): Bitmap? {
    if (wv.width <= 0 || wv.height <= 0) return null
    return runCatching {
        val bmp = Bitmap.createBitmap(wv.width, wv.height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.translate(-wv.scrollX.toFloat(), -wv.scrollY.toFloat())
        wv.draw(c)
        bmp
    }.getOrNull()
}

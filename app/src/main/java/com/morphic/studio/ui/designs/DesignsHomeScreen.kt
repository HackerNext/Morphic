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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tag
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.ui.MorphicV4State
import com.morphic.studio.ui.components.CleanSearchField
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.theme.DisplayFont
import com.morphic.studio.ui.theme.StudioColors

private enum class ActiveControlPanel { NONE, SOURCE, TOPIC }

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DesignsHomeScreen(
    uiState: MorphicV4State,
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
    var openPanel by remember { mutableStateOf(ActiveControlPanel.NONE) }

    val sourceArrowRot by animateFloatAsState(
        targetValue = if (openPanel == ActiveControlPanel.SOURCE) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 480f),
        label = "src_rot"
    )
    val topicArrowRot by animateFloatAsState(
        targetValue = if (openPanel == ActiveControlPanel.TOPIC) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 480f),
        label = "top_rot"
    )

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Minimal Search Bar
        CleanSearchField(
            value = uiState.searchQuery,
            onValueChange = onQueryChange,
            placeholder = "Search food tracker, habit app, fintech...",
            onSearch = {
                openPanel = ActiveControlPanel.NONE
                onSubmitSearch(uiState.searchQuery, uiState.activeSource)
            },
            modifier = Modifier.padding(horizontal = 14.dp)
        )

        // 2. Unified Split Studio Selector Dock (Replaces both old scrolling pill rows!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.Surface)
                .border(
                    1.dp,
                    if (openPanel != ActiveControlPanel.NONE) StudioColors.BorderActive else StudioColors.Border,
                    RoundedCornerShape(12.dp)
                )
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Half: Archive Source Selector
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(if (openPanel == ActiveControlPanel.SOURCE) StudioColors.Elevated else Color.Transparent)
                    .tactileClick {
                        openPanel = if (openPanel == ActiveControlPanel.SOURCE) ActiveControlPanel.NONE else ActiveControlPanel.SOURCE
                    }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioColors.InkWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.activeSource.monogram,
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = StudioColors.InkDark
                        )
                    }
                    Column {
                        Text(
                            text = "Archive",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.5.sp,
                            color = StudioColors.TextMuted
                        )
                        Text(
                            text = uiState.activeSource.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose source",
                    tint = StudioColors.TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(sourceArrowRot)
                )
            }

            // Crisp Vertical Hairline Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(StudioColors.Border)
            )

            // Right Half: App Category / Focus Selector
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(if (openPanel == ActiveControlPanel.TOPIC) StudioColors.Elevated else Color.Transparent)
                    .tactileClick {
                        openPanel = if (openPanel == ActiveControlPanel.TOPIC) ActiveControlPanel.NONE else ActiveControlPanel.TOPIC
                    }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioColors.Elevated)
                            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tag,
                            contentDescription = null,
                            tint = StudioColors.IceAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.5.sp,
                            color = StudioColors.TextMuted
                        )
                        Text(
                            text = uiState.activeTopicLabel.ifBlank { "Custom" },
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose category",
                    tint = StudioColors.TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(topicArrowRot)
                )
            }
        }

        // 3. Full-Bleed Live Visual Gallery + Expandable Architectural Dropdown Overlay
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

            // Dimmed Scrim + Animated Architectural Picker Panel (Source or Category)
            AnimatedVisibility(
                visible = openPanel != ActiveControlPanel.NONE,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f))
                        .tactileClick { openPanel = ActiveControlPanel.NONE }
                )
            }

            AnimatedVisibility(
                visible = openPanel != ActiveControlPanel.NONE,
                enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = 420f)) + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(10.dp)
            ) {
                when (openPanel) {
                    ActiveControlPanel.SOURCE -> SourcePickerGrid(
                        activeSource = uiState.activeSource,
                        onPick = { src ->
                            openPanel = ActiveControlPanel.NONE
                            onSwitchSource(src)
                        }
                    )
                    ActiveControlPanel.TOPIC -> TopicPickerGrid(
                        activeTopic = uiState.activeTopicLabel,
                        onPick = { label ->
                            openPanel = ActiveControlPanel.NONE
                            onSelectTopic(label)
                        }
                    )
                    ActiveControlPanel.NONE -> Unit
                }
            }

            // Floating Minimal Action Dock (Bottom Overlay)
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

                // Crisp White Floating Specs Scanner Pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioColors.InkWhite)
                        .tactileClick(enabled = !uiState.isAnalyzingScreen) {
                            openPanel = ActiveControlPanel.NONE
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
private fun SourcePickerGrid(
    activeSource: DesignSource,
    onPick: (DesignSource) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioColors.Canvas)
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "OPEN DESIGN ARCHIVES · NO LOGIN",
            style = MaterialTheme.typography.labelSmall,
            color = StudioColors.TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
        DesignSource.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { src ->
                    val selected = src == activeSource
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) StudioColors.Elevated else StudioColors.Surface)
                            .border(
                                1.dp,
                                if (selected) StudioColors.InkWhite else StudioColors.Border,
                                RoundedCornerShape(10.dp)
                            )
                            .tactileClick { onPick(src) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) StudioColors.InkWhite else StudioColors.Elevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = src.monogram,
                                fontFamily = DisplayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (selected) StudioColors.InkDark else StudioColors.TextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = src.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioColors.TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = src.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioColors.TextMuted,
                                maxLines = 1
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = StudioColors.IceAccent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TopicPickerGrid(
    activeTopic: String,
    onPick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioColors.Canvas)
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = "APP FOCUS",
            style = MaterialTheme.typography.labelSmall,
            color = StudioColors.TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
        DesignCatalog.quickTopics.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                pair.forEach { topic ->
                    val selected = topic.label == activeTopic
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) StudioColors.InkWhite else StudioColors.Surface)
                            .border(
                                1.dp,
                                if (selected) StudioColors.InkWhite else StudioColors.Border,
                                RoundedCornerShape(10.dp)
                            )
                            .tactileClick { onPick(topic.label) }
                            .padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = topic.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) StudioColors.InkDark else StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = topic.tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) StudioColors.InkDark.copy(alpha = 0.65f) else StudioColors.TextMuted
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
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

package com.morphic.studio.ui.motion

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.ViewGroup
import android.webkit.CookieManager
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.morphic.studio.data.catalog.NativeMotionCatalog
import com.morphic.studio.data.model.GalaxyItem
import com.morphic.studio.data.model.GalaxyLoadedSnippet
import com.morphic.studio.data.model.MotionCategory
import com.morphic.studio.data.model.MotionTab
import com.morphic.studio.data.model.MotionWebPortal
import com.morphic.studio.data.model.NativeMotionSpec
import com.morphic.studio.data.network.UiverseGalaxyRepository
import com.morphic.studio.ui.MorphicV3State
import com.morphic.studio.ui.components.CleanSearchField
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.theme.MonoFont
import com.morphic.studio.ui.theme.StudioColors

@Composable
fun MotionScreen(
    uiState: MorphicV3State,
    galaxyRepo: UiverseGalaxyRepository,
    onSelectSubTab: (MotionTab) -> Unit,
    onSelectCategory: (MotionCategory) -> Unit,
    onOpenNativeMotion: (NativeMotionSpec?) -> Unit,
    onSyncGalaxy: (Boolean) -> Unit,
    onSelectGalaxyCategory: (String) -> Unit,
    onGalaxySearchChange: (String) -> Unit,
    onLoadMoreGalaxy: () -> Unit,
    onOpenGalaxyItem: (GalaxyItem) -> Unit,
    onCloseGalaxyPreview: () -> Unit,
    onToggleGalaxyDark: () -> Unit,
    onSwitchWebPortal: (MotionWebPortal) -> Unit,
    onWebQueryChange: (String) -> Unit,
    onSubmitWebSearch: () -> Unit,
    onToast: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Clean Segmented Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                MotionTab.entries.forEach { tab ->
                    val active = uiState.motionTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) StudioColors.InkWhite else Color.Transparent)
                            .tactileClick { onSelectSubTab(tab) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) StudioColors.InkDark else StudioColors.TextSecondary
                        )
                    }
                }
            }

            when (uiState.motionTab) {
                MotionTab.INTERACTIVE -> InteractiveMotionGridPane(
                    selectedCategory = uiState.selectedMotionCategory,
                    onSelectCategory = onSelectCategory,
                    onOpenItem = onOpenNativeMotion
                )
                MotionTab.GALAXY -> GalaxyListPane(
                    uiState = uiState,
                    onSync = onSyncGalaxy,
                    onSelectCategory = onSelectGalaxyCategory,
                    onSearchChange = onGalaxySearchChange,
                    onLoadMore = onLoadMoreGalaxy,
                    onOpenItem = onOpenGalaxyItem
                )
                MotionTab.WEB -> MotionWebPane(
                    uiState = uiState,
                    onSwitchPortal = onSwitchWebPortal,
                    onQueryChange = onWebQueryChange,
                    onSubmitSearch = onSubmitWebSearch
                )
            }
        }

        // In-Activity Full-Stage Overlay for Native Motion (Zero ModalBottomSheet Bugs)
        val activeNative = uiState.activeNativeMotion
        if (activeNative != null) {
            NativeMotionInspectorOverlay(
                spec = activeNative,
                onCopied = { onToast("CSS copied") },
                onClose = { onOpenNativeMotion(null) }
            )
        }

        // In-Activity Full-Stage Overlay for Uiverse Galaxy WebView (Zero Black Boxes!)
        val activeGalaxy = uiState.activeGalaxyItem
        if (activeGalaxy != null) {
            GalaxyFullStageOverlay(
                item = activeGalaxy,
                snippet = uiState.activeGalaxySnippet,
                isLoading = uiState.galaxySnippetLoading,
                darkStage = uiState.galaxyDarkStage,
                galaxyRepo = galaxyRepo,
                onToggleDark = onToggleGalaxyDark,
                onCopied = { onToast("HTML/CSS copied") },
                onClose = onCloseGalaxyPreview
            )
        }
    }
}

@Composable
private fun InteractiveMotionGridPane(
    selectedCategory: MotionCategory,
    onSelectCategory: (MotionCategory) -> Unit,
    onOpenItem: (NativeMotionSpec) -> Unit
) {
    val list = remember(selectedCategory) {
        if (selectedCategory == MotionCategory.ALL) NativeMotionCatalog.items
        else NativeMotionCatalog.items.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MotionCategory.entries.forEach { cat ->
                val active = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) StudioColors.Elevated else Color.Transparent)
                        .border(
                            1.dp,
                            if (active) StudioColors.BorderActive else StudioColors.Border,
                            CircleShape
                        )
                        .tactileClick { onSelectCategory(cat) }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (active) StudioColors.TextPrimary else StudioColors.TextMuted
                    )
                }
            }
        }

        // Clean Visual 2-Column Live Moving Animation Grid (Zero Text Bloat!)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(list, key = { it.id }) { spec ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                        .tactileClick { onOpenItem(spec) }
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NativeMotionStage(
                        motionId = spec.id,
                        interactive = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = spec.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${spec.durationMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GalaxyListPane(
    uiState: MorphicV3State,
    onSync: (Boolean) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onOpenItem: (GalaxyItem) -> Unit
) {
    val filtered = remember(uiState.galaxyItems, uiState.galaxySelectedCategory, uiState.galaxySearchQuery) {
        uiState.filteredGalaxyItems
    }
    val visible = remember(filtered, uiState.galaxyVisibleLimit) {
        filtered.take(uiState.galaxyVisibleLimit)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CleanSearchField(
                value = uiState.galaxySearchQuery,
                onValueChange = onSearchChange,
                placeholder = "Search ${uiState.galaxyItems.size} open-source animations...",
                onSearch = {},
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                    .tactileClick(enabled = !uiState.galaxyLoading) { onSync(true) },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.galaxyLoading) {
                    CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp, color = StudioColors.InkWhite)
                } else {
                    Icon(Icons.Rounded.Refresh, "Sync", tint = StudioColors.TextSecondary, modifier = Modifier.size(17.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            uiState.galaxyCategories.forEach { (cat, count) ->
                val active = uiState.galaxySelectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) StudioColors.InkWhite else StudioColors.Surface)
                        .border(1.dp, if (active) StudioColors.InkWhite else StudioColors.Border, CircleShape)
                        .tactileClick { onSelectCategory(cat) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$cat · $count",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (active) StudioColors.InkDark else StudioColors.TextSecondary
                    )
                }
            }
        }

        if (uiState.galaxyLoading && uiState.galaxyItems.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = StudioColors.InkWhite)
            }
        } else if (uiState.galaxyError != null && uiState.galaxyItems.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioColors.InkWhite)
                        .tactileClick { onSync(true) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("Retry Sync", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(visible, key = { it.path }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(StudioColors.Surface)
                            .border(1.dp, StudioColors.Border, RoundedCornerShape(11.dp))
                            .tactileClick { onOpenItem(item) }
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = item.displayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.category} · @${item.author}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioColors.TextMuted,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(StudioColors.Elevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = StudioColors.InkWhite, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (visible.size < filtered.size) {
                    item(key = "more") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioColors.Elevated)
                                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(10.dp))
                                .tactileClick { onLoadMore() }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Load more (${filtered.size - visible.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = StudioColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MotionWebPane(
    uiState: MorphicV3State,
    onSwitchPortal: (MotionWebPortal) -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastToken by remember { mutableStateOf(-1L) }
    var progress by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CleanSearchField(
            value = uiState.motionWebQuery,
            onValueChange = onQueryChange,
            placeholder = "Search 600K+ Lottie, CodePen, Uiverse...",
            onSearch = onSubmitSearch,
            modifier = Modifier.padding(horizontal = 14.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MotionWebPortal.entries.forEach { portal ->
                val active = uiState.activeMotionPortal == portal
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) StudioColors.InkWhite else StudioColors.Surface)
                        .border(1.dp, if (active) StudioColors.InkWhite else StudioColors.Border, CircleShape)
                        .tactileClick { onSwitchPortal(portal) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = portal.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) StudioColors.InkDark else StudioColors.TextSecondary
                    )
                }
            }
        }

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
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) { progress = newProgress }
                        }
                        webViewClient = WebViewClient()
                        lastToken = uiState.motionWebToken
                        loadUrl(uiState.motionWebUrl)
                        webViewRef = this
                    }
                },
                update = { wv ->
                    webViewRef = wv
                    if (lastToken != uiState.motionWebToken) {
                        lastToken = uiState.motionWebToken
                        wv.loadUrl(uiState.motionWebUrl)
                    }
                }
            )
            if (progress in 1..96) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = StudioColors.IceAccent,
                    trackColor = StudioColors.Surface,
                    modifier = Modifier.fillMaxWidth().height(2.5.dp).align(Alignment.TopCenter)
                )
            }
        }
    }
}

@Composable
private fun NativeMotionInspectorOverlay(
    spec: NativeMotionSpec,
    onCopied: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Canvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(spec.name, style = MaterialTheme.typography.headlineSmall, color = StudioColors.TextPrimary)
                Text("${spec.platform} · ${spec.category.label}", style = MaterialTheme.typography.bodySmall, color = StudioColors.TextSecondary)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, CircleShape)
                    .tactileClick { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close", tint = StudioColors.TextPrimary, modifier = Modifier.size(17.dp))
            }
        }

        // Large Interactive Native Stage (Tap anywhere to cycle state!)
        NativeMotionStage(
            motionId = spec.id,
            interactive = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        )

        // Compact Spec Row (No Essays)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SpecChip("Duration", "${spec.durationMs}ms", Modifier.weight(1f))
            SpecChip("Trigger", spec.trigger, Modifier.weight(1f))
            SpecChip("Platform", spec.platform, Modifier.weight(1f))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Easing · ${spec.easing}", style = MaterialTheme.typography.labelSmall, color = StudioColors.IceAccent)
                Text(
                    text = spec.cssCode,
                    fontFamily = MonoFont,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = StudioColors.TextSecondary
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(StudioColors.InkWhite)
                .tactileClick {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText(spec.name, spec.cssCode))
                    onCopied()
                }
                .padding(vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(Icons.Rounded.ContentCopy, null, tint = StudioColors.InkDark, modifier = Modifier.size(15.dp))
                Text("Copy CSS", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GalaxyFullStageOverlay(
    item: GalaxyItem,
    snippet: GalaxyLoadedSnippet?,
    isLoading: Boolean,
    darkStage: Boolean,
    galaxyRepo: UiverseGalaxyRepository,
    onToggleDark: () -> Unit,
    onCopied: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(item.path) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Canvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.displayTitle, style = MaterialTheme.typography.headlineSmall, color = StudioColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.category} · @${item.author}", style = MaterialTheme.typography.bodySmall, color = StudioColors.TextSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, CircleShape)
                        .tactileClick { onToggleDark() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (darkStage) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Theme",
                        tint = StudioColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, CircleShape)
                        .tactileClick { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = StudioColors.TextPrimary, modifier = Modifier.size(17.dp))
                }
            }
        }

        // In-Activity Full-Height WebView Stage (Proper MATCH_PARENT + HTTPS Base URL)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (darkStage) StudioColors.Well else Color(0xFFF4F5F8))
                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading || snippet == null) {
                CircularProgressIndicator(color = StudioColors.InkWhite)
            } else {
                val htmlDoc = remember(snippet.rawHtml, darkStage) {
                    galaxyRepo.buildStageHtml(snippet.rawHtml, darkStage)
                }
                var loadedHash by remember { mutableIntStateOf(0) }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            val cm = CookieManager.getInstance()
                            cm.setAcceptCookie(true)
                            cm.setAcceptThirdPartyCookies(this, true)
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            }
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            loadedHash = htmlDoc.hashCode()
                            loadDataWithBaseURL("https://cdn.tailwindcss.com/", htmlDoc, "text/html", "UTF-8", null)
                            webViewRef = this
                        }
                    },
                    update = { wv ->
                        webViewRef = wv
                        if (loadedHash != htmlDoc.hashCode()) {
                            loadedHash = htmlDoc.hashCode()
                            wv.loadDataWithBaseURL("https://cdn.tailwindcss.com/", htmlDoc, "text/html", "UTF-8", null)
                        }
                    }
                )
            }
        }

        if (snippet != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpecChip("Timing", snippet.durations.firstOrNull() ?: "Interactive", Modifier.weight(1f))
                SpecChip("Curve", snippet.curves.firstOrNull() ?: "ease", Modifier.weight(1f))
                SpecChip("Keyframes", if (snippet.keyframes.isEmpty()) "CSS State" else snippet.keyframes.first(), Modifier.weight(1f))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = snippet.rawHtml.take(2600),
                    fontFamily = MonoFont,
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                    color = StudioColors.TextSecondary,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.InkWhite)
                    .tactileClick {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(item.displayTitle, snippet.rawHtml))
                        onCopied()
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Rounded.ContentCopy, null, tint = StudioColors.InkDark, modifier = Modifier.size(15.dp))
                    Text("Copy HTML / CSS", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
                }
            }
        }
    }
}

@Composable
private fun SpecChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = StudioColors.TextMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = StudioColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

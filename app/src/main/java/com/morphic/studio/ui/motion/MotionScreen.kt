package com.morphic.studio.ui.motion

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.morphic.studio.data.catalog.MotionLabCatalog
import com.morphic.studio.data.model.GalaxyItem
import com.morphic.studio.data.model.GalaxyLoadedSnippet
import com.morphic.studio.data.model.MotionDomain
import com.morphic.studio.data.model.MotionLabEntry
import com.morphic.studio.data.model.MotionSubTab
import com.morphic.studio.data.model.MotionWebPortal
import com.morphic.studio.data.network.UiverseGalaxyRepository
import com.morphic.studio.ui.MorphicV2State
import com.morphic.studio.ui.components.MechanicalSearchBar
import com.morphic.studio.ui.components.mechanicalClick
import com.morphic.studio.ui.theme.JetBrainsMonoFamily
import com.morphic.studio.ui.theme.MechColors

@Composable
fun MotionScreen(
    uiState: MorphicV2State,
    galaxyRepo: UiverseGalaxyRepository,
    onSelectSubTab: (MotionSubTab) -> Unit,
    onSyncGalaxy: (Boolean) -> Unit,
    onSelectGalaxyCategory: (String) -> Unit,
    onGalaxySearchChange: (String) -> Unit,
    onLoadMoreGalaxy: () -> Unit,
    onOpenGalaxyItem: (GalaxyItem) -> Unit,
    onCloseGalaxyPreview: () -> Unit,
    onToggleGalaxyDarkStage: () -> Unit,
    onSelectMotionDomain: (MotionDomain?) -> Unit,
    onOpenMotionLabEntry: (MotionLabEntry?) -> Unit,
    onSwitchMotionPortal: (MotionWebPortal) -> Unit,
    onMotionPortalQueryChange: (String) -> Unit,
    onSubmitMotionPortalSearch: () -> Unit,
    onPostToast: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mechanical 3-Slot Sub-Tab Rail
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MechColors.Chassis)
                .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            MotionSubTab.entries.forEach { sub ->
                val active = uiState.motionSubTab == sub
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) MechColors.SignalOrange else Color.Transparent)
                        .mechanicalClick { onSelectSubTab(sub) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = sub.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color(0xFF0A0B0D) else MechColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        when (uiState.motionSubTab) {
            MotionSubTab.GALAXY -> GalaxyLibraryPane(
                uiState = uiState,
                onSync = onSyncGalaxy,
                onSelectCategory = onSelectGalaxyCategory,
                onSearchChange = onGalaxySearchChange,
                onLoadMore = onLoadMoreGalaxy,
                onOpenItem = onOpenGalaxyItem
            )
            MotionSubTab.MOTION_LAB -> MotionLabPane(
                uiState = uiState,
                onSelectDomain = onSelectMotionDomain,
                onOpenEntry = onOpenMotionLabEntry
            )
            MotionSubTab.WEB_PORTALS -> MotionWebPortalPane(
                uiState = uiState,
                onSwitchPortal = onSwitchMotionPortal,
                onQueryChange = onMotionPortalQueryChange,
                onSubmitSearch = onSubmitMotionPortalSearch
            )
        }
    }

    // Live Galaxy Component Preview & Inspector Sheet
    val activeGalaxy = uiState.activeGalaxyItem
    if (activeGalaxy != null) {
        GalaxyPreviewSheet(
            item = activeGalaxy,
            snippet = uiState.activeGalaxySnippet,
            isLoading = uiState.galaxySnippetLoading,
            darkStage = uiState.galaxyDarkStage,
            galaxyRepo = galaxyRepo,
            onToggleStage = onToggleGalaxyDarkStage,
            onCopyCode = { code -> onPostToast("Copied ${code.length} chars of HTML/CSS") },
            onDismiss = onCloseGalaxyPreview
        )
    }

    // Cross-Platform Motion Lab Interactive Demo Sheet
    val activeLab = uiState.activeMotionLabEntry
    if (activeLab != null) {
        MotionLabDemoSheet(
            entry = activeLab,
            onCopyCss = { onPostToast("Copied ${activeLab.name} CSS") },
            onDismiss = { onOpenMotionLabEntry(null) }
        )
    }
}

@Composable
private fun GalaxyLibraryPane(
    uiState: MorphicV2State,
    onSync: (Boolean) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onOpenItem: (GalaxyItem) -> Unit
) {
    val filtered = remember(uiState.galaxyItems, uiState.galaxySelectedCategory, uiState.galaxySearchQuery) {
        uiState.filteredGalaxyItems
    }
    val visibleItems = remember(filtered, uiState.galaxyVisibleLimit) {
        filtered.take(uiState.galaxyVisibleLimit)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MechanicalSearchBar(
                value = uiState.galaxySearchQuery,
                onValueChange = onSearchChange,
                placeholder = "Search ${uiState.galaxyItems.size} live CSS animations...",
                onSubmit = {},
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.Chassis)
                    .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(8.dp))
                    .mechanicalClick(enabled = !uiState.galaxyLoading) { onSync(true) },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.galaxyLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MechColors.SignalOrange
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh Index",
                        tint = MechColors.PhosphorMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Category Counts Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            uiState.galaxyCategories.forEach { (cat, count) ->
                val active = uiState.galaxySelectedCategory == cat
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) MechColors.PhosphorMint else MechColors.Chassis)
                        .border(
                            1.dp,
                            if (active) MechColors.PhosphorMint else MechColors.Hairline,
                            RoundedCornerShape(6.dp)
                        )
                        .mechanicalClick { onSelectCategory(cat) }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = cat.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF041A12) else MechColors.TextPrimary
                    )
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF041A12).copy(alpha = 0.72f) else MechColors.TextMuted
                    )
                }
            }
        }

        if (uiState.galaxyLoading && uiState.galaxyItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = MechColors.SignalOrange)
                    Text(
                        text = "INDEXING UIVERSE GALAXY (3,800+ ELEMENTS)...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MechColors.TextSecondary
                    )
                }
            }
        } else if (uiState.galaxyError != null && uiState.galaxyItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = uiState.galaxyError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MechColors.DangerRed
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(MechColors.SignalOrange)
                            .mechanicalClick { onSync(true) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("RETRY GITHUB SYNC", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0A0B0D))
                    }
                }
            }
        } else {
            Text(
                text = "SHOWING ${visibleItems.size} OF ${filtered.size} LIVE MIT INTERACTIVE ELEMENTS",
                style = MaterialTheme.typography.labelSmall,
                color = MechColors.TextMuted
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(visibleItems, key = { it.path }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MechColors.Chassis)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                            .mechanicalClick { onOpenItem(item) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MechColors.Plate)
                                        .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MechColors.SignalOrange
                                    )
                                }
                                Text(
                                    text = "@${item.author}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MechColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = item.displayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MechColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MechColors.Plate)
                                .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(6.dp))
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MechColors.PhosphorMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MechColors.TextPrimary
                            )
                        }
                    }
                }

                if (visibleItems.size < filtered.size) {
                    item(key = "load_more_btn") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MechColors.Plate)
                                .border(1.dp, MechColors.SignalOrange.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .mechanicalClick { onLoadMore() }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "LOAD NEXT 60 (${filtered.size - visibleItems.size} REMAINING)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MechColors.SignalOrange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MotionLabPane(
    uiState: MorphicV2State,
    onSelectDomain: (MotionDomain?) -> Unit,
    onOpenEntry: (MotionLabEntry) -> Unit
) {
    val entries = remember(uiState.activeMotionDomain) {
        MotionLabCatalog.byDomain(uiState.activeMotionDomain)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Domain Filter Rail (Text Boxes, Dialogs, Screens, Buttons, PC Hover/Windows, Lists, Loaders)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val allActive = uiState.activeMotionDomain == null
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (allActive) MechColors.PhosphorMint else MechColors.Chassis)
                    .border(
                        1.dp,
                        if (allActive) MechColors.PhosphorMint else MechColors.Hairline,
                        RoundedCornerShape(6.dp)
                    )
                    .mechanicalClick { onSelectDomain(null) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "ALL (${MotionLabCatalog.entries.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allActive) Color(0xFF041A12) else MechColors.TextPrimary
                )
            }

            MotionDomain.entries.forEach { domain ->
                val active = uiState.activeMotionDomain == domain
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) MechColors.PhosphorMint else MechColors.Chassis)
                        .border(
                            1.dp,
                            if (active) MechColors.PhosphorMint else MechColors.Hairline,
                            RoundedCornerShape(6.dp)
                        )
                        .mechanicalClick { onSelectDomain(domain) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${domain.code} ${domain.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF041A12) else MechColors.TextPrimary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(MechColors.Chassis)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(9.dp))
                        .mechanicalClick { onOpenEntry(entry) }
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = entry.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = MechColors.SignalOrange
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MechColors.Plate)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = entry.platform.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MechColors.CyanSpec
                                )
                            }
                            Text(
                                text = "${entry.durationMs}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MechColors.PhosphorMint
                            )
                        }
                        Text(
                            text = "TEST LIVE ▶",
                            style = MaterialTheme.typography.labelSmall,
                            color = MechColors.SignalOrange
                        )
                    }

                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MechColors.TextPrimary
                    )
                    Text(
                        text = entry.technicalDetails,
                        style = MaterialTheme.typography.bodySmall,
                        color = MechColors.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "CURVE: ${entry.curveSpec}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MotionWebPortalPane(
    uiState: MorphicV2State,
    onSwitchPortal: (MotionWebPortal) -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastToken by remember { mutableStateOf(-1L) }
    var progress by remember { mutableIntStateOf(100) }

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
        MechanicalSearchBar(
            value = uiState.motionPortalQuery,
            onValueChange = onQueryChange,
            placeholder = "Search 600K+ Lottie, CodePen, Uiverse animations...",
            onSubmit = onSubmitSearch
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MotionWebPortal.entries.forEach { portal ->
                val active = uiState.activeMotionPortal == portal
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) MechColors.PhosphorMint else MechColors.Chassis)
                        .border(
                            1.dp,
                            if (active) MechColors.PhosphorMint else MechColors.Hairline,
                            RoundedCornerShape(6.dp)
                        )
                        .mechanicalClick { onSwitchPortal(portal) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = portal.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF041A12) else MechColors.TextPrimary
                    )
                    Text(
                        text = portal.scaleBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF041A12).copy(alpha = 0.7f) else MechColors.TextMuted
                    )
                }
            }
        }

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
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                            }
                        }
                        webViewClient = WebViewClient()
                        lastToken = uiState.motionPortalLoadToken
                        loadUrl(uiState.motionPortalUrl)
                        webViewRef = this
                    }
                },
                update = { wv ->
                    webViewRef = wv
                    if (lastToken != uiState.motionPortalLoadToken) {
                        lastToken = uiState.motionPortalLoadToken
                        wv.loadUrl(uiState.motionPortalUrl)
                    }
                }
            )

            if (progress in 1..98) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    color = MechColors.PhosphorMint,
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

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GalaxyPreviewSheet(
    item: GalaxyItem,
    snippet: GalaxyLoadedSnippet?,
    isLoading: Boolean,
    darkStage: Boolean,
    galaxyRepo: UiverseGalaxyRepository,
    onToggleStage: () -> Unit,
    onCopyCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MechColors.Chassis,
        contentColor = MechColors.TextPrimary,
        scrimColor = Color.Black.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.category.uppercase()} // @${item.author}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.SignalOrange
                    )
                    Text(
                        text = item.displayTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MechColors.TextPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(MechColors.Plate)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                            .mechanicalClick { onToggleStage() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (darkStage) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Stage Theme",
                            tint = MechColors.PhosphorMint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(MechColors.Plate)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                            .mechanicalClick { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MechColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Live 120fps Interactive WebView Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading || snippet == null) {
                    CircularProgressIndicator(color = MechColors.SignalOrange)
                } else {
                    val htmlDoc = remember(snippet.rawHtml, darkStage) {
                        galaxyRepo.buildLivePreviewDocument(snippet.rawHtml, darkStage)
                    }
                    var loadedHash by remember { mutableIntStateOf(0) }
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                loadedHash = htmlDoc.hashCode()
                                loadDataWithBaseURL("https://uiverse.local/", htmlDoc, "text/html", "UTF-8", null)
                            }
                        },
                        update = { wv ->
                            if (loadedHash != htmlDoc.hashCode()) {
                                loadedHash = htmlDoc.hashCode()
                                wv.loadDataWithBaseURL("https://uiverse.local/", htmlDoc, "text/html", "UTF-8", null)
                            }
                        }
                    )
                }
            }

            if (snippet != null) {
                // Extracted Motion & CSS Telemetry
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.RecessedWell)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "MOTION TELEMETRY // PARSED FROM SOURCE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MechColors.PhosphorMint
                    )
                    Text(
                        text = "KEYFRAMES: ${snippet.detectedAnimations.ifEmpty { listOf("CSS Transition / Pseudo-state") }.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.TextPrimary
                    )
                    Text(
                        text = "TIMINGS: ${snippet.detectedDurations.ifEmpty { listOf("Standard interactive") }.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.CyanSpec
                    )
                    Text(
                        text = "CURVES: ${snippet.detectedCurves.ifEmpty { listOf("ease") }.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.TextSecondary
                    )
                }

                if (snippet.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        snippet.tags.forEach { tg ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(MechColors.Plate)
                                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tg", style = MaterialTheme.typography.labelSmall, color = MechColors.TextSecondary)
                            }
                        }
                    }
                }

                // Code Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.RecessedWell)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = snippet.rawHtml.take(2800),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        lineHeight = 15.sp,
                        color = MechColors.TextSecondary,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.SignalOrange)
                        .mechanicalClick {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(item.displayTitle, snippet.rawHtml))
                            onCopyCode(snippet.rawHtml)
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = Color(0xFF0A0B0D),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "COPY FULL HTML / CSS CODE",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0A0B0D)
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MotionLabDemoSheet(
    entry: MotionLabEntry,
    onCopyCss: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MechColors.Chassis,
        contentColor = MechColors.TextPrimary,
        scrimColor = Color.Black.copy(alpha = 0.72f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${entry.code} // ${entry.domain.label.uppercase()} • ${entry.platform.badge}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.SignalOrange
                    )
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MechColors.TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MechColors.Plate)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                        .mechanicalClick { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MechColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Live Interactive Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(10.dp))
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                            settings.javaScriptEnabled = true
                            loadDataWithBaseURL("https://motionlab.local/", entry.demoHtml, "text/html", "UTF-8", null)
                        }
                    }
                )
            }

            // Full Physics & Spec Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("ANIMATION SPECIFICATION", style = MaterialTheme.typography.labelMedium, color = MechColors.PhosphorMint)
                Text("DURATION: ${entry.durationMs}ms  |  TRIGGER: ${entry.triggerType}", style = MaterialTheme.typography.labelSmall, color = MechColors.CyanSpec)
                Text("EASING: ${entry.curveSpec}", style = MaterialTheme.typography.labelSmall, color = MechColors.TextPrimary)
                Text(entry.technicalDetails, style = MaterialTheme.typography.bodySmall, color = MechColors.TextSecondary)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = entry.cssCode,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.5.sp,
                    lineHeight = 16.sp,
                    color = MechColors.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.SignalOrange)
                    .mechanicalClick {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(entry.name, entry.cssCode))
                        onCopyCss()
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "COPY CSS ANIMATION SPEC",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0A0B0D)
                )
            }
        }
    }
}

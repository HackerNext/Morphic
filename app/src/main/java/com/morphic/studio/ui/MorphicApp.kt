package com.morphic.studio.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.morphic.studio.data.model.AppTab
import com.morphic.studio.ui.components.MorphicBrandMark
import com.morphic.studio.ui.components.MorphicWordmarkLockup
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.designs.DesignsHomeScreen
import com.morphic.studio.ui.motion.MotionScreen
import com.morphic.studio.ui.settings.SettingsOverlay
import com.morphic.studio.ui.styles.DesignDossierOverlay
import com.morphic.studio.ui.styles.StylesVaultScreen
import com.morphic.studio.ui.theme.DisplayFont
import com.morphic.studio.ui.theme.StudioColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MorphicApp(
    sharedImageUri: Uri? = null,
    onSharedConsumed: () -> Unit = {},
    viewModel: MorphicViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    // Smooth Opening Splash & Workspace Reveal Choreography
    var showSplash by remember { mutableStateOf(true) }
    val contentAlpha = remember { Animatable(0f) }
    val contentSlideY = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        delay(680L)
        launch {
            contentAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            contentSlideY.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = 340f))
        }
    }

    LaunchedEffect(sharedImageUri) {
        if (sharedImageUri != null) {
            showSplash = false
            contentAlpha.snapTo(1f)
            contentSlideY.snapTo(0f)
            viewModel.analyzeImageUri(sharedImageUri)
            onSharedConsumed()
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2200)
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = contentAlpha.value
                    translationY = contentSlideY.value
                }
        ) {
            // Refined Studio Top Bar with Sculpted Logo + Wordmark Lockup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MorphicWordmarkLockup(markSize = 28.dp)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.apiKey.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(StudioColors.SageAccent)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(StudioColors.Surface)
                            .border(1.dp, StudioColors.Border, CircleShape)
                            .tactileClick {
                                viewModel.clearKeyTestResult()
                                showSettings = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Settings",
                            tint = if (uiState.apiKey.isNotBlank()) StudioColors.IceAccent else StudioColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Main Content
            Box(modifier = Modifier.weight(1f)) {
                when (uiState.activeTab) {
                    AppTab.DESIGNS -> DesignsHomeScreen(
                        uiState = uiState,
                        onQueryChange = viewModel::updateSearchQuery,
                        onSubmitSearch = viewModel::submitDesignSearch,
                        onSelectTopic = viewModel::selectQuickTopic,
                        onSwitchSource = viewModel::switchDesignSource,
                        onBrowserNavigated = viewModel::onBrowserNavigated,
                        onBookmarkPage = viewModel::bookmarkCurrentPage,
                        onScanViewport = viewModel::analyzeBitmap
                    )
                    AppTab.MOTION -> MotionScreen(
                        uiState = uiState,
                        galaxyRepo = viewModel.galaxyRepo,
                        onSelectSubTab = viewModel::selectMotionTab,
                        onSelectCategory = viewModel::selectMotionCategory,
                        onOpenNativeMotion = viewModel::openNativeMotion,
                        onSyncGalaxy = viewModel::syncGalaxy,
                        onSelectGalaxyCategory = viewModel::selectGalaxyCategory,
                        onGalaxySearchChange = viewModel::updateGalaxySearch,
                        onLoadMoreGalaxy = viewModel::loadMoreGalaxy,
                        onOpenGalaxyItem = viewModel::openGalaxyItem,
                        onCloseGalaxyPreview = viewModel::closeGalaxyPreview,
                        onToggleGalaxyDark = viewModel::toggleGalaxyDark,
                        onSwitchWebPortal = viewModel::switchMotionPortal,
                        onWebQueryChange = viewModel::updateMotionWebQuery,
                        onSubmitWebSearch = viewModel::submitMotionWebSearch,
                        onToast = viewModel::postToast
                    )
                    AppTab.STYLES -> StylesVaultScreen(
                        uiState = uiState,
                        onSelectSubTab = viewModel::selectStylesSubTab,
                        onOpenStyleSpec = viewModel::openStyleSpec,
                        onBrowseStyle = viewModel::submitDesignSearch,
                        onPickScreenshot = viewModel::analyzeImageUri,
                        onOpenDossier = viewModel::openDossier,
                        onDeleteDossier = viewModel::deleteDossier,
                        onOpenBookmark = viewModel::openBookmarkedUrl,
                        onDeleteBookmark = viewModel::deleteBookmark
                    )
                }
            }

            // Clean Minimal 3-Tab Bottom Bar
            HorizontalDivider(color = StudioColors.Border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioColors.Canvas)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AppTab.entries.forEach { tab ->
                    val active = uiState.activeTab == tab
                    val icon = when (tab) {
                        AppTab.DESIGNS -> Icons.Rounded.Explore
                        AppTab.MOTION -> Icons.Rounded.Animation
                        AppTab.STYLES -> Icons.Rounded.Palette
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) StudioColors.Elevated else StudioColors.Canvas)
                            .border(
                                1.dp,
                                if (active) StudioColors.BorderActive else StudioColors.Canvas,
                                CircleShape
                            )
                            .tactileClick { viewModel.selectTab(tab) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (active) StudioColors.InkWhite else StudioColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        if (active) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = StudioColors.InkWhite
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Overlays (Dossier & Settings)
        val activeDossier = uiState.activeDossier
        if (activeDossier != null) {
            DesignDossierOverlay(
                dossier = activeDossier,
                onToast = viewModel::postToast,
                onClose = { viewModel.openDossier(null) }
            )
        }

        if (showSettings) {
            SettingsOverlay(
                currentApiKey = uiState.apiKey,
                currentModel = uiState.selectedModel,
                isTestingKey = uiState.isTestingKey,
                keyTestResult = uiState.keyTestResult,
                onTestKey = viewModel::testApiKey,
                onSave = viewModel::saveSettings,
                onClose = { showSettings = false }
            )
        }

        // Subtle Floating Toast
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(StudioColors.InkWhite)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = uiState.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioColors.InkDark
                )
            }
        }

        // Smooth App Opening Animation Overlay
        if (showSplash) {
            MorphicLaunchSplash(onFinished = { showSplash = false })
        }
    }
}

@Composable
private fun MorphicLaunchSplash(onFinished: () -> Unit) {
    val drawProgress = remember { Animatable(0f) }
    val markScale = remember { Animatable(0.82f) }
    val wordAlpha = remember { Animatable(0f) }
    val wordShiftY = remember { Animatable(14f) }
    val wordTracking = remember { Animatable(3.2f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Sculpted mark strokes draw & spring-scale in smoothly
        launch { drawProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        launch { markScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 360f)) }

        delay(220L)
        // Phase 2: Editorial wordmark glides up and settles tracking
        launch { wordAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
        launch { wordShiftY.animateTo(0f, spring(dampingRatio = 0.80f, stiffness = 380f)) }
        launch { wordTracking.animateTo(-0.8f, tween(380, easing = FastOutSlowInEasing)) }

        delay(480L)
        // Phase 3: Silky scale-out crossfade directly into workspace
        launch { exitScale.animateTo(1.06f, tween(300, easing = FastOutSlowInEasing)) }
        exitAlpha.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(StudioColors.Canvas),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient studio glow behind mark
        Canvas(modifier = Modifier.size(260.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        StudioColors.IceAccent.copy(alpha = 0.16f * drawProgress.value),
                        StudioColors.Periwinkle.copy(alpha = 0.08f * drawProgress.value),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * 0.5f
                ),
                radius = size.minDimension * 0.5f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MorphicBrandMark(
                size = 68.dp,
                progress = drawProgress.value,
                modifier = Modifier.graphicsLayer {
                    scaleX = markScale.value
                    scaleY = markScale.value
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            letterSpacing = wordTracking.value.sp,
                            color = StudioColors.InkWhite
                        )
                    ) {
                        append("morphic")
                    }
                    withStyle(
                        SpanStyle(
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = StudioColors.IceAccent
                        )
                    ) {
                        append(".")
                    }
                },
                modifier = Modifier.graphicsLayer {
                    alpha = wordAlpha.value
                    translationY = wordShiftY.value
                }
            )
        }
    }
}

package com.morphic.studio.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.morphic.studio.data.model.AppTab
import com.morphic.studio.ui.components.MorphicGlyph
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.designs.DesignsHomeScreen
import com.morphic.studio.ui.motion.MotionScreen
import com.morphic.studio.ui.settings.SettingsOverlay
import com.morphic.studio.ui.styles.DesignDossierOverlay
import com.morphic.studio.ui.styles.StylesVaultScreen
import com.morphic.studio.ui.theme.StudioColors
import kotlinx.coroutines.delay

@Composable
fun MorphicApp(
    sharedImageUri: Uri? = null,
    onSharedConsumed: () -> Unit = {},
    viewModel: MorphicViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(sharedImageUri) {
        if (sharedImageUri != null) {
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
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimal Studio Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    MorphicGlyph(size = 21.dp)
                    Text(
                        text = "Morphic",
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = (-0.2).sp),
                        color = StudioColors.TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, CircleShape)
                        .tactileClick { showSettings = true },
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
    }
}

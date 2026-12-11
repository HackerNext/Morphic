package com.morphic.studio.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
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
import com.morphic.studio.data.model.MainTab
import com.morphic.studio.ui.components.MorphicMechanicalMark
import com.morphic.studio.ui.components.StatusLedBadge
import com.morphic.studio.ui.components.mechanicalClick
import com.morphic.studio.ui.explore.ExploreScreen
import com.morphic.studio.ui.index.IndexScreen
import com.morphic.studio.ui.motion.MotionScreen
import com.morphic.studio.ui.settings.SettingsSheet
import com.morphic.studio.ui.theme.MechColors
import com.morphic.studio.ui.vault.DesignDossierSheet
import com.morphic.studio.ui.vault.VaultInspectScreen
import kotlinx.coroutines.delay

@Composable
fun MorphicApp(
    sharedImageUri: Uri? = null,
    onSharedImageConsumed: () -> Unit = {},
    viewModel: MorphicViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(sharedImageUri) {
        if (sharedImageUri != null) {
            viewModel.analyzeImageUri(sharedImageUri)
            onSharedImageConsumed()
        }
    }

    LaunchedEffect(uiState.statusToast) {
        if (uiState.statusToast != null) {
            delay(2800)
            viewModel.clearToast()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MechColors.Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Machined Precision Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MorphicMechanicalMark(size = 25.dp)
                Column {
                    Text(
                        text = "MORPHIC",
                        style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.6.sp),
                        color = MechColors.TextPrimary
                    )
                    Text(
                        text = "UI/UX & MOTION ARCHIVE v2",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.TextMuted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusLedBadge(
                    label = if (uiState.apiKey.isNotBlank()) "VISION ON" else "LOCAL HEX",
                    active = uiState.apiKey.isNotBlank(),
                    onClick = { showSettings = true }
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MechColors.Chassis)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                        .mechanicalClick { showSettings = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Engine Settings",
                        tint = MechColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = MechColors.Hairline, thickness = 1.dp)

        // Compact Telemetry Toast Banner
        AnimatedVisibility(
            visible = uiState.statusToast != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MechColors.Chassis)
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "// ${uiState.statusToast.orEmpty()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MechColors.PhosphorMint
                )
            }
        }

        // Main Active Viewport
        Box(modifier = Modifier.weight(1f)) {
            when (uiState.activeTab) {
                MainTab.INDEX -> IndexScreen(
                    uiState = uiState,
                    onSearchTextChange = viewModel::updateHomeSearch,
                    onSearchSubmit = viewModel::launchDesignSearch,
                    onOpenStyleSpec = viewModel::openStyleSpecSheet
                )
                MainTab.EXPLORE -> ExploreScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::updateExploreQueryText,
                    onSubmitSearch = viewModel::launchDesignSearch,
                    onSwitchSource = viewModel::switchExploreSource,
                    onBrowserNavigated = viewModel::onBrowserNavigated,
                    onBookmarkPage = viewModel::bookmarkCurrentPage,
                    onScanViewport = viewModel::analyzeCapturedBitmap
                )
                MainTab.MOTION -> MotionScreen(
                    uiState = uiState,
                    galaxyRepo = viewModel.galaxyRepo,
                    onSelectSubTab = viewModel::selectMotionSubTab,
                    onSyncGalaxy = viewModel::syncGalaxyCatalog,
                    onSelectGalaxyCategory = viewModel::selectGalaxyCategory,
                    onGalaxySearchChange = viewModel::updateGalaxySearch,
                    onLoadMoreGalaxy = viewModel::loadMoreGalaxyItems,
                    onOpenGalaxyItem = viewModel::openGalaxyPreview,
                    onCloseGalaxyPreview = viewModel::closeGalaxyPreview,
                    onToggleGalaxyDarkStage = viewModel::toggleGalaxyDarkStage,
                    onSelectMotionDomain = viewModel::selectMotionDomain,
                    onOpenMotionLabEntry = viewModel::openMotionLabEntry,
                    onSwitchMotionPortal = viewModel::switchMotionPortal,
                    onMotionPortalQueryChange = viewModel::updateMotionPortalQuery,
                    onSubmitMotionPortalSearch = viewModel::submitMotionPortalSearch,
                    onPostToast = viewModel::postToast
                )
                MainTab.VAULT -> VaultInspectScreen(
                    uiState = uiState,
                    onPickScreenshot = viewModel::analyzeImageUri,
                    onOpenDossier = viewModel::openDossier,
                    onDeleteDossier = viewModel::deleteDossier,
                    onOpenBookmark = viewModel::openDirectExploreUrl,
                    onDeleteBookmark = viewModel::deleteBookmark
                )
            }
        }

        // Precision Machined Bottom Navigation Rail
        HorizontalDivider(color = MechColors.HairlineBright, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MechColors.Chassis)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MainTab.entries.forEach { tab ->
                val active = uiState.activeTab == tab
                val icon = when (tab) {
                    MainTab.INDEX -> Icons.Rounded.GridView
                    MainTab.EXPLORE -> Icons.Rounded.Public
                    MainTab.MOTION -> Icons.Rounded.Animation
                    MainTab.VAULT -> Icons.Rounded.DocumentScanner
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (active) MechColors.Plate else MechColors.Chassis)
                        .border(
                            1.dp,
                            if (active) MechColors.HairlineBright else MechColors.Chassis,
                            RoundedCornerShape(7.dp)
                        )
                        .mechanicalClick { viewModel.selectTab(tab) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(2.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (active) MechColors.SignalOrange else MechColors.Chassis)
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (active) MechColors.TextPrimary else MechColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) MechColors.SignalOrange else MechColors.TextMuted
                    )
                }
            }
        }
    }

    // Active Design Spec Dossier Modal (triggered from EXPLORE or INSPECT)
    val dossier = uiState.activeDossier
    if (dossier != null) {
        DesignDossierSheet(
            dossier = dossier,
            onPostToast = viewModel::postToast,
            onDismiss = { viewModel.openDossier(null) }
        )
    }

    if (showSettings) {
        SettingsSheet(
            currentApiKey = uiState.apiKey,
            currentModel = uiState.selectedModel,
            onSave = viewModel::saveSettings,
            onDismiss = { showSettings = false }
        )
    }
}

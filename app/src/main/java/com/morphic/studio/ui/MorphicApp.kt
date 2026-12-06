package com.morphic.studio.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.morphic.studio.data.model.EngineMode
import com.morphic.studio.data.model.MorphicTab
import com.morphic.studio.ui.components.MorphicPrismLogo
import com.morphic.studio.ui.components.bouncyClick
import com.morphic.studio.ui.mockup.MockupScreen
import com.morphic.studio.ui.prompt.PromptScreen
import com.morphic.studio.ui.settings.EngineSettingsSheet
import com.morphic.studio.ui.studio.StudioScreen
import com.morphic.studio.ui.theme.MorphicColors
import kotlinx.coroutines.delay

@Composable
fun MorphicApp(viewModel: MorphicViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(3200)
            viewModel.clearStatusBanner()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MorphicColors.Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimal Functional Top Bar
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
                MorphicPrismLogo(size = 28.dp, animateOnLaunch = true)
                Text(
                    text = "MORPHIC",
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.4.sp),
                    color = MorphicColors.TextPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val isApiActive = uiState.engineMode == EngineMode.GEMINI_API && uiState.apiKey.isNotBlank()
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MorphicColors.Surface)
                        .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(999.dp))
                        .bouncyClick { showSettings = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isApiActive) MorphicColors.MintTeal else MorphicColors.ElectricIris)
                    )
                    Text(
                        text = if (isApiActive) uiState.selectedModel.modelId else "OFFLINE ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphicColors.TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MorphicColors.Surface)
                        .border(1.dp, MorphicColors.HairlineBorder, CircleShape)
                        .bouncyClick { showSettings = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Engine Settings",
                        tint = MorphicColors.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // Compact 3-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MorphicColors.Surface)
                .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MorphicTab.entries.forEach { tab ->
                val selected = uiState.activeTab == tab
                val icon = when (tab) {
                    MorphicTab.STUDIO -> Icons.Rounded.Tune
                    MorphicTab.MOCKUP -> Icons.Rounded.Smartphone
                    MorphicTab.PROMPT -> Icons.Rounded.Code
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) MorphicColors.ElectricIris else Color.Transparent)
                        .bouncyClick { viewModel.selectTab(tab) }
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) Color.White else MorphicColors.TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else MorphicColors.TextSecondary
                    )
                }
            }
        }

        // Compact Live Status Toast Banner
        AnimatedVisibility(
            visible = uiState.statusBanner != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MorphicColors.SurfaceElevated)
                    .border(1.dp, MorphicColors.MintTeal.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = uiState.statusBanner.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphicColors.MintTeal
                )
            }
        }

        // Main 3-Tab Content Host
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = uiState.activeTab,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                },
                label = "tab_content"
            ) { tab ->
                when (tab) {
                    MorphicTab.STUDIO -> StudioScreen(
                        uiState = uiState,
                        onPromptChange = viewModel::updatePrompt,
                        onEnhanceIdea = viewModel::enhanceIdea,
                        onSelectPrimaryDesign = viewModel::selectPrimaryDesign,
                        onSelectSecondaryDesign = viewModel::selectSecondaryDesign,
                        onToggleAnimation = viewModel::toggleAnimation,
                        onAutoMatchAnimations = viewModel::autoMatchAnimationsToStyle,
                        onGenerateMockup = { viewModel.generateMockup(isNewVariant = false) }
                    )
                    MorphicTab.MOCKUP -> MockupScreen(
                        uiState = uiState,
                        onModeChange = viewModel::setSandboxMode,
                        onRegenerateVariant = { viewModel.generateMockup(isNewVariant = true) },
                        onSelectVersion = viewModel::selectVersion,
                        onElementInspected = viewModel::onElementInspected,
                        onDismissInspector = viewModel::dismissElementInspector,
                        onApplyPatch = viewModel::applyElementPatch,
                        onConsumePatch = viewModel::consumePendingPatch,
                        onGenerateFirst = { viewModel.generateMockup(isNewVariant = false) }
                    )
                    MorphicTab.PROMPT -> PromptScreen(uiState = uiState)
                }
            }
        }
    }

    if (showSettings) {
        EngineSettingsSheet(
            currentApiKey = uiState.apiKey,
            currentModel = uiState.selectedModel,
            currentEngineMode = uiState.engineMode,
            onSave = viewModel::saveEngineSettings,
            onDismiss = { showSettings = false }
        )
    }
}

package com.morphic.studio.ui.studio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.model.AnimationCategory
import com.morphic.studio.ui.MorphicUiState
import com.morphic.studio.ui.components.StaggeredReveal
import com.morphic.studio.ui.components.bouncyClick
import com.morphic.studio.ui.theme.MorphicColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    uiState: MorphicUiState,
    onPromptChange: (String) -> Unit,
    onEnhanceIdea: () -> Unit,
    onSelectPrimaryDesign: (String) -> Unit,
    onSelectSecondaryDesign: (String?) -> Unit,
    onToggleAnimation: (String) -> Unit,
    onAutoMatchAnimations: () -> Unit,
    onGenerateMockup: () -> Unit
) {
    var showDesignSheet by remember { mutableStateOf(false) }
    var expandedCategory by remember { mutableStateOf<AnimationCategory?>(AnimationCategory.BUTTONS) }
    val scrollState = rememberScrollState()

    val charCount = uiState.appPrompt.length
    val approxTokens = (charCount / 4).coerceAtLeast(if (charCount > 0) 1 else 0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. App Concept Input Card
        StaggeredReveal(index = 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MorphicColors.Surface)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "APP CONCEPT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphicColors.TextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$charCount ch • ~${approxTokens}t",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphicColors.TextMuted
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MorphicColors.ElectricIris.copy(alpha = 0.16f))
                                .border(
                                    1.dp,
                                    MorphicColors.ElectricIris.copy(alpha = 0.45f),
                                    RoundedCornerShape(999.dp)
                                )
                                .bouncyClick(enabled = !uiState.isEnhancing) { onEnhanceIdea() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (uiState.isEnhancing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        strokeWidth = 1.6.dp,
                                        color = MorphicColors.ElectricIris
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "Enhance Idea",
                                        tint = MorphicColors.ElectricIris,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = "Enhance Idea",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphicColors.TextPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.appPrompt,
                    onValueChange = onPromptChange,
                    placeholder = {
                        Text(
                            text = "Describe your app, screens, and core features...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MorphicColors.TextMuted
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MorphicColors.InputWell,
                        unfocusedContainerColor = MorphicColors.InputWell,
                        focusedBorderColor = MorphicColors.ElectricIris,
                        unfocusedBorderColor = MorphicColors.HairlineBorder,
                        focusedTextColor = MorphicColors.TextPrimary,
                        unfocusedTextColor = MorphicColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. UI/UX Design Selector Card
        StaggeredReveal(index = 1) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MorphicColors.Surface)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(18.dp))
                    .bouncyClick { showDesignSheet = true }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MorphicColors.ElectricIris,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "UI/UX DESIGN SYSTEM",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphicColors.TextSecondary
                        )
                    }
                    Text(
                        text = "16 PRESETS ▾",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphicColors.MintTeal
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PresetMiniPreviewCanvas(
                        preset = uiState.primaryDesign,
                        modifier = Modifier
                            .width(88.dp)
                            .height(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.primaryDesign.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MorphicColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.primaryDesign.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MorphicColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SwatchDot(uiState.primaryDesign.bgHex)
                            SwatchDot(uiState.primaryDesign.accentHex)
                            SwatchDot(uiState.primaryDesign.secondaryAccentHex)
                            if (uiState.secondaryDesign != null) {
                                Text(
                                    text = "+ ${uiState.secondaryDesign!!.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphicColors.MintTeal
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Animation Matrix Selector (7 Categories / 30 Animations)
        StaggeredReveal(index = 2) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MorphicColors.Surface)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MorphicColors.MintTeal,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "MOTION MATRIX (${uiState.selectedAnimationIds.size}/30)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphicColors.TextSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MorphicColors.MintTeal.copy(alpha = 0.14f))
                            .border(
                                1.dp,
                                MorphicColors.MintTeal.copy(alpha = 0.4f),
                                RoundedCornerShape(999.dp)
                            )
                            .bouncyClick { onAutoMatchAnimations() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Auto-Match",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphicColors.MintTeal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimationCategory.entries.forEachIndexed { idx, category ->
                    val anims = remember(category) { DesignCatalog.animationsByCategory(category) }
                    val activeCount = anims.count { it.id in uiState.selectedAnimationIds }
                    val isExpanded = expandedCategory == category

                    if (idx > 0) {
                        HorizontalDivider(
                            color = MorphicColors.HairlineBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .bouncyClick {
                                    expandedCategory = if (isExpanded) null else category
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MorphicColors.TextPrimary
                                )
                                if (activeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MorphicColors.ElectricIris.copy(alpha = 0.22f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$activeCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MorphicColors.ElectricIris
                                        )
                                    }
                                }
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MorphicColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                anims.forEach { anim ->
                                    val selected = anim.id in uiState.selectedAnimationIds
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (selected) MorphicColors.ElectricIris.copy(alpha = 0.20f)
                                                else MorphicColors.InputWell
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) MorphicColors.ElectricIris else MorphicColors.HairlineBorder,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .bouncyClick { onToggleAnimation(anim.id) }
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MorphicColors.MintTeal,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = anim.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MorphicColors.TextPrimary else MorphicColors.TextSecondary
                                        )
                                        Text(
                                            text = "${anim.durationMs}ms",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MorphicColors.TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Primary Action CTA
        StaggeredReveal(index = 3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(MorphicColors.ElectricIris, Color(0xFF5D50E6), MorphicColors.MintTeal)
                        )
                    )
                    .bouncyClick(enabled = !uiState.isGenerating) { onGenerateMockup() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Text(
                            text = "COMPILING MOCKUP & SPEC...",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "GENERATE INTERACTIVE MOCKUP",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showDesignSheet) {
        DesignPickerSheet(
            primaryId = uiState.primaryDesignId,
            secondaryId = uiState.secondaryDesignId,
            onSelectPrimary = onSelectPrimaryDesign,
            onSelectSecondary = onSelectSecondaryDesign,
            onDismiss = { showDesignSheet = false }
        )
    }
}

@Composable
private fun SwatchDot(hex: String) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(parseSafeColor(hex, MorphicColors.ElectricIris))
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
    )
}

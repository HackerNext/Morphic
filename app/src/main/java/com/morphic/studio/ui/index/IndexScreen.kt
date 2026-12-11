package com.morphic.studio.ui.index

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.morphic.studio.data.catalog.DesignEncyclopedia
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.data.model.DesignStyleSpec
import com.morphic.studio.ui.MorphicV2State
import com.morphic.studio.ui.components.MechanicalSearchBar
import com.morphic.studio.ui.components.SectionIndexHeader
import com.morphic.studio.ui.components.mechanicalClick
import com.morphic.studio.ui.components.parseHexColor
import com.morphic.studio.ui.theme.MechColors

@Composable
fun IndexScreen(
    uiState: MorphicV2State,
    onSearchTextChange: (String) -> Unit,
    onSearchSubmit: (String, DesignSource) -> Unit,
    onOpenStyleSpec: (DesignStyleSpec?) -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Global Mechanical Search Bar
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MechanicalSearchBar(
                value = uiState.homeSearchQuery,
                onValueChange = onSearchTextChange,
                placeholder = "Search food tracker, habit app, fintech, bento...",
                onSubmit = {
                    val q = uiState.homeSearchQuery.trim().ifEmpty { "mobile app ui" }
                    onSearchSubmit(q, uiState.activeSource)
                }
            )

            // Live Design Archives Rail (7 Massive Real Sources)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DesignSource.entries.forEach { src ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(MechColors.Chassis)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                            .mechanicalClick { onSearchSubmit(uiState.homeSearchQuery, src) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(MechColors.PhosphorMint)
                        )
                        Text(
                            text = src.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MechColors.TextPrimary
                        )
                        Text(
                            text = src.scaleBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MechColors.TextMuted
                        )
                    }
                }
            }
        }

        // 01 // APP CATEGORIES (18 Real Verticals)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionIndexHeader(
                indexCode = "01",
                title = "APP CATEGORIES",
                trailingTag = "18 VERTICALS • LIVE SEARCH"
            )

            val categoryRows = DesignEncyclopedia.appCategories.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categoryRows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { cat ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MechColors.Chassis)
                                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                                    .mechanicalClick {
                                        onSearchSubmit(cat.searchQuery, uiState.activeSource)
                                    }
                                    .padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cat.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MechColors.SignalOrange
                                    )
                                    Text(
                                        text = cat.platformScope,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MechColors.TextMuted
                                    )
                                }
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MechColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = cat.signaturePatterns,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MechColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 02 // UI/UX DESIGN SYSTEMS (16 Visual Languages with Full Specs & Screen Flows)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionIndexHeader(
                indexCode = "02",
                title = "UI/UX DESIGN SYSTEMS",
                trailingTag = "16 SPECS • TAP FOR DOSSIER"
            )

            val styleRows = DesignEncyclopedia.designStyles.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                styleRows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { style ->
                            StyleSpecimenCard(
                                spec = style,
                                onClick = { onOpenStyleSpec(style) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }

    val activeSpec = uiState.inspectedStyleSpec
    if (activeSpec != null) {
        StyleSpecDossierSheet(
            spec = activeSpec,
            onBrowseSource = { src -> onSearchSubmit(activeSpec.searchQuery, src) },
            onDismiss = { onOpenStyleSpec(null) }
        )
    }
}

@Composable
private fun StyleSpecimenCard(
    spec: DesignStyleSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(MechColors.Chassis)
            .border(1.dp, MechColors.Hairline, RoundedCornerShape(9.dp))
            .mechanicalClick { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Miniature Architectural Canvas Preview
        StyleWireframeCanvas(
            spec = spec,
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, MechColors.Hairline, RoundedCornerShape(6.dp))
        )

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spec.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = MechColors.SignalOrange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniHexDot(spec.bgHex)
                    MiniHexDot(spec.accentHex)
                    MiniHexDot(spec.accent2Hex)
                }
            }
            Text(
                text = spec.name,
                style = MaterialTheme.typography.titleSmall,
                color = MechColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.classification,
                style = MaterialTheme.typography.labelSmall,
                color = MechColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StyleWireframeCanvas(
    spec: DesignStyleSpec,
    modifier: Modifier = Modifier
) {
    val bg = parseHexColor(spec.bgHex, MechColors.Canvas)
    val surf = parseHexColor(spec.surfaceHex, MechColors.Chassis)
    val acc = parseHexColor(spec.accentHex, MechColors.SignalOrange)
    val acc2 = parseHexColor(spec.accent2Hex, MechColors.PhosphorMint)
    val fg = parseHexColor(spec.textHex, MechColors.TextPrimary)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(color = bg)

        val rad = when (spec.id) {
            "neo_brutalism", "editorial_swiss", "retro_y2k" -> 2.dp.toPx()
            "mechanical_industrial", "text_cli", "monochrome_eink" -> 5.dp.toPx()
            else -> 11.dp.toPx()
        }

        if (spec.id == "neo_brutalism") {
            drawRoundRect(
                color = Color(0xFF09090B),
                topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                size = Size(w - 20.dp.toPx(), h - 20.dp.toPx()),
                cornerRadius = CornerRadius(rad)
            )
        }

        // Main wireframe container
        drawRoundRect(
            color = surf,
            topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
            size = Size(w - 16.dp.toPx(), h - 16.dp.toPx()),
            cornerRadius = CornerRadius(rad)
        )
        drawRoundRect(
            color = if (spec.id in setOf("neo_brutalism", "monochrome_eink", "editorial_swiss")) {
                Color(0xFF111111)
            } else fg.copy(alpha = 0.2f),
            topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
            size = Size(w - 16.dp.toPx(), h - 16.dp.toPx()),
            cornerRadius = CornerRadius(rad),
            style = Stroke(width = if (spec.id == "neo_brutalism") 1.8.dp.toPx() else 1.dp.toPx())
        )

        // Headline & subtext bars
        drawRoundRect(
            color = fg.copy(alpha = 0.85f),
            topLeft = Offset(16.dp.toPx(), 16.dp.toPx()),
            size = Size(w * 0.42f, 5.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        drawRoundRect(
            color = fg.copy(alpha = 0.3f),
            topLeft = Offset(16.dp.toPx(), 25.dp.toPx()),
            size = Size(w * 0.28f, 3.5.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Primary action block
        drawRoundRect(
            color = acc,
            topLeft = Offset(16.dp.toPx(), h - 25.dp.toPx()),
            size = Size(w * 0.34f, 10.dp.toPx()),
            cornerRadius = CornerRadius(if (rad > 8f) 14.dp.toPx() else 3.dp.toPx())
        )
        // Status LED
        drawCircle(
            color = acc2,
            radius = 4.5.dp.toPx(),
            center = Offset(w - 18.dp.toPx(), 19.dp.toPx())
        )
    }
}

@Composable
private fun MiniHexDot(hex: String) {
    Box(
        modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(parseHexColor(hex))
            .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun StyleSpecDossierSheet(
    spec: DesignStyleSpec,
    onBrowseSource: (DesignSource) -> Unit,
    onDismiss: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${spec.code} // ${spec.classification}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.SignalOrange
                    )
                    Text(
                        text = spec.name,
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

            // Summary
            Text(
                text = spec.engineeringSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MechColors.TextSecondary
            )

            // Token Swatches
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "BG" to spec.bgHex,
                    "SURF" to spec.surfaceHex,
                    "ACC-1" to spec.accentHex,
                    "ACC-2" to spec.accent2Hex
                ).forEach { (lbl, hex) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(MechColors.RecessedWell)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(parseHexColor(hex))
                                .border(0.8.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        )
                        Text(text = lbl, style = MaterialTheme.typography.labelSmall, color = MechColors.TextMuted)
                        Text(text = hex, style = MaterialTheme.typography.labelSmall, color = MechColors.TextPrimary)
                    }
                }
            }

            // Typography & Structural Specs Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ABOUT // TYPOGRAPHY & ANATOMY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MechColors.PhosphorMint
                )
                SpecKeyVal("DISPLAY FONT", spec.typographyDisplay)
                SpecKeyVal("BODY FONT", spec.typographyBody)
                SpecKeyVal("MONO / DATA", spec.typographyMono)
                HorizontalDivider(color = MechColors.Hairline)
                SpecKeyVal("BORDERS", spec.borderSpec)
                SpecKeyVal("RADII", spec.radiusSpec)
                SpecKeyVal("SHADOWS", spec.shadowSpec)
                SpecKeyVal("GRID", spec.layoutSystem)
            }

            // Screen-by-Screen UX Flow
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
                    text = "SCREEN-BY-SCREEN ARCHITECTURE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MechColors.CyanSpec
                )
                spec.screenFlowNotes.forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = MechColors.TextPrimary
                    )
                }
            }

            // Reference Apps
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                spec.referenceApps.forEach { ref ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(MechColors.Plate)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(5.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = ref, style = MaterialTheme.typography.labelSmall, color = MechColors.TextSecondary)
                    }
                }
            }

            // Launch Endless Real Designs across Sources
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.SignalOrange)
                        .mechanicalClick { onBrowseSource(DesignSource.DRIBBBLE) }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = Color(0xFF0A0B0D),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "BROWSE LIVE ${spec.name.uppercase()} ON DRIBBBLE",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0A0B0D)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF0A0B0D),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(DesignSource.BEHANCE, DesignSource.FIGMA, DesignSource.PINTEREST).forEach { src ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(MechColors.Plate)
                                .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(7.dp))
                                .mechanicalClick { onBrowseSource(src) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = src.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MechColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecKeyVal(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.labelSmall,
            color = MechColors.TextMuted,
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MechColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

package com.morphic.studio.ui.studio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.model.DesignPreset
import com.morphic.studio.ui.components.bouncyClick
import com.morphic.studio.ui.theme.MorphicColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignPickerSheet(
    primaryId: String,
    secondaryId: String?,
    onSelectPrimary: (String) -> Unit,
    onSelectSecondary: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickingSecondary by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) DesignCatalog.designPresets
        else DesignCatalog.designPresets.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.tagline.contains(searchQuery, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MorphicColors.Surface,
        contentColor = MorphicColors.TextPrimary,
        scrimColor = Color.Black.copy(alpha = 0.68f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "UI/UX DESIGN SYSTEMS (16)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphicColors.TextPrimary
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MorphicColors.InputWell)
                        .bouncyClick { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MorphicColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary vs Secondary Blend Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MorphicColors.InputWell)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val pActive = !pickingSecondary
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (pActive) MorphicColors.ElectricIris else Color.Transparent)
                        .bouncyClick { pickingSecondary = false }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Primary Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (pActive) Color.White else MorphicColors.TextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (!pActive) MorphicColors.MintTeal else Color.Transparent)
                        .bouncyClick { pickingSecondary = true }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (secondaryId != null) "Blend Active" else "Accent Blend (Opt.)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!pActive) Color(0xFF071A18) else MorphicColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Filter styles (Glass, Brutalism, Bento, Swiss...)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorphicColors.TextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MorphicColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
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

            if (pickingSecondary && secondaryId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MorphicColors.InputWell)
                        .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(8.dp))
                        .bouncyClick { onSelectSecondary(null) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Clear Secondary Blend",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphicColors.SoftAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(430.dp)
            ) {
                items(filtered, key = { it.id }) { preset ->
                    val isPrimary = preset.id == primaryId
                    val isSecondary = preset.id == secondaryId
                    val borderColor = when {
                        isPrimary -> MorphicColors.ElectricIris
                        isSecondary -> MorphicColors.MintTeal
                        else -> MorphicColors.HairlineBorder
                    }

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MorphicColors.InputWell)
                            .border(
                                width = if (isPrimary || isSecondary) 1.5.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .bouncyClick {
                                if (pickingSecondary) {
                                    onSelectSecondary(if (isSecondary) null else preset.id)
                                } else {
                                    onSelectPrimary(preset.id)
                                }
                            }
                            .padding(10.dp)
                    ) {
                        Box {
                            PresetMiniPreviewCanvas(
                                preset = preset,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            if (isPrimary || isSecondary) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isPrimary) MorphicColors.ElectricIris else MorphicColors.MintTeal)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (isPrimary) Color.White else Color(0xFF071A18),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = if (isPrimary) "1ST" else "BLEND",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPrimary) Color.White else Color(0xFF071A18)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphicColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = preset.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MorphicColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PresetMiniPreviewCanvas(
    preset: DesignPreset,
    modifier: Modifier = Modifier
) {
    val bgColor = parseSafeColor(preset.bgHex, Color(0xFF10131A))
    val surfaceColor = parseSafeColor(preset.surfaceHex, Color(0xFF1E2433))
    val accentColor = parseSafeColor(preset.accentHex, MorphicColors.ElectricIris)
    val accent2Color = parseSafeColor(preset.secondaryAccentHex, MorphicColors.MintTeal)
    val textColor = parseSafeColor(preset.textPrimaryHex, Color.White)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = (preset.radiusPx.coerceIn(2, 22) * 0.5f).dp.toPx()

        drawRect(color = bgColor)

        if (preset.id in setOf("glassmorphism", "aurora_mesh", "apple_liquid_glass", "spatial_hud")) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.25f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.22f, h * 0.25f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent2Color.copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.72f),
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = Offset(w * 0.82f, h * 0.72f)
            )
        }

        // Neo-brutalist hard offset shadow
        if (preset.id == "neo_brutalism") {
            drawRoundRect(
                color = Color(0xFF09090B),
                topLeft = Offset(14.dp.toPx(), 14.dp.toPx()),
                size = Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
        }

        // Main mini card
        val cardLeft = 10.dp.toPx()
        val cardTop = 10.dp.toPx()
        val cardW = w - 20.dp.toPx()
        val cardH = h - 20.dp.toPx()

        drawRoundRect(
            color = if (preset.surfaceHex.startsWith("rgba")) Color.White.copy(alpha = 0.14f) else surfaceColor,
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(corner)
        )

        val strokeW = if (preset.id == "neo_brutalism") 2.dp.toPx() else 1.dp.toPx()
        val strokeColor = when (preset.id) {
            "neo_brutalism", "monochrome_eink", "editorial_swiss" -> Color(0xFF111111)
            else -> textColor.copy(alpha = 0.18f)
        }
        drawRoundRect(
            color = strokeColor,
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(corner),
            style = Stroke(width = strokeW)
        )

        // Mini headline bar
        drawRoundRect(
            color = textColor.copy(alpha = 0.82f),
            topLeft = Offset(cardLeft + 10.dp.toPx(), cardTop + 10.dp.toPx()),
            size = Size(cardW * 0.46f, 6.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        // Mini subline
        drawRoundRect(
            color = textColor.copy(alpha = 0.34f),
            topLeft = Offset(cardLeft + 10.dp.toPx(), cardTop + 21.dp.toPx()),
            size = Size(cardW * 0.32f, 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Mini accent pill CTA
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(cardLeft + 10.dp.toPx(), cardTop + cardH - 17.dp.toPx()),
            size = Size(cardW * 0.38f, 10.dp.toPx()),
            cornerRadius = CornerRadius(if (preset.buttonRadiusPx > 30) 20.dp.toPx() else 3.dp.toPx())
        )
        // Secondary indicator dot
        drawCircle(
            color = accent2Color,
            radius = 5.dp.toPx(),
            center = Offset(cardLeft + cardW - 14.dp.toPx(), cardTop + 15.dp.toPx())
        )
    }
}

fun parseSafeColor(raw: String, fallback: Color): Color {
    return runCatching {
        if (raw.startsWith("#")) {
            val cleaned = raw.removePrefix("#")
            val parsed = cleaned.toLong(16)
            when (cleaned.length) {
                6 -> Color(0xFF000000L or parsed)
                8 -> Color(parsed)
                else -> fallback
            }
        } else {
            fallback
        }
    }.getOrDefault(fallback)
}

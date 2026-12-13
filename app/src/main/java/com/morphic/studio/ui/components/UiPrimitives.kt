package com.morphic.studio.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morphic.studio.ui.theme.DisplayFont
import com.morphic.studio.ui.theme.StudioColors

fun Modifier.tactileClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 620f),
        label = "tactile_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/**
 * Sculpted interlocking modular "M" mark combining:
 * - Figma's layered rounded geometric modules
 * - Dribbble's dynamic kinetic ribbon flow & orb
 * - Behance's crisp architectural contrast
 */
@Composable
fun MorphicBrandMark(
    size: Dp = 28.dp,
    progress: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val p = progress.coerceIn(0f, 1f)

        val p1 = (p / 0.45f).coerceIn(0f, 1f)
        val p2 = ((p - 0.18f) / 0.5f).coerceIn(0f, 1f)
        val p3 = ((p - 0.38f) / 0.5f).coerceIn(0f, 1f)
        val p4 = ((p - 0.62f) / 0.38f).coerceIn(0f, 1f)

        // Subtle sculpted squircle housing
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1A1E2A), Color(0xFF10131B)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            cornerRadius = CornerRadius(w * 0.28f, h * 0.28f)
        )

        val strokeW = w * 0.155f
        val leftX = w * 0.26f
        val midX = w * 0.50f
        val rightX = w * 0.74f
        val topY = h * 0.27f
        val botY = h * 0.73f
        val valleyY = h * 0.56f

        // 1. Left sculpted capsule pillar (Platinum)
        if (p1 > 0f) {
            val curTop = botY - (botY - topY) * p1
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(StudioColors.InkWhite, Color(0xFFD2D8E6))
                ),
                start = Offset(leftX, botY),
                end = Offset(leftX, curTop),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        // 2. Left-to-center kinetic diagonal ribbon (Ice Slate Blue)
        if (p2 > 0f) {
            val endX = leftX + (midX - leftX) * p2
            val endY = topY + (valleyY - topY) * p2
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(StudioColors.IceAccent, StudioColors.Periwinkle),
                    start = Offset(leftX, topY),
                    end = Offset(midX, valleyY)
                ),
                start = Offset(leftX, topY),
                end = Offset(endX, endY),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        // 3. Center-to-right overlapping arch ribbon (Periwinkle Violet)
        if (p3 > 0f) {
            val endX = midX + (rightX - midX) * p3
            val endY = valleyY - (valleyY - (topY + h * 0.08f)) * p3
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(StudioColors.Periwinkle, Color(0xFF7B6BFF)),
                    start = Offset(midX, valleyY),
                    end = Offset(rightX, topY)
                ),
                start = Offset(midX, valleyY),
                end = Offset(endX, endY),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        // 4. Right lower modular capsule (Mint Teal) + Floating Figma/Dribbble precision node
        if (p4 > 0f) {
            val capsuleTop = botY - (botY - h * 0.54f) * p4
            drawLine(
                color = StudioColors.MintAccent,
                start = Offset(rightX, botY),
                end = Offset(rightX, capsuleTop),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = StudioColors.InkWhite,
                radius = strokeW * 0.52f * p4,
                center = Offset(rightX, topY + h * 0.01f)
            )
        }
    }
}

@Composable
fun MorphicWordmarkLockup(
    markSize: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MorphicBrandMark(size = markSize)
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.6).sp,
                        color = StudioColors.InkWhite
                    )
                ) {
                    append("morphic")
                }
                withStyle(
                    SpanStyle(
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = StudioColors.IceAccent
                    )
                ) {
                    append(".")
                }
            }
        )
    }
}

@Composable
fun CleanSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = StudioColors.TextMuted,
            modifier = Modifier.size(17.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioColors.TextMuted,
                    maxLines = 1
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = StudioColors.TextPrimary),
                cursorBrush = SolidColor(StudioColors.InkWhite),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(StudioColors.Elevated)
                    .tactileClick { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = StudioColors.TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

fun parseColorSafe(hex: String, fallback: Color = StudioColors.Elevated): Color {
    return runCatching {
        val clean = hex.trim().removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    }.getOrDefault(fallback)
}

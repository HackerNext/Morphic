package com.morphic.studio.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.morphic.studio.ui.theme.MorphicColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun Modifier.bouncyClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.94f else 1f,
        animationSpec = if (isPressed) {
            spring(dampingRatio = 0.85f, stiffness = 600f)
        } else {
            spring(dampingRatio = 0.65f, stiffness = 380f)
        },
        label = "bouncy_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

@Composable
fun StaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(24f) }

    LaunchedEffect(index) {
        delay(index * 35L)
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        launch {
            offsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f)
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = offsetY.value
        }
    ) {
        content()
    }
}

@Composable
fun MorphicPrismLogo(
    size: Dp = 28.dp,
    animateOnLaunch: Boolean = true,
    modifier: Modifier = Modifier
) {
    val morph = remember { Animatable(if (animateOnLaunch) 0f else 1f) }

    LaunchedEffect(animateOnLaunch) {
        if (animateOnLaunch) {
            morph.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    Canvas(modifier = modifier.size(size)) {
        val t = morph.value
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Interpolate from diamond to hexagonal geometric prism
        val top = Offset(cx, h * (0.14f - 0.04f * t))
        val rightTop = Offset(w * (0.74f + 0.14f * t), h * (0.34f - 0.04f * t))
        val rightBot = Offset(w * (0.74f + 0.14f * t), h * (0.66f + 0.04f * t))
        val bottom = Offset(cx, h * (0.86f + 0.04f * t))
        val leftBot = Offset(w * (0.26f - 0.14f * t), h * (0.66f + 0.04f * t))
        val leftTop = Offset(w * (0.26f - 0.14f * t), h * (0.34f - 0.04f * t))
        val center = Offset(cx, cy + h * 0.02f * t)

        val outerPath = Path().apply {
            moveTo(top.x, top.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightBot.x, rightBot.y)
            lineTo(bottom.x, bottom.y)
            lineTo(leftBot.x, leftBot.y)
            lineTo(leftTop.x, leftTop.y)
            close()
        }

        val topFacet = Path().apply {
            moveTo(top.x, top.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(center.x, center.y)
            lineTo(leftTop.x, leftTop.y)
            close()
        }

        val rightFacet = Path().apply {
            moveTo(center.x, center.y)
            lineTo(rightTop.x, rightTop.y)
            lineTo(rightBot.x, rightBot.y)
            lineTo(bottom.x, bottom.y)
            close()
        }

        drawPath(
            path = outerPath,
            brush = Brush.linearGradient(
                colors = listOf(MorphicColors.ElectricIris, Color(0xFF5647D6))
            )
        )
        drawPath(
            path = topFacet,
            brush = Brush.linearGradient(
                colors = listOf(MorphicColors.MintTeal, MorphicColors.ElectricIris.copy(alpha = 0.85f))
            )
        )
        drawPath(
            path = rightFacet,
            color = MorphicColors.Canvas.copy(alpha = 0.32f)
        )
        drawPath(
            path = outerPath,
            color = MorphicColors.TextPrimary.copy(alpha = 0.9f),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = MorphicColors.TextPrimary.copy(alpha = 0.65f * t),
            start = center,
            end = bottom,
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

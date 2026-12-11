package com.morphic.studio.ui.motion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morphic.studio.ui.theme.MonoFont
import com.morphic.studio.ui.theme.StudioColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun NativeMotionStage(
    motionId: String,
    interactive: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Periodic auto-pulse so grid thumbnails animate continuously; tapping toggles immediately when interactive
    var tick by remember(motionId) { mutableIntStateOf(0) }

    LaunchedEffect(motionId, interactive) {
        while (true) {
            delay(if (interactive) 2100L else 1700L)
            tick++
        }
    }

    val stageModifier = modifier
        .clip(RoundedCornerShape(10.dp))
        .background(StudioColors.Well)
        .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
        .let { m ->
            if (interactive) {
                m.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { tick++ }
            } else m
        }

    Box(modifier = stageModifier, contentAlignment = Alignment.Center) {
        when (motionId) {
            "floating_label" -> FloatingLabelDemo(active = tick % 2 == 1, large = interactive)
            "input_shake" -> InputShakeDemo(trigger = tick, large = interactive)
            "cmd_search" -> ExpandingSearchDemo(expanded = tick % 2 == 1, large = interactive)
            "odometer" -> OdometerDemo(trigger = tick, large = interactive)
            "dialog_pop" -> DialogPopDemo(open = tick % 2 == 1, large = interactive)
            "sheet_scale" -> BottomSheetDemo(open = tick % 2 == 1, large = interactive)
            "toast_island" -> DynamicToastDemo(visible = tick % 2 == 1, large = interactive)
            "push_pop" -> PushPopScreenDemo(pushed = tick % 2 == 1, large = interactive)
            "shared_hero" -> SharedHeroDemo(expanded = tick % 2 == 1, large = interactive)
            "tab_glide" -> GlidingTabDemo(selectedIdx = tick % 3, large = interactive)
            "btn_morph" -> ButtonMorphDemo(phase = tick % 3, large = interactive)
            "liquid_toggle" -> LiquidToggleDemo(checked = tick % 2 == 1, large = interactive)
            "ink_ripple" -> InkRippleDemo(trigger = tick, large = interactive)
            "fab_arc" -> FabArcDemo(open = tick % 2 == 1, large = interactive)
            "pc_window" -> PcWindowDemo(minimized = tick % 2 == 1, large = interactive)
            "pc_dock" -> PcDockDemo(focusIndex = tick % 5, large = interactive)
            "pc_tilt" -> PcTiltDemo(phase = tick % 4, large = interactive)
            "accordion" -> AccordionDemo(open = tick % 2 == 1, large = interactive)
            "swipe_tray" -> SwipeTrayDemo(swiped = tick % 2 == 1, large = interactive)
            "shimmer_check" -> ShimmerCheckDemo(done = tick % 2 == 1, large = interactive)
            else -> FloatingLabelDemo(active = tick % 2 == 1, large = interactive)
        }
    }
}

@Composable
private fun FloatingLabelDemo(active: Boolean, large: Boolean) {
    val labelY by animateDpAsState(if (active) (-9).dp else 0.dp, tween(220, easing = FastOutSlowInEasing), label = "ly")
    val labelScale by animateFloatAsState(if (active) 0.76f else 1f, tween(220), label = "ls")
    val borderCol by animateColorAsState(if (active) StudioColors.IceAccent else StudioColors.BorderActive, tween(200), label = "bc")
    val w = if (large) 220.dp else 124.dp

    Box(
        modifier = Modifier
            .width(w)
            .height(if (large) 52.dp else 40.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.2.dp, borderCol, RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "Email",
            fontSize = if (large) 12.sp else 10.sp,
            color = if (active) StudioColors.IceAccent else StudioColors.TextMuted,
            modifier = Modifier
                .offset(y = labelY)
                .scale(labelScale)
        )
        if (active) {
            Text(
                text = "studio@morphic.io",
                fontSize = if (large) 12.sp else 9.sp,
                color = StudioColors.TextPrimary,
                modifier = Modifier.offset(y = 7.dp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InputShakeDemo(trigger: Int, large: Boolean) {
    val offsetX = remember { Animatable(0f) }
    var isErr by remember { mutableStateOf(false) }

    LaunchedEffect(trigger) {
        isErr = true
        listOf(-12f, 12f, -8f, 8f, -4f, 0f).forEach { target ->
            offsetX.animateTo(target, tween(45))
        }
        delay(550)
        isErr = false
    }

    val borderCol by animateColorAsState(if (isErr) StudioColors.RoseError else StudioColors.BorderActive, tween(150), label = "eb")

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .width(if (large) 210.dp else 120.dp)
            .height(if (large) 46.dp else 36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.2.dp, borderCol, RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (isErr) "Invalid code" else "••••••",
            fontFamily = MonoFont,
            fontSize = if (large) 12.sp else 10.sp,
            color = if (isErr) StudioColors.RoseError else StudioColors.TextSecondary
        )
    }
}

@Composable
private fun ExpandingSearchDemo(expanded: Boolean, large: Boolean) {
    val width by animateDpAsState(
        targetValue = if (expanded) (if (large) 236.dp else 134.dp) else (if (large) 104.dp else 68.dp),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "sw"
    )
    val border by animateColorAsState(if (expanded) StudioColors.InkWhite else StudioColors.BorderActive, tween(220), label = "sb")

    Row(
        modifier = Modifier
            .width(width)
            .height(if (large) 42.dp else 34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Search, null, tint = StudioColors.TextSecondary, modifier = Modifier.size(14.dp))
            Text(
                text = if (expanded) "Search..." else "Find",
                fontSize = if (large) 12.sp else 10.sp,
                color = StudioColors.TextSecondary,
                maxLines = 1
            )
        }
        if (expanded) {
            Text(
                text = "⌘K",
                fontFamily = MonoFont,
                fontSize = 9.sp,
                color = StudioColors.TextMuted
            )
        }
    }
}

@Composable
private fun OdometerDemo(trigger: Int, large: Boolean) {
    val anim = remember { Animatable(1240f) }
    LaunchedEffect(trigger) {
        val next = 1240f + ((trigger % 6) * 437.25f)
        anim.animateTo(next, tween(540, easing = FastOutSlowInEasing))
    }
    Text(
        text = String.format("$%,.2f", anim.value),
        fontFamily = MonoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (large) 28.sp else 16.sp,
        color = StudioColors.InkWhite
    )
}

@Composable
private fun DialogPopDemo(open: Boolean, large: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (open) 1f else 0.76f,
        animationSpec = if (open) spring(dampingRatio = 0.62f, stiffness = 420f) else tween(180),
        label = "ds"
    )
    val alpha by animateFloatAsState(if (open) 1f else 0f, tween(180), label = "da")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f * alpha))
        )
        Box(
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
                .width(if (large) 190.dp else 110.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(StudioColors.Elevated)
                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(10.dp))
                .padding(if (large) 14.dp else 9.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth(0.6f).height(6.dp).clip(CircleShape).background(StudioColors.InkWhite))
                Box(Modifier.fillMaxWidth(0.9f).height(4.dp).clip(CircleShape).background(StudioColors.TextMuted))
                Spacer(Modifier.height(2.dp))
                Box(Modifier.fillMaxWidth().height(if (large) 22.dp else 15.dp).clip(RoundedCornerShape(5.dp)).background(StudioColors.InkWhite))
            }
        }
    }
}

@Composable
private fun BottomSheetDemo(open: Boolean, large: Boolean) {
    val parentScale by animateFloatAsState(if (open) 0.90f else 1f, tween(320), label = "ps")
    val sheetOffset by animateDpAsState(
        targetValue = if (open) 0.dp else (if (large) 120.dp else 72.dp),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "so"
    )

    Box(modifier = Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.BottomCenter) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(parentScale)
                .clip(RoundedCornerShape(9.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Border, RoundedCornerShape(9.dp))
        )
        Box(
            modifier = Modifier
                .offset(y = sheetOffset)
                .fillMaxWidth()
                .fillMaxHeight(0.56f)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(StudioColors.Elevated)
                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(top = 7.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(Modifier.width(28.dp).height(3.dp).clip(CircleShape).background(StudioColors.TextMuted))
        }
    }
}

@Composable
private fun DynamicToastDemo(visible: Boolean, large: Boolean) {
    val yOff by animateDpAsState(
        targetValue = if (visible) (if (large) 20.dp else 12.dp) else (-44).dp,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
        label = "ty"
    )
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(200), label = "ta")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Row(
            modifier = Modifier
                .offset(y = yOff)
                .alpha(alpha)
                .clip(CircleShape)
                .background(StudioColors.Elevated)
                .border(1.dp, StudioColors.BorderActive, CircleShape)
                .padding(horizontal = if (large) 14.dp else 10.dp, vertical = if (large) 7.dp else 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(StudioColors.SageAccent))
            Text("Saved", fontSize = if (large) 12.sp else 10.sp, color = StudioColors.TextPrimary)
        }
    }
}

@Composable
private fun PushPopScreenDemo(pushed: Boolean, large: Boolean) {
    val w = if (large) 160.dp else 104.dp
    val h = if (large) 110.dp else 68.dp
    val backX by animateDpAsState(if (pushed) (-18).dp else 0.dp, tween(300, easing = FastOutSlowInEasing), label = "bx")
    val frontX by animateDpAsState(if (pushed) 0.dp else w, tween(300, easing = FastOutSlowInEasing), label = "fx")

    Box(
        modifier = Modifier
            .size(w, h)
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(9.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = backX)
                .alpha(if (pushed) 0.45f else 1f)
                .padding(10.dp)
        ) {
            Box(Modifier.fillMaxWidth(0.55f).height(6.dp).clip(CircleShape).background(StudioColors.TextSecondary))
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = frontX)
                .background(StudioColors.Elevated)
                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(9.dp))
                .padding(10.dp)
        ) {
            Box(Modifier.fillMaxWidth(0.45f).height(6.dp).clip(CircleShape).background(StudioColors.IceAccent))
        }
    }
}

@Composable
private fun SharedHeroDemo(expanded: Boolean, large: Boolean) {
    val w by animateDpAsState(if (expanded) (if (large) 200.dp else 116.dp) else (if (large) 76.dp else 46.dp), spring(0.76f, 360f), label = "hw")
    val h by animateDpAsState(if (expanded) (if (large) 118.dp else 68.dp) else (if (large) 56.dp else 34.dp), spring(0.76f, 360f), label = "hh")

    Box(
        modifier = Modifier
            .size(w, h)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(StudioColors.IceAccent, Color(0xFF4F72C7))))
            .padding(10.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Box(Modifier.fillMaxWidth(0.5f).height(5.dp).clip(CircleShape).background(StudioColors.InkWhite.copy(alpha = 0.85f)))
    }
}

@Composable
private fun GlidingTabDemo(selectedIdx: Int, large: Boolean) {
    val slotW = if (large) 68.dp else 38.dp
    val offX by animateDpAsState(slotW * selectedIdx, spring(dampingRatio = 0.72f, stiffness = 420f), label = "tx")

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(9.dp))
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = offX)
                .width(slotW)
                .height(if (large) 30.dp else 22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(StudioColors.InkWhite)
        )
        Row {
            listOf("A", "B", "C").forEachIndexed { idx, label ->
                Box(
                    modifier = Modifier.width(slotW).height(if (large) 30.dp else 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = if (large) 12.sp else 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedIdx == idx) StudioColors.InkDark else StudioColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ButtonMorphDemo(phase: Int, large: Boolean) {
    val w by animateDpAsState(
        targetValue = when (phase) {
            1 -> if (large) 44.dp else 34.dp
            else -> if (large) 150.dp else 96.dp
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
        label = "bw"
    )
    val bg by animateColorAsState(
        targetValue = when (phase) {
            2 -> StudioColors.SageAccent
            else -> StudioColors.InkWhite
        },
        animationSpec = tween(220),
        label = "bb"
    )

    Box(
        modifier = Modifier
            .width(w)
            .height(if (large) 44.dp else 34.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        when (phase) {
            1 -> CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = StudioColors.InkDark
            )
            2 -> Icon(Icons.Rounded.Check, null, tint = StudioColors.InkDark, modifier = Modifier.size(17.dp))
            else -> Text("Save", fontSize = if (large) 13.sp else 11.sp, fontWeight = FontWeight.SemiBold, color = StudioColors.InkDark)
        }
    }
}

@Composable
private fun LiquidToggleDemo(checked: Boolean, large: Boolean) {
    val trackW = if (large) 62.dp else 48.dp
    val trackH = if (large) 34.dp else 26.dp
    val thumbSz = if (large) 26.dp else 20.dp
    val travel = trackW - thumbSz - 8.dp
    val x by animateDpAsState(if (checked) travel else 0.dp, spring(dampingRatio = 0.6f, stiffness = 460f), label = "lx")
    val bg by animateColorAsState(if (checked) StudioColors.InkWhite else StudioColors.Elevated, tween(220), label = "lbg")

    Box(
        modifier = Modifier
            .size(trackW, trackH)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, StudioColors.BorderActive, CircleShape)
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = x)
                .size(thumbSz)
                .clip(CircleShape)
                .background(if (checked) StudioColors.InkDark else StudioColors.TextSecondary)
        )
    }
}

@Composable
private fun InkRippleDemo(trigger: Int, large: Boolean) {
    val prog = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        prog.snapTo(0f)
        prog.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }
    Box(
        modifier = Modifier
            .width(if (large) 180.dp else 108.dp)
            .height(if (large) 64.dp else 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.maxDimension * 0.72f * prog.value
            drawCircle(
                color = StudioColors.IceAccent.copy(alpha = (1f - prog.value) * 0.45f),
                radius = r,
                center = Offset(size.width * 0.5f, size.height * 0.5f)
            )
        }
        Text("Tap", fontSize = if (large) 12.sp else 10.sp, color = StudioColors.TextPrimary)
    }
}

@Composable
private fun FabArcDemo(open: Boolean, large: Boolean) {
    val rot by animateFloatAsState(if (open) 45f else 0f, spring(0.66f, 440f), label = "fr")
    val spread by animateDpAsState(if (open) (if (large) 50.dp else 32.dp) else 0.dp, spring(0.66f, 420f), label = "fs")
    val alpha by animateFloatAsState(if (open) 1f else 0f, tween(200), label = "fa")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .offset(x = -spread, y = -spread * 0.5f)
                .alpha(alpha)
                .size(if (large) 28.dp else 20.dp)
                .clip(CircleShape)
                .background(StudioColors.IceAccent)
        )
        Box(
            modifier = Modifier
                .offset(x = spread, y = -spread * 0.5f)
                .alpha(alpha)
                .size(if (large) 28.dp else 20.dp)
                .clip(CircleShape)
                .background(StudioColors.SageAccent)
        )
        Box(
            modifier = Modifier
                .size(if (large) 44.dp else 32.dp)
                .clip(CircleShape)
                .background(StudioColors.InkWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Add,
                null,
                tint = StudioColors.InkDark,
                modifier = Modifier.size(if (large) 22.dp else 16.dp).rotate(rot)
            )
        }
    }
}

@Composable
private fun PcWindowDemo(minimized: Boolean, large: Boolean) {
    val scale by animateFloatAsState(if (minimized) 0.16f else 1f, tween(340, easing = FastOutSlowInEasing), label = "ws")
    val yOff by animateDpAsState(if (minimized) (if (large) 62.dp else 36.dp) else 0.dp, tween(340), label = "wy")
    val alpha by animateFloatAsState(if (minimized) 0f else 1f, tween(240), label = "wa")

    Box(modifier = Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .offset(y = yOff)
                .scale(scale)
                .alpha(alpha)
                .width(if (large) 190.dp else 112.dp)
                .height(if (large) 106.dp else 64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(8.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioColors.Elevated)
                    .padding(horizontal = 7.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF27C93F)))
            }
            Box(Modifier.fillMaxSize().padding(8.dp)) {
                Box(Modifier.fillMaxWidth(0.5f).height(5.dp).clip(CircleShape).background(StudioColors.TextMuted))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(42.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(StudioColors.BorderActive)
        )
    }
}

@Composable
private fun PcDockDemo(focusIndex: Int, large: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        (0..4).forEach { i ->
            val diff = kotlin.math.abs(i - focusIndex)
            val targetScale = when (diff) {
                0 -> 1.38f
                1 -> 1.14f
                else -> 1f
            }
            val sc by animateFloatAsState(targetScale, spring(0.72f, 440f), label = "dk$i")
            val lift by animateDpAsState(if (diff == 0) (-6).dp else if (diff == 1) (-2).dp else 0.dp, spring(0.72f, 440f), label = "dkl$i")

            Box(
                modifier = Modifier
                    .offset(y = lift)
                    .scale(sc)
                    .size(if (large) 26.dp else 16.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (diff == 0) StudioColors.InkWhite else StudioColors.Elevated)
                    .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(5.dp))
            )
        }
    }
}

@Composable
private fun PcTiltDemo(phase: Int, large: Boolean) {
    val rxTarget = when (phase) { 0 -> 14f; 1 -> -12f; 2 -> 10f; else -> -8f }
    val ryTarget = when (phase) { 0 -> -16f; 1 -> 16f; 2 -> 12f; else -> -12f }
    val rx by animateFloatAsState(rxTarget, spring(0.75f, 300f), label = "rx")
    val ry by animateFloatAsState(ryTarget, spring(0.75f, 300f), label = "ry")

    Box(
        modifier = Modifier
            .width(if (large) 170.dp else 102.dp)
            .height(if (large) 98.dp else 60.dp)
            .graphicsLayer {
                rotationX = rx
                rotationY = ry
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.linearGradient(listOf(StudioColors.Elevated, StudioColors.Surface)))
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(10.dp))
            .padding(10.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Box(Modifier.fillMaxWidth(0.55f).height(5.dp).clip(CircleShape).background(StudioColors.IceAccent))
    }
}

@Composable
private fun AccordionDemo(open: Boolean, large: Boolean) {
    val h by animateDpAsState(if (open) (if (large) 92.dp else 62.dp) else (if (large) 38.dp else 30.dp), spring(0.8f, 380f), label = "ah")
    Column(
        modifier = Modifier
            .width(if (large) 200.dp else 118.dp)
            .height(h)
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(9.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.width(56.dp).height(6.dp).clip(CircleShape).background(StudioColors.InkWhite))
            Box(Modifier.size(6.dp).clip(CircleShape).background(StudioColors.IceAccent))
        }
        if (open) {
            Box(Modifier.fillMaxWidth(0.85f).height(4.dp).clip(CircleShape).background(StudioColors.TextMuted))
            Box(Modifier.fillMaxWidth(0.6f).height(4.dp).clip(CircleShape).background(StudioColors.TextMuted))
        }
    }
}

@Composable
private fun SwipeTrayDemo(swiped: Boolean, large: Boolean) {
    val shift by animateDpAsState(if (swiped) (if (large) (-64).dp else (-38).dp) else 0.dp, spring(0.76f, 400f), label = "sx")
    Box(
        modifier = Modifier
            .width(if (large) 204.dp else 120.dp)
            .height(if (large) 46.dp else 34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(StudioColors.RoseError.copy(alpha = 0.85f))
            .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(9.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = shift)
                .clip(RoundedCornerShape(9.dp))
                .background(StudioColors.Surface)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(Modifier.width(52.dp).height(5.dp).clip(CircleShape).background(StudioColors.InkWhite))
        }
    }
}

@Composable
private fun ShimmerCheckDemo(done: Boolean, large: Boolean) {
    val inf = rememberInfiniteTransition(label = "shim")
    val shift by inf.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "sh"
    )
    val drawProg = remember { Animatable(0f) }
    LaunchedEffect(done) {
        if (done) {
            drawProg.snapTo(0f)
            drawProg.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        }
    }

    if (!done) {
        Box(
            modifier = Modifier
                .width(if (large) 170.dp else 104.dp)
                .height(if (large) 44.dp else 30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(StudioColors.Surface, StudioColors.BorderActive, StudioColors.Surface),
                        start = Offset(shift * 220f, 0f),
                        end = Offset(shift * 220f + 160f, 80f)
                    )
                )
        )
    } else {
        Box(
            modifier = Modifier
                .size(if (large) 56.dp else 40.dp)
                .clip(CircleShape)
                .background(StudioColors.SageAccent.copy(alpha = 0.14f))
                .border(1.5.dp, StudioColors.SageAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(if (large) 26.dp else 18.dp)) {
                val p = Path().apply {
                    moveTo(size.width * 0.15f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.78f)
                    lineTo(size.width * 0.86f, size.height * 0.24f)
                }
                val pm = PathMeasure()
                pm.setPath(p, false)
                val out = Path()
                pm.getSegment(0f, pm.length * drawProg.value, out, true)
                drawPath(
                    path = out,
                    color = StudioColors.SageAccent,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

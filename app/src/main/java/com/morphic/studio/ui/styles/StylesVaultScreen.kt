package com.morphic.studio.ui.styles

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.model.DesignDossier
import com.morphic.studio.data.model.DesignSource
import com.morphic.studio.data.model.DesignStyleSpec
import com.morphic.studio.data.model.StylesSubTab
import com.morphic.studio.ui.MorphicV4State
import com.morphic.studio.ui.components.parseColorSafe
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.theme.MonoFont
import com.morphic.studio.ui.theme.StudioColors
import java.io.File

@Composable
fun StylesVaultScreen(
    uiState: MorphicV4State,
    onSelectSubTab: (StylesSubTab) -> Unit,
    onOpenStyleSpec: (DesignStyleSpec?) -> Unit,
    onBrowseStyle: (String, DesignSource) -> Unit,
    onPickScreenshot: (Uri) -> Unit,
    onOpenDossier: (DesignDossier) -> Unit,
    onDeleteDossier: (String) -> Unit,
    onOpenBookmark: (String, String) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onPickScreenshot(uri)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                StylesSubTab.entries.forEach { tab ->
                    val active = uiState.stylesSubTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) StudioColors.InkWhite else Color.Transparent)
                            .tactileClick { onSelectSubTab(tab) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tab == StylesSubTab.SAVED && uiState.savedDossiers.isNotEmpty()) {
                                "${tab.label} · ${uiState.savedDossiers.size}"
                            } else tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) StudioColors.InkDark else StudioColors.TextSecondary
                        )
                    }
                }
            }

            when (uiState.stylesSubTab) {
                StylesSubTab.SYSTEMS -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(DesignCatalog.styleSpecs, key = { it.id }) { spec ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StudioColors.Surface)
                                    .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                                    .tactileClick { onOpenStyleSpec(spec) }
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StylePhoneMockupCanvas(
                                    spec = spec,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(114.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .border(1.dp, StudioColors.Border, RoundedCornerShape(9.dp))
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = spec.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StudioColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        DotSwatch(spec.bgHex)
                                        DotSwatch(spec.accentHex)
                                    }
                                }
                            }
                        }
                    }
                }

                StylesSubTab.SAVED -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(StudioColors.InkWhite)
                                .tactileClick(enabled = !uiState.isAnalyzingScreen) { picker.launch("image/*") }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.isAnalyzingScreen) {
                                    CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp, color = StudioColors.InkDark)
                                    Text("Analyzing...", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
                                } else {
                                    Icon(Icons.Rounded.AddPhotoAlternate, null, tint = StudioColors.InkDark, modifier = Modifier.size(17.dp))
                                    Text("Scan Screenshot Specs", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
                                }
                            }
                        }

                        if (uiState.savedDossiers.isNotEmpty()) {
                            Text("Scanned Specs", style = MaterialTheme.typography.labelMedium, color = StudioColors.TextSecondary)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.savedDossiers.forEach { d ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(StudioColors.Surface)
                                            .border(1.dp, StudioColors.Border, RoundedCornerShape(11.dp))
                                            .tactileClick { onOpenDossier(d) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Text(d.title, style = MaterialTheme.typography.titleSmall, color = StudioColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                d.hexPalette.take(5).forEach { DotSwatch(it) }
                                                Spacer(Modifier.width(4.dp))
                                                Text(d.uiStyle, style = MaterialTheme.typography.bodySmall, color = StudioColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            "Delete",
                                            tint = StudioColors.TextMuted,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .tactileClick { onDeleteDossier(d.id) }
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.savedBookmarks.isNotEmpty()) {
                            Text("Bookmarks", style = MaterialTheme.typography.labelMedium, color = StudioColors.TextSecondary)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.savedBookmarks.forEach { bm ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(StudioColors.Surface)
                                            .border(1.dp, StudioColors.Border, RoundedCornerShape(11.dp))
                                            .tactileClick { onOpenBookmark(bm.url, bm.title) }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(bm.title, style = MaterialTheme.typography.titleSmall, color = StudioColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(bm.sourceName, style = MaterialTheme.typography.bodySmall, color = StudioColors.TextMuted)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Icon(Icons.Rounded.OpenInNew, "Open", tint = StudioColors.TextSecondary, modifier = Modifier.size(16.dp))
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                "Delete",
                                                tint = StudioColors.TextMuted,
                                                modifier = Modifier
                                                    .size(17.dp)
                                                    .tactileClick { onDeleteBookmark(bm.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }

        val activeSpec = uiState.inspectedStyleSpec
        if (activeSpec != null) {
            StyleSpecOverlay(
                spec = activeSpec,
                onBrowse = { src -> onBrowseStyle(activeSpec.searchQuery, src) },
                onClose = { onOpenStyleSpec(null) }
            )
        }
    }
}

@Composable
private fun StylePhoneMockupCanvas(spec: DesignStyleSpec, modifier: Modifier = Modifier) {
    val bg = parseColorSafe(spec.bgHex, StudioColors.Canvas)
    val surf = parseColorSafe(spec.surfaceHex, StudioColors.Surface)
    val acc = parseColorSafe(spec.accentHex, StudioColors.InkWhite)
    val acc2 = parseColorSafe(spec.accent2Hex, StudioColors.IceAccent)
    val fg = parseColorSafe(spec.textHex, StudioColors.TextPrimary)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(bg)

        if (spec.id in setOf("glassmorphism", "liquid_glass", "aurora_mesh", "spatial_hud")) {
            drawCircle(
                brush = Brush.radialGradient(listOf(acc.copy(alpha = 0.42f), Color.Transparent), Offset(w * 0.25f, h * 0.25f), w * 0.55f),
                radius = w * 0.55f,
                center = Offset(w * 0.25f, h * 0.25f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(acc2.copy(alpha = 0.36f), Color.Transparent), Offset(w * 0.8f, h * 0.78f), w * 0.5f),
                radius = w * 0.5f,
                center = Offset(w * 0.8f, h * 0.78f)
            )
        }

        val r = when (spec.id) {
            "neo_brutal", "editorial_serif", "retro_pixel", "eink_mono" -> 3.dp.toPx()
            "titanium_minimal", "cli_text" -> 7.dp.toPx()
            else -> 13.dp.toPx()
        }

        drawCircle(fg.copy(alpha = 0.45f), 2.5.dp.toPx(), Offset(12.dp.toPx(), 11.dp.toPx()))
        drawRoundRect(fg.copy(alpha = 0.35f), Offset(w - 30.dp.toPx(), 9.dp.toPx()), Size(18.dp.toPx(), 4.dp.toPx()), CornerRadius(2.dp.toPx()))

        val cardY = 20.dp.toPx()
        val cardH = h * 0.44f
        if (spec.id == "neo_brutal") {
            drawRoundRect(Color(0xFF09090B), Offset(13.dp.toPx(), cardY + 3.dp.toPx()), Size(w - 20.dp.toPx(), cardH), CornerRadius(r))
        }
        drawRoundRect(surf, Offset(10.dp.toPx(), cardY), Size(w - 20.dp.toPx(), cardH), CornerRadius(r))
        drawRoundRect(
            color = if (spec.id in setOf("neo_brutal", "eink_mono", "editorial_serif")) Color(0xFF111111) else fg.copy(alpha = 0.16f),
            topLeft = Offset(10.dp.toPx(), cardY),
            size = Size(w - 20.dp.toPx(), cardH),
            cornerRadius = CornerRadius(r),
            style = Stroke(if (spec.id == "neo_brutal") 1.8.dp.toPx() else 0.9.dp.toPx())
        )
        drawRoundRect(fg.copy(alpha = 0.85f), Offset(18.dp.toPx(), cardY + 10.dp.toPx()), Size(w * 0.38f, 5.dp.toPx()), CornerRadius(2.dp.toPx()))
        drawRoundRect(acc, Offset(18.dp.toPx(), cardY + cardH - 16.dp.toPx()), Size(w * 0.30f, 8.dp.toPx()), CornerRadius(if (r > 8f) 10.dp.toPx() else 2.dp.toPx()))

        val rowY = cardY + cardH + 7.dp.toPx()
        val tileW = (w - 26.dp.toPx()) / 2f
        val tileH = h - rowY - 10.dp.toPx()
        if (tileH > 10f) {
            drawRoundRect(surf, Offset(10.dp.toPx(), rowY), Size(tileW, tileH), CornerRadius(r * 0.8f))
            drawRoundRect(surf, Offset(16.dp.toPx() + tileW, rowY), Size(tileW, tileH), CornerRadius(r * 0.8f))
            drawCircle(acc2, 4.dp.toPx(), Offset(20.dp.toPx(), rowY + tileH / 2f))
            drawCircle(acc, 4.dp.toPx(), Offset(26.dp.toPx() + tileW, rowY + tileH / 2f))
        }
    }
}

@Composable
private fun DotSwatch(hex: String) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(parseColorSafe(hex))
            .border(0.6.dp, Color.White.copy(alpha = 0.25f), CircleShape)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StyleSpecOverlay(
    spec: DesignStyleSpec,
    onBrowse: (DesignSource) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Canvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(spec.name, style = MaterialTheme.typography.headlineSmall, color = StudioColors.TextPrimary)
                Text(spec.tag, style = MaterialTheme.typography.labelSmall, color = StudioColors.IceAccent)
            }
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape).background(StudioColors.Surface).border(1.dp, StudioColors.Border, CircleShape).tactileClick { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close", tint = StudioColors.TextPrimary, modifier = Modifier.size(17.dp))
            }
        }

        StylePhoneMockupCanvas(
            spec = spec,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(14.dp))
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(spec.bgHex, spec.surfaceHex, spec.accentHex, spec.accent2Hex).forEach { hex ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, RoundedCornerShape(9.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(parseColorSafe(hex))
                            .border(0.6.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(5.dp))
                    )
                    Text(hex, style = MaterialTheme.typography.labelSmall, color = StudioColors.TextSecondary)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            SpecPair("Display", spec.displayFont)
            SpecPair("Body", spec.bodyFont)
            HorizontalDivider(color = StudioColors.Border)
            SpecPair("Radius", spec.radiusSpec)
            SpecPair("Border", spec.borderSpec)
            SpecPair("Layout", spec.layoutSpec)
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            spec.referenceApps.forEach { app ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(app, style = MaterialTheme.typography.bodySmall, color = StudioColors.TextSecondary)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(StudioColors.InkWhite)
                .tactileClick { onBrowse(DesignSource.BEHANCE) }
                .padding(vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Browse on Behance", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = StudioColors.InkDark, modifier = Modifier.size(16.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(DesignSource.DRIBBBLE, DesignSource.SCREENLANE, DesignSource.UI_GARAGE).forEach { src ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, RoundedCornerShape(9.dp))
                        .tactileClick { onBrowse(src) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(src.title, style = MaterialTheme.typography.labelMedium, color = StudioColors.TextPrimary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignDossierOverlay(
    dossier: DesignDossier,
    onToast: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Canvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dossier.title, style = MaterialTheme.typography.headlineSmall, color = StudioColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${dossier.sourceLabel} · ${dossier.uiStyle}", style = MaterialTheme.typography.bodySmall, color = StudioColors.IceAccent)
            }
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape).background(StudioColors.Surface).border(1.dp, StudioColors.Border, CircleShape).tactileClick { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close", tint = StudioColors.TextPrimary, modifier = Modifier.size(17.dp))
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            dossier.hexPalette.forEach { hex ->
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(StudioColors.Surface)
                        .border(1.dp, StudioColors.Border, CircleShape)
                        .tactileClick {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Hex", hex))
                            onToast("Copied $hex")
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DotSwatch(hex)
                    Text(hex, style = MaterialTheme.typography.labelSmall, color = StudioColors.TextPrimary)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpecPair("Style", dossier.uiStyle)
            SpecPair("Display", dossier.displayFont)
            SpecPair("Body", dossier.bodyFont)
            HorizontalDivider(color = StudioColors.Border)
            SpecPair("Layout", dossier.layoutAnatomy)
            SpecPair("Notes", dossier.typographyNotes)
            if (dossier.screenUxNotes.isNotBlank()) {
                SpecPair("UX Flow", dossier.screenUxNotes)
            }
        }

        if (dossier.componentsDetected.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                dossier.componentsDetected.forEach { comp ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(StudioColors.Surface)
                            .border(1.dp, StudioColors.Border, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(comp, style = MaterialTheme.typography.bodySmall, color = StudioColors.TextSecondary)
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = dossier.builderPrompt,
                fontFamily = MonoFont,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = StudioColors.TextSecondary
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.InkWhite)
                    .tactileClick {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(dossier.title, dossier.builderPrompt))
                        onToast("Prompt copied")
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.ContentCopy, null, tint = StudioColors.InkDark, modifier = Modifier.size(15.dp))
                    Text("Copy Prompt", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(11.dp))
                    .tactileClick { shareMarkdown(context, dossier) }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Share, null, tint = StudioColors.TextPrimary, modifier = Modifier.size(15.dp))
                    Text("Export .md", style = MaterialTheme.typography.labelLarge, color = StudioColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun SpecPair(key: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(key, style = MaterialTheme.typography.bodySmall, color = StudioColors.TextMuted, modifier = Modifier.width(64.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = StudioColors.TextPrimary, modifier = Modifier.weight(1f))
    }
}

private fun shareMarkdown(context: Context, dossier: DesignDossier) {
    runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "morphic_${System.currentTimeMillis()}.md")
        file.writeText(dossier.builderPrompt, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            putExtra(Intent.EXTRA_TEXT, dossier.builderPrompt)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(i, "Export Specs"))
    }
}

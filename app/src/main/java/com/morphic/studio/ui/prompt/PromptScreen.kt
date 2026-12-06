package com.morphic.studio.ui.prompt

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.morphic.studio.data.catalog.DesignCatalog
import com.morphic.studio.data.engine.ProceduralMockupEngine
import com.morphic.studio.ui.MorphicUiState
import com.morphic.studio.ui.components.bouncyClick
import com.morphic.studio.ui.theme.JetBrainsMonoFontFamily
import com.morphic.studio.ui.theme.MorphicColors
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun PromptScreen(uiState: MorphicUiState) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val compiledPrompt = remember(
        uiState.activeVersion,
        uiState.appPrompt,
        uiState.primaryDesignId,
        uiState.secondaryDesignId,
        uiState.selectedAnimationIds
    ) {
        uiState.activeVersion?.masterPrompt ?: ProceduralMockupEngine.compileMasterPrompt(
            userPrompt = uiState.appPrompt,
            primaryStyle = uiState.primaryDesign,
            secondaryStyle = uiState.secondaryDesign,
            selectedAnimations = DesignCatalog.findAnimations(uiState.selectedAnimationIds),
            overrides = emptyList()
        )
    }

    val overrideCount = uiState.activeVersion?.overrides?.size ?: 0
    val tokenEstimate = (compiledPrompt.length / 4).coerceAtLeast(1)

    val copyBg by animateColorAsState(
        targetValue = if (copied) MorphicColors.MintTeal else MorphicColors.ElectricIris,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 400f),
        label = "copy_bg"
    )
    val copyFg = if (copied) Color(0xFF071A18) else Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Metadata telemetry row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricPill(
                label = "STYLE",
                value = uiState.primaryDesign.name.substringBefore(" "),
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                label = "MOTION",
                value = "${uiState.selectedAnimationIds.size} specs",
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                label = "PATCHES",
                value = "$overrideCount edits",
                accent = if (overrideCount > 0) MorphicColors.SoftAmber else MorphicColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                label = "TOKENS",
                value = "~$tokenEstimate",
                modifier = Modifier.weight(1f)
            )
        }

        // Monospace Specification Output Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(MorphicColors.Surface)
                .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            SelectionContainer {
                Text(
                    text = compiledPrompt,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 18.sp,
                    color = MorphicColors.TextPrimary,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )
            }
        }

        // Action CTA Row: COPY PROMPT + EXPORT .MD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1.4f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(copyBg)
                    .bouncyClick {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Morphic Master Prompt", compiledPrompt))
                        copied = true
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = copyFg,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (copied) "COPIED ✓" else "COPY PROMPT",
                        style = MaterialTheme.typography.labelLarge,
                        color = copyFg
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MorphicColors.Surface)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(999.dp))
                    .bouncyClick { exportMarkdownFile(context, compiledPrompt) }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = MorphicColors.MintTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "EXPORT .MD",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphicColors.TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    accent: Color = MorphicColors.TextPrimary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MorphicColors.Surface)
            .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MorphicColors.TextMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            maxLines = 1
        )
    }
}

private fun exportMarkdownFile(context: Context, markdownContent: String) {
    runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "morphic_spec_${System.currentTimeMillis()}.md")
        file.writeText(markdownContent, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            putExtra(Intent.EXTRA_SUBJECT, "Morphic UI/UX & Motion Spec")
            putExtra(Intent.EXTRA_TEXT, markdownContent)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Export .MD Specification"))
    }.onFailure {
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, markdownContent)
        }
        context.startActivity(Intent.createChooser(fallback, "Share Prompt"))
    }
}

package com.morphic.studio.ui.vault

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.morphic.studio.data.model.DesignDossier
import com.morphic.studio.ui.MorphicV2State
import com.morphic.studio.ui.components.SectionIndexHeader
import com.morphic.studio.ui.components.mechanicalClick
import com.morphic.studio.ui.components.parseHexColor
import com.morphic.studio.ui.theme.JetBrainsMonoFamily
import com.morphic.studio.ui.theme.MechColors
import java.io.File

@Composable
fun VaultInspectScreen(
    uiState: MorphicV2State,
    onPickScreenshot: (Uri) -> Unit,
    onOpenDossier: (DesignDossier) -> Unit,
    onDeleteDossier: (String) -> Unit,
    onOpenBookmark: (String, String) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onPickScreenshot(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 01 // SCREENSHOT DECONSTRUCTOR MODULE
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MechColors.Chassis)
                .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(10.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionIndexHeader(
                indexCode = "01",
                title = "SCREENSHOT SPEC DECONSTRUCTOR",
                trailingTag = if (uiState.apiKey.isNotBlank()) "GEMINI VISION" else "LOCAL HEX"
            )
            Text(
                text = "Import any app screenshot (or Share directly to Morphic) to extract exact hex palettes, UI style classification, typography pairings, and a copyable AI builder prompt.",
                style = MaterialTheme.typography.bodySmall,
                color = MechColors.TextSecondary
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.SignalOrange)
                    .mechanicalClick(enabled = !uiState.isAnalyzingScreen) {
                        imagePicker.launch("image/*")
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.isAnalyzingScreen) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF0A0B0D)
                        )
                        Text(
                            text = "DECONSTRUCTING DESIGN...",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0A0B0D)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = Color(0xFF0A0B0D),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "IMPORT SCREENSHOT TO SCAN SPECS",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0A0B0D)
                        )
                    }
                }
            }
        }

        // 02 // SCANNED DESIGN DOSSIERS VAULT
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionIndexHeader(
                indexCode = "02",
                title = "SCANNED SPEC DOSSIERS",
                trailingTag = "${uiState.savedDossiers.size} SAVED"
            )

            if (uiState.savedDossiers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.RecessedWell)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "No scanned dossiers yet. Tap SCAN SPECS in EXPLORE or import a screenshot above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MechColors.TextMuted
                    )
                }
            } else {
                uiState.savedDossiers.forEach { dossier ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(MechColors.Chassis)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(9.dp))
                            .mechanicalClick { onOpenDossier(dossier) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dossier.sourceLabel.uppercase()} // ${dossier.uiStyle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MechColors.SignalOrange,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dossier.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MechColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MechColors.Plate)
                                    .mechanicalClick { onDeleteDossier(dossier.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = MechColors.TextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            dossier.hexPalette.take(6).forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(hex))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 03 // BOOKMARKED DESIGN URLS
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionIndexHeader(
                indexCode = "03",
                title = "BOOKMARKED DESIGNS",
                trailingTag = "${uiState.savedBookmarks.size} LINKS"
            )

            if (uiState.savedBookmarks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.RecessedWell)
                        .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Use the Bookmark button in EXPLORE to save Dribbble, Figma, or Behance flows here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MechColors.TextMuted
                    )
                }
            } else {
                uiState.savedBookmarks.forEach { bm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MechColors.Chassis)
                            .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                            .mechanicalClick { onOpenBookmark(bm.url, bm.title) }
                            .padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bm.sourceName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MechColors.PhosphorMint
                            )
                            Text(
                                text = bm.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MechColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInBrowser,
                                contentDescription = "Open",
                                tint = MechColors.CyanSpec,
                                modifier = Modifier.size(18.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove",
                                tint = MechColors.TextMuted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .mechanicalClick { onDeleteBookmark(bm.id) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DesignDossierSheet(
    dossier: DesignDossier,
    onPostToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ABOUT // ${dossier.sourceLabel.uppercase()} SPEC DOSSIER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.SignalOrange
                    )
                    Text(
                        text = dossier.title,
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

            // Style Classification
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("UI/UX STYLE CLASSIFICATION", style = MaterialTheme.typography.labelSmall, color = MechColors.PhosphorMint)
                Text(dossier.uiStyle, style = MaterialTheme.typography.titleMedium, color = MechColors.TextPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dossier.subStyles.forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(MechColors.Plate)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(tag, style = MaterialTheme.typography.labelSmall, color = MechColors.CyanSpec)
                        }
                    }
                }
            }

            // Tap-to-Copy Pixel-Extracted Hex Palette
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("EXTRACTED PIXEL PALETTE (TAP TO COPY HEX)", style = MaterialTheme.typography.labelSmall, color = MechColors.TextMuted)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dossier.hexPalette.forEach { hex ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(MechColors.RecessedWell)
                                .border(1.dp, MechColors.Hairline, RoundedCornerShape(7.dp))
                                .mechanicalClick {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Hex Color", hex))
                                    onPostToast("Copied $hex")
                                }
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(parseHexColor(hex))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
                            )
                            Text(hex, style = MaterialTheme.typography.labelSmall, color = MechColors.TextPrimary)
                        }
                    }
                }
            }

            // Typography & Layout Spec Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("TYPOGRAPHY & LAYOUT ANATOMY", style = MaterialTheme.typography.labelSmall, color = MechColors.CyanSpec)
                DossierRow("DISPLAY", dossier.displayFont)
                DossierRow("BODY", dossier.bodyFont)
                DossierRow("TYPE NOTES", dossier.typographyNotes)
                HorizontalDivider(color = MechColors.Hairline)
                DossierRow("LAYOUT", dossier.layoutAnatomy)
                DossierRow("UX FLOW", dossier.screenUxNotes)
            }

            if (dossier.componentsDetected.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dossier.componentsDetected.forEach { comp ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(MechColors.Plate)
                                .border(1.dp, MechColors.Hairline, RoundedCornerShape(5.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(comp, style = MaterialTheme.typography.labelSmall, color = MechColors.TextPrimary)
                        }
                    }
                }
            }

            // Builder Prompt Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.RecessedWell)
                    .border(1.dp, MechColors.Hairline, RoundedCornerShape(8.dp))
                    .padding(11.dp)
            ) {
                Text(
                    text = dossier.builderPrompt,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.5.sp,
                    lineHeight = 16.sp,
                    color = MechColors.TextSecondary
                )
            }

            // Copy & Export Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.SignalOrange)
                        .mechanicalClick {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(dossier.title, dossier.builderPrompt))
                            onPostToast("Engineering Prompt Copied")
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, tint = Color(0xFF0A0B0D), modifier = Modifier.size(15.dp))
                        Text("COPY PROMPT", style = MaterialTheme.typography.labelLarge, color = Color(0xFF0A0B0D))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MechColors.Plate)
                        .border(1.dp, MechColors.HairlineBright, RoundedCornerShape(8.dp))
                        .mechanicalClick { exportDossierMd(context, dossier) }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Share, null, tint = MechColors.PhosphorMint, modifier = Modifier.size(15.dp))
                        Text("EXPORT .MD", style = MaterialTheme.typography.labelLarge, color = MechColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MechColors.TextMuted,
            modifier = Modifier.width(74.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MechColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun exportDossierMd(context: Context, dossier: DesignDossier) {
    runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "morphic_dossier_${System.currentTimeMillis()}.md")
        file.writeText(dossier.builderPrompt, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            putExtra(Intent.EXTRA_SUBJECT, "Morphic Spec: ${dossier.title}")
            putExtra(Intent.EXTRA_TEXT, dossier.builderPrompt)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Spec Dossier"))
    }
}

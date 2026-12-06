package com.morphic.studio.ui.mockup

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.morphic.studio.data.model.InspectedElement
import com.morphic.studio.data.model.SandboxMode
import com.morphic.studio.ui.MorphicUiState
import com.morphic.studio.ui.components.bouncyClick
import com.morphic.studio.ui.theme.MorphicColors
import org.json.JSONObject

class MorphicWebBridge(
    private val onSelected: (InspectedElement) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onElementSelected(jsonPayload: String) {
        runCatching {
            val obj = JSONObject(jsonPayload)
            val element = InspectedElement(
                morphicId = obj.optString("morphicId", "el-unknown"),
                morphicType = obj.optString("morphicType", "element"),
                morphicLabel = obj.optString("morphicLabel", "Element"),
                outerHtml = obj.optString("outerHtml", ""),
                computedSummary = obj.optString("computedSummary", "")
            )
            mainHandler.post { onSelected(element) }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MockupScreen(
    uiState: MorphicUiState,
    onModeChange: (SandboxMode) -> Unit,
    onRegenerateVariant: () -> Unit,
    onSelectVersion: (Int) -> Unit,
    onElementInspected: (InspectedElement) -> Unit,
    onDismissInspector: () -> Unit,
    onApplyPatch: (String) -> Unit,
    onConsumePatch: () -> Unit,
    onGenerateFirst: () -> Unit
) {
    val activeVersion = uiState.activeVersion
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loadedVersionKey by remember { mutableStateOf<String?>(null) }

    if (activeVersion == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MorphicColors.ElectricIris)
                        .bouncyClick(enabled = !uiState.isGenerating) { onGenerateFirst() }
                        .padding(horizontal = 22.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (uiState.isGenerating) "GENERATING..." else "GENERATE MOCKUP NOW",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "${uiState.primaryDesign.name} • ${uiState.selectedAnimationIds.size} animations armed",
                    style = MaterialTheme.typography.labelMedium,
                    color = MorphicColors.TextSecondary
                )
            }
        }
        return
    }

    // Sync sandbox mode into WebView
    LaunchedEffect(uiState.sandboxMode, webViewRef, loadedVersionKey) {
        webViewRef?.evaluateJavascript(
            "window.__morphicSetMode && window.__morphicSetMode(${JSONObject.quote(uiState.sandboxMode.name)});",
            null
        )
    }

    // Execute live surgical DOM patch without reloading WebView
    LaunchedEffect(uiState.pendingPatch?.patchId, webViewRef) {
        val patch = uiState.pendingPatch ?: return@LaunchedEffect
        val wv = webViewRef ?: return@LaunchedEffect
        val jsCall = buildString {
            append("window.__morphicPatchElement && window.__morphicPatchElement(")
            append(JSONObject.quote(patch.morphicId)).append(",")
            append(JSONObject.quote(patch.patchedHtml)).append(",")
            append(JSONObject.quote(patch.updatedCss)).append(",")
            append(JSONObject.quote(patch.updatedJs))
            append(");")
        }
        wv.evaluateJavascript(jsCall, null)
        onConsumePatch()
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Mode Toggle + Variant Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // INTERACT vs INSPECT & EDIT toggle pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MorphicColors.Surface)
                    .border(
                        1.dp,
                        if (uiState.sandboxMode == SandboxMode.INSPECT_EDIT) MorphicColors.SoftAmber
                        else MorphicColors.HairlineBorder,
                        RoundedCornerShape(999.dp)
                    )
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ModePillItem(
                    label = "INTERACT",
                    icon = Icons.Rounded.TouchApp,
                    selected = uiState.sandboxMode == SandboxMode.INTERACT,
                    activeBg = MorphicColors.MintTeal,
                    activeFg = Color(0xFF071A18),
                    onClick = { onModeChange(SandboxMode.INTERACT) }
                )
                ModePillItem(
                    label = "INSPECT & EDIT",
                    icon = Icons.Rounded.Edit,
                    selected = uiState.sandboxMode == SandboxMode.INSPECT_EDIT,
                    activeBg = MorphicColors.SoftAmber,
                    activeFg = Color(0xFF1F1202),
                    onClick = { onModeChange(SandboxMode.INSPECT_EDIT) }
                )
            }

            // New Variant button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MorphicColors.Surface)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(999.dp))
                    .bouncyClick(enabled = !uiState.isGenerating) { onRegenerateVariant() }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (uiState.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.6.dp,
                        color = MorphicColors.ElectricIris
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New Variant",
                        tint = MorphicColors.ElectricIris,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = "New Variant",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphicColors.TextPrimary
                )
            }
        }

        // 2. Demo Triggers & Version History Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DemoTriggerChip(
                label = "Dialog",
                icon = Icons.Rounded.Layers,
                onClick = {
                    webViewRef?.evaluateJavascript("window.__morphicTrigger && window.__morphicTrigger('dialog');", null)
                }
            )
            DemoTriggerChip(
                label = "Toast",
                icon = Icons.Rounded.Notifications,
                onClick = {
                    webViewRef?.evaluateJavascript("window.__morphicTrigger && window.__morphicTrigger('toast');", null)
                }
            )
            DemoTriggerChip(
                label = "Loading",
                icon = Icons.Rounded.HourglassEmpty,
                onClick = {
                    webViewRef?.evaluateJavascript("window.__morphicTrigger && window.__morphicTrigger('loading');", null)
                }
            )
            DemoTriggerChip(
                label = "Replay Open",
                icon = Icons.Rounded.Replay,
                onClick = {
                    webViewRef?.evaluateJavascript("window.__morphicTrigger && window.__morphicTrigger('replay');", null)
                }
            )

            Spacer(modifier = Modifier.width(4.dp))

            uiState.versions.forEachIndexed { idx, ver ->
                val active = idx == uiState.activeVersionIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) MorphicColors.ElectricIris else MorphicColors.InputWell)
                        .border(
                            1.dp,
                            if (active) MorphicColors.ElectricIris else MorphicColors.HairlineBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .bouncyClick { onSelectVersion(idx) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "v${ver.versionNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color.White else MorphicColors.TextSecondary
                    )
                }
            }
        }

        // 3. Realistic Interactive Mobile Device Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(30.dp))
                .background(Color(0xFF06080C))
                .border(
                    width = if (uiState.sandboxMode == SandboxMode.INSPECT_EDIT) 2.dp else 1.5.dp,
                    color = if (uiState.sandboxMode == SandboxMode.INSPECT_EDIT) MorphicColors.SoftAmber
                    else MorphicColors.HairlineBorder,
                    shape = RoundedCornerShape(30.dp)
                )
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Device top bezel status strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "9:41",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphicColors.TextSecondary
                    )
                    Box(
                        modifier = Modifier
                            .width(66.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF151924))
                    )
                    Text(
                        text = if (uiState.sandboxMode == SandboxMode.INSPECT_EDIT) "INSPECT" else "120Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.sandboxMode == SandboxMode.INSPECT_EDIT) MorphicColors.SoftAmber
                        else MorphicColors.MintTeal
                    )
                }

                // Hardware-accelerated WebView Sandbox
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    val versionKey = "${activeVersion.versionNumber}_${activeVersion.htmlContent.hashCode()}"

                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            WebView(context).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    cacheMode = WebSettings.LOAD_NO_CACHE
                                    builtInZoomControls = false
                                    displayZoomControls = false
                                }
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        view?.evaluateJavascript(
                                            "window.__morphicSetMode && window.__morphicSetMode(${JSONObject.quote(uiState.sandboxMode.name)});",
                                            null
                                        )
                                    }
                                }
                                addJavascriptInterface(
                                    MorphicWebBridge { element -> onElementInspected(element) },
                                    "MorphicBridge"
                                )
                                loadDataWithBaseURL(
                                    "https://morphic.local/",
                                    activeVersion.htmlContent,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                                loadedVersionKey = versionKey
                                webViewRef = this
                            }
                        },
                        update = { wv ->
                            webViewRef = wv
                            if (loadedVersionKey != versionKey) {
                                loadedVersionKey = versionKey
                                wv.loadDataWithBaseURL(
                                    "https://morphic.local/",
                                    activeVersion.htmlContent,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        }
                    )
                }

                // Bottom gesture indicator pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MorphicColors.HairlineBorder)
                    )
                }
            }
        }
    }

    // Tap-to-Edit Element Bottom Sheet
    val selectedElement = uiState.inspectedElement
    if (selectedElement != null) {
        ElementInspectorSheet(
            element = selectedElement,
            isPatching = uiState.isPatching,
            onApplyPatch = onApplyPatch,
            onDismiss = {
                webViewRef?.evaluateJavascript("window.__morphicClearSelection && window.__morphicClearSelection();", null)
                onDismissInspector()
            }
        )
    }
}

@Composable
private fun ModePillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .bouncyClick { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) activeFg else MorphicColors.TextSecondary,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeFg else MorphicColors.TextSecondary
        )
    }
}

@Composable
private fun DemoTriggerChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(MorphicColors.Surface)
            .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(9.dp))
            .bouncyClick { onClick() }
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MorphicColors.MintTeal,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MorphicColors.TextPrimary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ElementInspectorSheet(
    element: InspectedElement,
    isPatching: Boolean,
    onApplyPatch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var instruction by remember { mutableStateOf("") }

    val quickPresets = listOf(
        "Elastic Bounce" to "Make this element bounce with an elastic spring squish on press",
        "Cyan Glow" to "Add a crisp cyan outer neon glow and bright border highlight on press",
        "Slide Up Overshoot" to "Animate sliding up from bottom with a rubber-band spring overshoot",
        "Error Shake" to "Trigger a rapid damped horizontal error shake with rose border",
        "Glass Frost" to "Convert surface into translucent frosted glass with 18px backdrop blur",
        "Iris Gradient" to "Apply Electric Iris to Mint Teal gradient fill with bold typography",
        "Live Pulse" to "Add a smooth continuous breathing pulse animation",
        "Full Pill" to "Make shape a full pill with elastic rebound physics"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MorphicColors.Surface,
        contentColor = MorphicColors.TextPrimary,
        scrimColor = Color.Black.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(MorphicColors.SoftAmber)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = element.morphicType.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF1F1202)
                        )
                    }
                    Text(
                        text = "\"${element.morphicLabel}\"",
                        style = MaterialTheme.typography.titleMedium,
                        color = MorphicColors.TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MorphicColors.InputWell)
                        .bouncyClick { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MorphicColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = "#${element.morphicId} • ${element.computedSummary}",
                style = MaterialTheme.typography.labelSmall,
                color = MorphicColors.TextMuted,
                maxLines = 2
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPresets.forEach { (chipLabel, promptText) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(MorphicColors.InputWell)
                            .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(9.dp))
                            .bouncyClick { instruction = promptText }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chipLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphicColors.SoftAmber
                        )
                    }
                }
            }

            OutlinedTextField(
                value = instruction,
                onValueChange = { instruction = it },
                placeholder = {
                    Text(
                        text = "How should this element look or animate?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorphicColors.TextMuted
                    )
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MorphicColors.InputWell,
                    unfocusedContainerColor = MorphicColors.InputWell,
                    focusedBorderColor = MorphicColors.SoftAmber,
                    unfocusedBorderColor = MorphicColors.HairlineBorder,
                    focusedTextColor = MorphicColors.TextPrimary,
                    unfocusedTextColor = MorphicColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (instruction.isNotBlank()) MorphicColors.SoftAmber
                        else MorphicColors.InputWell
                    )
                    .bouncyClick(enabled = instruction.isNotBlank() && !isPatching) {
                        onApplyPatch(instruction)
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isPatching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF1F1202)
                        )
                        Text(
                            text = "PATCHING ELEMENT LIVE...",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1F1202)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = if (instruction.isNotBlank()) Color(0xFF1F1202) else MorphicColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "APPLY LIVE PATCH",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (instruction.isNotBlank()) Color(0xFF1F1202) else MorphicColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

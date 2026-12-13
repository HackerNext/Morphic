package com.morphic.studio.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.ui.components.tactileClick
import com.morphic.studio.ui.theme.StudioColors

@Composable
fun SettingsOverlay(
    currentApiKey: String,
    currentModel: GeminiModelOption,
    isTestingKey: Boolean,
    keyTestResult: Pair<Boolean, String>?,
    onTestKey: (String, GeminiModelOption) -> Unit,
    onSave: (String, GeminiModelOption) -> Unit,
    onClose: () -> Unit
) {
    var keyText by remember { mutableStateOf(currentApiKey) }
    var model by remember { mutableStateOf(currentModel) }
    var reveal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Canvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Vision Engine", style = MaterialTheme.typography.headlineSmall, color = StudioColors.TextPrimary)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, CircleShape)
                    .tactileClick { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Close", tint = StudioColors.TextPrimary, modifier = Modifier.size(17.dp))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Gemini API Key (Google AI Studio)", style = MaterialTheme.typography.labelMedium, color = StudioColors.TextSecondary)
                Text(
                    text = if (reveal) "Hide" else "Show",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioColors.IceAccent,
                    modifier = Modifier.tactileClick { reveal = !reveal }
                )
            }
            OutlinedTextField(
                value = keyText,
                onValueChange = { keyText = it },
                placeholder = { Text("AIzaSy...", style = MaterialTheme.typography.bodyMedium, color = StudioColors.TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Key, null, tint = StudioColors.TextSecondary, modifier = Modifier.size(17.dp)) },
                visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(11.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioColors.Surface,
                    unfocusedContainerColor = StudioColors.Surface,
                    focusedBorderColor = StudioColors.InkWhite,
                    unfocusedBorderColor = StudioColors.Border,
                    focusedTextColor = StudioColors.TextPrimary,
                    unfocusedTextColor = StudioColors.TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Live Key Verification Pill
        if (keyTestResult != null) {
            val (ok, msg) = keyTestResult
            val col = if (ok) StudioColors.SageAccent else StudioColors.RoseError
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(col.copy(alpha = 0.12f))
                    .border(1.dp, col.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Text(
                    text = if (ok) "✓ $msg" else "✕ $msg",
                    style = MaterialTheme.typography.bodySmall,
                    color = col
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Vision Model", style = MaterialTheme.typography.labelMedium, color = StudioColors.TextSecondary)
            GeminiModelOption.entries.forEach { opt ->
                val selected = model == opt
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) StudioColors.Elevated else StudioColors.Surface)
                        .border(1.dp, if (selected) StudioColors.InkWhite else StudioColors.Border, RoundedCornerShape(10.dp))
                        .tactileClick { model = opt }
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(opt.label, style = MaterialTheme.typography.bodyMedium, color = StudioColors.TextPrimary)
                    if (selected) Icon(Icons.Rounded.Check, null, tint = StudioColors.SageAccent, modifier = Modifier.size(16.dp))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.BorderActive, RoundedCornerShape(11.dp))
                    .tactileClick(enabled = !isTestingKey) { onTestKey(keyText, model) }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isTestingKey) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = StudioColors.InkWhite)
                } else {
                    Text("Test Key", style = MaterialTheme.typography.labelLarge, color = StudioColors.TextPrimary)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(StudioColors.InkWhite)
                    .tactileClick {
                        onSave(keyText, model)
                        onClose()
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Save", style = MaterialTheme.typography.labelLarge, color = StudioColors.InkDark)
            }
        }
    }
}

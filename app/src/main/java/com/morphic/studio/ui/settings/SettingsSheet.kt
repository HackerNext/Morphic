package com.morphic.studio.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.ui.components.mechanicalClick
import com.morphic.studio.ui.theme.MechColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    currentApiKey: String,
    currentModel: GeminiModelOption,
    onSave: (String, GeminiModelOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var keyText by remember { mutableStateOf(currentApiKey) }
    var model by remember { mutableStateOf(currentModel) }
    var reveal by remember { mutableStateOf(false) }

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
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SYSTEM // ENGINE CONFIG", style = MaterialTheme.typography.labelSmall, color = MechColors.SignalOrange)
                    Text("VISION SPEC DECONSTRUCTOR", style = MaterialTheme.typography.titleMedium, color = MechColors.TextPrimary)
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
                    Icon(Icons.Rounded.Close, "Close", tint = MechColors.TextSecondary, modifier = Modifier.size(16.dp))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("GEMINI API KEY (AES-256 ENCRYPTED)", style = MaterialTheme.typography.labelSmall, color = MechColors.TextSecondary)
                    Text(
                        text = if (reveal) "HIDE" else "SHOW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MechColors.PhosphorMint,
                        modifier = Modifier.mechanicalClick { reveal = !reveal }
                    )
                }
                OutlinedTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    placeholder = { Text("AIzaSy... (optional for AI Vision)", style = MaterialTheme.typography.bodySmall, color = MechColors.TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Key, null, tint = MechColors.SignalOrange, modifier = Modifier.size(17.dp)) },
                    visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MechColors.RecessedWell,
                        unfocusedContainerColor = MechColors.RecessedWell,
                        focusedBorderColor = MechColors.SignalOrange,
                        unfocusedBorderColor = MechColors.HairlineBright,
                        focusedTextColor = MechColors.TextPrimary,
                        unfocusedTextColor = MechColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("VISION MODEL", style = MaterialTheme.typography.labelSmall, color = MechColors.TextSecondary)
                GeminiModelOption.entries.forEach { opt ->
                    val selected = model == opt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) MechColors.Plate else MechColors.RecessedWell)
                            .border(
                                1.dp,
                                if (selected) MechColors.SignalOrange else MechColors.Hairline,
                                RoundedCornerShape(8.dp)
                            )
                            .mechanicalClick { model = opt }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MechColors.TextPrimary else MechColors.TextSecondary
                        )
                        if (selected) {
                            Icon(Icons.Rounded.Check, null, tint = MechColors.PhosphorMint, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MechColors.SignalOrange)
                    .mechanicalClick {
                        onSave(keyText, model)
                        onDismiss()
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("SAVE CONFIGURATION", style = MaterialTheme.typography.labelLarge, color = Color(0xFF0A0B0D))
            }
        }
    }
}

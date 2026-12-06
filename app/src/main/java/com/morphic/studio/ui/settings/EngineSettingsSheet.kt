package com.morphic.studio.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.morphic.studio.data.model.EngineMode
import com.morphic.studio.data.model.GeminiModelOption
import com.morphic.studio.ui.components.bouncyClick
import com.morphic.studio.ui.theme.MorphicColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngineSettingsSheet(
    currentApiKey: String,
    currentModel: GeminiModelOption,
    currentEngineMode: EngineMode,
    onSave: (String, GeminiModelOption, EngineMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var apiKey by remember { mutableStateOf(currentApiKey) }
    var selectedModel by remember { mutableStateOf(currentModel) }
    var engineMode by remember { mutableStateOf(currentEngineMode) }
    var revealKey by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MorphicColors.Surface,
        contentColor = MorphicColors.TextPrimary,
        scrimColor = Color.Black.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ENGINE & API CONFIG",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphicColors.TextPrimary
                )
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

            // Engine Mode Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MorphicColors.InputWell)
                    .border(1.dp, MorphicColors.HairlineBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EngineMode.entries.forEach { mode ->
                    val active = engineMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) MorphicColors.ElectricIris else Color.Transparent)
                            .bouncyClick { engineMode = mode }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else MorphicColors.TextSecondary
                        )
                    }
                }
            }

            // Gemini API Key field (EncryptedSharedPreferences)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GOOGLE GEMINI API KEY (AES-256 ENCRYPTED)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphicColors.TextSecondary
                    )
                    Text(
                        text = if (revealKey) "HIDE" else "SHOW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphicColors.MintTeal,
                        modifier = Modifier.bouncyClick { revealKey = !revealKey }
                    )
                }
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        if (it.isNotBlank()) engineMode = EngineMode.GEMINI_API
                    },
                    placeholder = {
                        Text(
                            text = "AIzaSy...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MorphicColors.TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = MorphicColors.ElectricIris,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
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
            }

            // Model Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "GEMINI MODEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphicColors.TextSecondary
                )
                GeminiModelOption.entries.forEach { opt ->
                    val selected = selectedModel == opt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MorphicColors.ElectricIris.copy(alpha = 0.16f)
                                else MorphicColors.InputWell
                            )
                            .border(
                                1.dp,
                                if (selected) MorphicColors.ElectricIris else MorphicColors.HairlineBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .bouncyClick { selectedModel = opt }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MorphicColors.TextPrimary else MorphicColors.TextSecondary
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MorphicColors.MintTeal,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(MorphicColors.ElectricIris)
                    .bouncyClick {
                        onSave(apiKey, selectedModel, engineMode)
                        onDismiss()
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SAVE ENGINE CONFIG",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}

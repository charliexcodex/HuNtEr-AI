package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.NeonBlue
import com.example.viewmodel.HunterUiState

@Composable
fun SettingsScreen(
    uiState: HunterUiState,
    onSaveApiKey: (String) -> Unit,
    onSaveModelName: (String) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onToggleConfirm: (Boolean) -> Unit
) {
    var apiKeyInput by remember(uiState.apiKey) { mutableStateOf(uiState.apiKey) }
    var selectedModel by remember(uiState.modelName) { mutableStateOf(uiState.modelName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "HUNTER SETTINGS",
            style = MaterialTheme.typography.titleLarge,
            color = NeonBlue,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        // AI Brain Settings
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Gemini AI Brain",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = { Text("API Key (Optional / Secrets)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onSaveApiKey(apiKeyInput) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save Key")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Model Selection",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                val models = listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-1.5-pro")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    models.forEach { model ->
                        FilterChip(
                            selected = selectedModel == model,
                            onClick = {
                                selectedModel = model
                                onSaveModelName(model)
                            },
                            label = { Text(model.substringAfter("-")) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Voice & Automation Settings
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Voice & Security",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Voice Speech Output", color = MaterialTheme.colorScheme.onSurface)
                    Switch(
                        checked = uiState.voiceEnabled,
                        onCheckedChange = onToggleVoice
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Confirm High-Risk Actions", color = MaterialTheme.colorScheme.onSurface)
                    Switch(
                        checked = uiState.confirmHighRisk,
                        onCheckedChange = onToggleConfirm
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // App Info
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About Hunter AI",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Version 1.0.0\nYour Phone. Your Command. Your AI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

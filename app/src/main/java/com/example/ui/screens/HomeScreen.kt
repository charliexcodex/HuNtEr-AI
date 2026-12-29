package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.AiOrbView
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonViolet
import com.example.viewmodel.HunterUiState

@Composable
fun HomeScreen(
    uiState: HunterUiState,
    onPromptSubmit: (String) -> Unit,
    onStartListening: () -> Unit,
    onNavigateChat: () -> Unit,
    onNavigateActions: () -> Unit,
    onNavigateCode: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CyberBlack, Color(0xFF0F172A), CyberBlack)
                )
            )
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Title & Tagline
        Text(
            text = "HUNTER AI",
            style = MaterialTheme.typography.headlineLarge,
            color = NeonBlue,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        Text(
            text = "YOUR PHONE. YOUR COMMAND. YOUR AI.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Futuristic AI Orb
        AiOrbView(
            isListening = uiState.isListening,
            isThinking = uiState.isThinking
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Status Card
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Status: ${uiState.lastActionStatus}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Model: ${uiState.modelName} | Apps: ${uiState.installedAppsCount} indexed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Command Suggestions
        val suggestions = listOf(
            "Open YouTube",
            "Call Mom",
            "Open WhatsApp",
            "Open Wi-Fi Settings",
            "Generate Kotlin Code"
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(suggestions) { suggestion ->
                Button(
                    onClick = { onPromptSubmit(suggestion) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = suggestion, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Bar & Mic
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Ask Hunter anything...") },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium,
                singleLine = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        onPromptSubmit(textInput)
                        textInput = ""
                    }
                },
                modifier = Modifier
                    .size(56.dp)
                    .background(NeonBlue, MaterialTheme.shapes.medium)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = CyberBlack)
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onStartListening,
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        brush = Brush.linearGradient(listOf(NeonBlue, NeonViolet)),
                        shape = MaterialTheme.shapes.medium
                    )
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Assistant", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onNavigateActions, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Apps, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Actions")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = onNavigateChat, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Phone, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Chat")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = onNavigateCode, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Code, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Code")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

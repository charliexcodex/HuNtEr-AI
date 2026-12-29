package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.NeonBlue
import com.example.viewmodel.ChatMessage
import com.example.viewmodel.HunterUiState
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    uiState: HunterUiState,
    onPromptSubmit: (String) -> Unit,
    onStartListening: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.chatMessages.size) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp)
    ) {
        Text(
            text = "HUNTER AI BRAIN",
            style = MaterialTheme.typography.titleLarge,
            color = NeonBlue,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.chatMessages) { msg ->
                val isUser = msg.sender == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    GlassCard(
                        modifier = Modifier.widthIn(max = 300.dp),
                        backgroundColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isUser) "You" else "Hunter AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUser) NeonBlue else MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (uiState.isThinking) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        GlassCard {
                            Text(
                                text = "Hunter is thinking...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonBlue,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Command Hunter...") },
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
                    .background(MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.medium)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice", tint = Color.White)
            }
        }
    }
}

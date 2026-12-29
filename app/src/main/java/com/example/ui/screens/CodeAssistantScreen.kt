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

@Composable
fun CodeAssistantScreen(
    onPromptSubmit: (String) -> Unit
) {
    var codePrompt by remember { mutableStateOf("") }
    var generatedCodeResult by remember { mutableStateOf("// Generated code will appear here...") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "HUNTER CODING ASSISTANT",
            style = MaterialTheme.typography.titleLarge,
            color = NeonBlue,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Request Code or Debugging",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = codePrompt,
                    onValueChange = { codePrompt = it },
                    placeholder = { Text("e.g. Write a Kotlin Jetpack Compose LazyColumn...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (codePrompt.isNotBlank()) {
                            generatedCodeResult = "// Generating code for: $codePrompt\n\n@Composable\nfun GeneratedSample() {\n    Text(\"Hello from Hunter AI Code Assistant!\")\n}"
                            onPromptSubmit("Generate code: $codePrompt")
                        }
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Generate Code")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Code Preview",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = generatedCodeResult,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

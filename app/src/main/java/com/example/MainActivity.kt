package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.HunterAiTheme
import com.example.viewmodel.HunterViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestPermissionsIfNeeded()

        setContent {
            HunterAiTheme {
                val viewModel: HunterViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()
                var currentTab by remember { mutableIntStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                icon = { Icon(Icons.Default.Chat, contentDescription = "Chat") },
                                label = { Text("Chat") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                icon = { Icon(Icons.Default.Apps, contentDescription = "Actions") },
                                label = { Text("Actions") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 3,
                                onClick = { currentTab = 3 },
                                icon = { Icon(Icons.Default.Code, contentDescription = "Code") },
                                label = { Text("Code") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 4,
                                onClick = { currentTab = 4 },
                                icon = { Icon(Icons.Default.Memory, contentDescription = "Memory") },
                                label = { Text("Memory") }
                            )
                            NavigationBarItem(
                                selected = currentTab == 5,
                                onClick = { currentTab = 5 },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                label = { Text("Settings") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            0 -> HomeScreen(
                                uiState = uiState,
                                onPromptSubmit = { viewModel.processUserPrompt(it) },
                                onStartListening = { viewModel.startListening() },
                                onNavigateChat = { currentTab = 1 },
                                onNavigateActions = { currentTab = 2 },
                                onNavigateCode = { currentTab = 3 }
                            )
                            1 -> ChatScreen(
                                uiState = uiState,
                                onPromptSubmit = { viewModel.processUserPrompt(it) },
                                onStartListening = { viewModel.startListening() }
                            )
                            2 -> ActionsScreen(
                                onPromptSubmit = { viewModel.processUserPrompt(it) }
                            )
                            3 -> CodeAssistantScreen(
                                onPromptSubmit = { viewModel.processUserPrompt(it) }
                            )
                            4 -> MemoryScreen(
                                uiState = uiState,
                                onClearMemories = { viewModel.clearMemories() }
                            )
                            5 -> SettingsScreen(
                                uiState = uiState,
                                onSaveApiKey = { viewModel.saveApiKey(it) },
                                onSaveModelName = { viewModel.saveModelName(it) },
                                onToggleVoice = { viewModel.toggleVoice(it) },
                                onToggleConfirm = { viewModel.toggleConfirm(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestPermissionsIfNeeded() {
        val permissions = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.SEND_SMS
        )
        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) {
            requestPermissionLauncher.launch(needed.toTypedArray())
        }
    }
}

package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.HunterAiBrain
import com.example.data.local.HunterDatabase
import com.example.data.local.MemoryEntity
import com.example.data.preferences.PreferencesManager
import com.example.phone.AppManager
import com.example.phone.PhoneControlManager
import com.example.phone.SystemControlManager
import com.example.voice.VoiceAssistantManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val sender: String, // "user" or "hunter"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class HunterUiState(
    val isListening: Boolean = false,
    val isThinking: Boolean = false,
    val currentPrompt: String = "",
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(sender = "hunter", text = "Namaste! I am HUNTER AI. Your phone. Your command. Your AI. How can I help you today?")
    ),
    val apiKey: String = "",
    val modelName: String = "gemini-2.5-flash",
    val voiceEnabled: Boolean = true,
    val confirmHighRisk: Boolean = true,
    val memories: List<MemoryEntity> = emptyList(),
    val installedAppsCount: Int = 0,
    val lastActionStatus: String = "Ready"
)

class HunterViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsManager = PreferencesManager(application)
    private val memoryDao = HunterDatabase.getDatabase(application).memoryDao()
    private val appManager = AppManager(application)
    private val phoneManager = PhoneControlManager(application)
    private val systemManager = SystemControlManager(application)

    private val _uiState = MutableStateFlow(HunterUiState())
    val uiState: StateFlow<HunterUiState> = _uiState.asStateFlow()

    private var aiBrain = HunterAiBrain()
    private var voiceManager: VoiceAssistantManager? = null

    init {
        loadPreferences()
        loadMemories()
        loadInstalledAppsCount()
        initVoice()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            val key = prefsManager.apiKeyFlow.first()
            val model = prefsManager.modelNameFlow.first()
            val voice = prefsManager.voiceEnabledFlow.first()
            val confirm = prefsManager.confirmHighRiskFlow.first()
            aiBrain = HunterAiBrain(model)
            _uiState.update {
                it.copy(
                    apiKey = key,
                    modelName = model,
                    voiceEnabled = voice,
                    confirmHighRisk = confirm
                )
            }
        }
    }

    private fun loadMemories() {
        viewModelScope.launch {
            memoryDao.getAllMemories().collect { mems ->
                _uiState.update { it.copy(memories = mems) }
            }
        }
    }

    private fun loadInstalledAppsCount() {
        viewModelScope.launch {
            try {
                val count = appManager.getInstalledApps().size
                _uiState.update { it.copy(installedAppsCount = count) }
            } catch (e: Exception) {}
        }
    }

    private fun initVoice() {
        val app = getApplication<Application>()
        voiceManager = VoiceAssistantManager(
            context = app,
            onResult = { spokenText ->
                processUserPrompt(spokenText)
                stopListening()
            },
            onError = { err ->
                _uiState.update { it.copy(isListening = false, lastActionStatus = err) }
            }
        )
    }

    fun startListening() {
        _uiState.update { it.copy(isListening = true, lastActionStatus = "Listening...") }
        voiceManager?.startListening()
    }

    fun stopListening() {
        _uiState.update { it.copy(isListening = false) }
        voiceManager?.stopListening()
    }

    fun updatePrompt(prompt: String) {
        _uiState.update { it.copy(currentPrompt = prompt) }
    }

    fun processUserPrompt(promptText: String) {
        if (promptText.isBlank()) return
        val userMsg = ChatMessage(sender = "user", text = promptText)
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                currentPrompt = "",
                isThinking = true,
                lastActionStatus = "Thinking..."
            )
        }

        viewModelScope.launch {
            // Check for direct local control commands
            val lower = promptText.lowercase()
            var responseText = ""

            when {
                lower.startsWith("open ") -> {
                    val appName = promptText.removePrefix("open ").trim()
                    val success = appManager.launchAppByName(appName)
                    responseText = if (success) "Opening $appName..." else "Could not find or open app: $appName"
                }
                lower.startsWith("call ") -> {
                    val contactName = promptText.removePrefix("call ").trim()
                    val contacts = phoneManager.searchContacts(contactName)
                    if (contacts.isNotEmpty()) {
                        val number = contacts[0].phoneNumber
                        val success = phoneManager.makeCall(number)
                        responseText = if (success) "Calling ${contacts[0].name} ($number)..." else "Failed to initiate call."
                    } else {
                        responseText = "Contact not found: $contactName"
                    }
                }
                lower.startsWith("whatsapp ") -> {
                    val rest = promptText.removePrefix("whatsapp ").trim()
                    responseText = "Opening WhatsApp for $rest..."
                    phoneManager.openWhatsApp("", rest)
                }
                lower.contains("wifi") || lower.contains("bluetooth") || lower.contains("settings") -> {
                    val settingType = when {
                        lower.contains("wifi") -> "wifi"
                        lower.contains("bluetooth") -> "bluetooth"
                        lower.contains("sound") -> "sound"
                        else -> "settings"
                    }
                    systemManager.openSettingsAction(settingType)
                    responseText = "Opening $settingType settings..."
                }
                else -> {
                    // Use Gemini AI Brain
                    responseText = aiBrain.generateResponse(promptText, _uiState.value.apiKey)
                }
            }

            val hunterMsg = ChatMessage(sender = "hunter", text = responseText)
            _uiState.update {
                it.copy(
                    chatMessages = it.chatMessages + hunterMsg,
                    isThinking = false,
                    lastActionStatus = "Ready"
                )
            }

            if (_uiState.value.voiceEnabled) {
                voiceManager?.speak(responseText)
            }

            // Save conversation to memory
            memoryDao.insertMemory(
                MemoryEntity(type = "chat", title = promptText.take(30), content = responseText)
            )
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            prefsManager.saveApiKey(key)
            _uiState.update { it.copy(apiKey = key) }
        }
    }

    fun saveModelName(model: String) {
        viewModelScope.launch {
            prefsManager.saveModelName(model)
            aiBrain = HunterAiBrain(model)
            _uiState.update { it.copy(modelName = model) }
        }
    }

    fun toggleVoice(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setVoiceEnabled(enabled)
            _uiState.update { it.copy(voiceEnabled = enabled) }
        }
    }

    fun toggleConfirm(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setConfirmHighRisk(enabled)
            _uiState.update { it.copy(confirmHighRisk = enabled) }
        }
    }

    fun clearMemories() {
        viewModelScope.launch {
            memoryDao.clearAllMemories()
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager?.shutdown()
    }
}

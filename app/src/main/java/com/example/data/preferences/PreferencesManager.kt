package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hunter_prefs")

class PreferencesManager(private val context: Context) {
    companion object {
        val API_KEY = stringPreferencesKey("api_key")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val CONFIRM_HIGH_RISK = booleanPreferencesKey("confirm_high_risk")
        val WAKE_WORD_ENABLED = booleanPreferencesKey("wake_word_enabled")
    }

    val apiKeyFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[API_KEY] ?: ""
    }

    val modelNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[MODEL_NAME] ?: "gemini-2.5-flash"
    }

    val voiceEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[VOICE_ENABLED] ?: true
    }

    val confirmHighRiskFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[CONFIRM_HIGH_RISK] ?: true
    }

    val wakeWordEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[WAKE_WORD_ENABLED] ?: false
    }

    suspend fun saveApiKey(key: String) {
        context.dataStore.edit { prefs -> prefs[API_KEY] = key }
    }

    suspend fun saveModelName(model: String) {
        context.dataStore.edit { prefs -> prefs[MODEL_NAME] = model }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[VOICE_ENABLED] = enabled }
    }

    suspend fun setConfirmHighRisk(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[CONFIRM_HIGH_RISK] = enabled }
    }

    suspend fun setWakeWordEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[WAKE_WORD_ENABLED] = enabled }
    }
}

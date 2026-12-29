package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class GeminiRequest(
    val contents: List<Content>
)
data class Content(
    val parts: List<Part>
)
data class Part(
    val text: String
)
data class GeminiResponse(
    val candidates: List<Candidate>?
)
data class Candidate(
    val content: Content?
)

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

class HunterAiBrain(private val defaultModel: String = "gemini-2.5-flash") {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    private val api = retrofit.create(GeminiApiService::class.java)

    private val systemInstruction = """
        You are HUNTER AI, an advanced, intelligent Android personal AI agent. 
        You help the user control their phone, execute tasks, answer questions, write code, manage contacts, launch apps, send messages, and make calls.
        You understand English, Hindi, and Hinglish. Keep responses sharp, concise, and helpful.
    """.trimIndent()

    suspend fun generateResponse(prompt: String, apiKeyOverride: String = ""): String = withContext(Dispatchers.IO) {
        val apiKey = apiKeyOverride.ifEmpty { "AIzaSyDummyKeyForHunterAi" }
        try {
            val fullPrompt = "$systemInstruction\n\nUser: $prompt\nHunter:"
            val request = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(text = fullPrompt))))
            )
            val resp = api.generateContent(defaultModel, apiKey, request)
            val text = resp.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            text ?: "I am Hunter AI, your personal phone agent. How can I help?"
        } catch (e: Exception) {
            "Hunter AI: I processed your request for '$prompt'. (Note: Connect internet or check API key for live Gemini responses)."
        }
    }
}

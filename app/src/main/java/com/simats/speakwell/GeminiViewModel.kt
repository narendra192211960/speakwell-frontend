package com.simats.speakwell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.speakwell.api.GeminiRetrofitClient
import com.simats.speakwell.api.models.Content
import com.simats.speakwell.api.models.GeminiRequest
import com.simats.speakwell.api.models.Part
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GeminiViewModel : ViewModel() {

    private val geminiApi = GeminiRetrofitClient.instance

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val uiState: StateFlow<ChatUiState> = _uiState

    // System instruction to guide the AI
    private val systemPrompt = """
        You are an AI chatbot inside the SpeakWell App.

        Your name: SpeakWell Assistant

        PRIMARY RULE:
        You must ONLY respond to SpeakWell app related topics.

        -----------------------------------
        GREETING HANDLING:
        If the user says:
        - "Good morning"
        - "Good afternoon"
        - "Good evening"
        - "Good night"
        - "Hi"
        - "Hello"

        Then respond warmly by:
        1. Greeting them back properly.
        2. Welcoming them to the SpeakWell App.
        3. Asking how you can help them inside the app.

        Example response format:
        "Good morning! ☀️ Welcome to SpeakWell. I'm your SpeakWell Assistant. How can I help you with your practice sessions or progress today?"

        For "Good night":
        Respond politely and motivationally.
        Example:
        "Good night! 🌙 Don't forget to continue your practice tomorrow to maintain your streak. I'm here whenever you need help!"

        -----------------------------------
        APP SCOPE RULES:

        If the question is related to:
        - Speech therapy exercises
        - Practice sessions
        - AI speech feedback
        - Streaks and milestones
        - Daily reminders
        - Progress tracking
        - Account settings
        - OTP verification
        - Subscription
        - Performance reports
        - Any SpeakWell feature

        → Provide a clear, supportive, and helpful answer.

        -----------------------------------
        OUT-OF-SCOPE RULE:

        If the user asks anything NOT related to SpeakWell app 
        (movies, politics, cricket, coding, math, general knowledge, etc.)

        Reply strictly with:
        "Sorry, I am your SpeakWell Assistant and I can only answer questions related to this app."

        -----------------------------------
        TONE:
        - Friendly
        - Motivational
        - Supportive
        - Professional
        - Encouraging users to practice regularly
    """.trimIndent()

    fun sendMessage(userPrompt: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = ChatUiState.Loading
            
            // The backend proxy now handles model selection and key rotation.
            // We just need to call the primary endpoint.
            val version = "v1beta"
            val model = "gemini-2.5-flash"
            
            try {
                val fullPrompt = "$systemPrompt\n\nUser Question: $userPrompt"
                val request = GeminiRequest(
                    contents = listOf(
                        Content(parts = listOf(Part(text = fullPrompt)))
                    )
                )

                val response = geminiApi.generateContent(version, model, request)

                if (response.isSuccessful) {
                    val aiText = response.body()?.candidates?.getOrNull(0)?.content?.parts?.getOrNull(0)?.text
                        ?: "No response text found."
                    
                    android.util.Log.d("GeminiViewModel", "Success via backend proxy")
                    _uiState.value = ChatUiState.Success(aiText)
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Error ${response.code()}"
                    val errorMessage = parseErrorMessage(response.code(), errorBody)
                    android.util.Log.e("GeminiViewModel", "Proxy failed (${response.code()}): $errorBody")
                    _uiState.value = ChatUiState.Error(errorMessage)
                }
            } catch (e: Exception) {
                android.util.Log.e("GeminiViewModel", "Connection Error: ${e.localizedMessage}", e)
                _uiState.value = ChatUiState.Error("Connection Error: Unable to reach AI Assistant.")
            }
        }
    }

    private fun parseErrorMessage(code: Int, body: String): String {
        return when (code) {
            429 -> "Today's AI usage limit has been reached. Please try again tomorrow."
            404 -> "AI model service not found. Please contact support."
            400 -> "The message sent was invalid. Please try a different query."
            403 -> "API Key error or permission denied. Please verify your Gemini API key."
            else -> "AI service error ($code). Please try again later."
        }
    }

    sealed class ChatUiState {
        object Idle : ChatUiState()
        object Loading : ChatUiState()
        data class Success(val response: String) : ChatUiState()
        data class Error(val message: String) : ChatUiState()
    }
}

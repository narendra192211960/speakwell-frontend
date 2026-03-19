package com.simats.speakwell

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatBotActivity : AppCompatActivity() {

    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()
    private val viewModel: GeminiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_bot)

        rvChat = findViewById(R.id.rvChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        val llBack: LinearLayout = findViewById(R.id.llBack)

        chatAdapter = ChatAdapter(messages)
        rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvChat.adapter = chatAdapter

        // Scroll to bottom when keyboard appears
        rvChat.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom) {
                rvChat.post {
                    if (messages.isNotEmpty()) {
                        rvChat.scrollToPosition(messages.size - 1)
                    }
                }
            }
        }

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                val sharedPrefs = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
                val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                val currentDate = dateFormat.format(java.util.Date())
                val usageKey = "ai_usage_$currentDate"
                val currentUsage = sharedPrefs.getInt(usageKey, 0)

                if (currentUsage >= 20) {
                    messages.add(ChatMessage(text, true))
                    chatAdapter.notifyItemInserted(messages.size - 1)
                    rvChat.scrollToPosition(messages.size - 1)
                    addAIResponse("Today's AI usage limit has been reached. Please try again tomorrow.")
                } else {
                    sharedPrefs.edit().putInt(usageKey, currentUsage + 1).apply()
                    sendMessage(text)
                }
                etMessage.text.clear()
            }
        }

        llBack.setOnClickListener {
            finish()
        }

        // Observe Gemini AI state
        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                when (state) {
                    is GeminiViewModel.ChatUiState.Loading -> {
                        // Optionally show a "typing..." indicator item
                    }
                    is GeminiViewModel.ChatUiState.Success -> {
                        addAIResponse(state.response)
                    }
                    is GeminiViewModel.ChatUiState.Error -> {
                        addAIResponse("Error: ${state.message}")
                    }
                    else -> {}
                }
            }
        }

        // Add initial greeting from AI (static for first launch)
        if (messages.isEmpty()) {
            addAIResponse("Hello! I'm your SpeakWell assistant. How can I help you with your training today?")
        }
    }

    private fun sendMessage(text: String) {
        messages.add(ChatMessage(text, true))
        chatAdapter.notifyItemInserted(messages.size - 1)
        rvChat.scrollToPosition(messages.size - 1)

        // Use Gemini AI instead of mock logic
        viewModel.sendMessage(text)
    }

    private fun addAIResponse(text: String) {
        messages.add(ChatMessage(text, false))
        chatAdapter.notifyItemInserted(messages.size - 1)
        rvChat.scrollToPosition(messages.size - 1)
    }
}

package com.simats.speakwell.api.models

data class PracticeAttemptRequest(
    val user_id: Int,
    val session_id: String,
    val exercise_name: String,
    val expected_sentence: String,
    val recognized_text: String,
    val accuracy: Int,
    val feedback: String,
    val date_time: String
)

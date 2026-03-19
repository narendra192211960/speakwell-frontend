package com.simats.speakwell.api.models

data class PracticeAttemptResponse(
    val status: String,
    val message: String,
    val overall_progress: Int? = null,
    val current_streak: Int? = null
)

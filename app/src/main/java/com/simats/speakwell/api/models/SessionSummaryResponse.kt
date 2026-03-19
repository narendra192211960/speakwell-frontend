package com.simats.speakwell.api.models

data class SessionSummaryResponse(
    val status: String,
    val avg_accuracy: Double,
    val words_practiced: Int,
    val message: String? = null
)

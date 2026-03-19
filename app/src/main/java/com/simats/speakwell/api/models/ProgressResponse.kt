package com.simats.speakwell.api.models

data class ProgressResponse(
    val status: String?,
    val progress_percentage: Int?,
    val completed_sessions: Int?,
    val total_words_practiced: Int?,
    val overall_accuracy: Int?,
    val days_active: Int?,
    val daily_accuracy: List<DailyAccuracy>?,
    val current_streak: Int?
)

data class DailyAccuracy(
    val date: String?,
    val day_name: String?,
    val accuracy: Int?
)

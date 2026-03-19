package com.simats.speakwell.api.models

import com.google.gson.annotations.SerializedName

data class AchievementResponse(
    @SerializedName("status") val status: String,
    @SerializedName("achievements") val achievements: AchievementData?
)

data class AchievementData(
    @SerializedName("first_session_date") val firstSessionDate: String?,
    @SerializedName("current_streak") val currentStreak: Int,
    @SerializedName("max_accuracy") val maxAccuracy: Int,
    @SerializedName("total_words") val totalWords: Int,
    @SerializedName("total_sessions") val totalSessions: Int,
    @SerializedName("has_perfect_score") val hasPerfectScore: Boolean
)

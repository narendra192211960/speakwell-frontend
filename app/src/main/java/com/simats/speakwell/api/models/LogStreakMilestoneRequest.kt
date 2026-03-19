package com.simats.speakwell.api.models

data class LogStreakMilestoneRequest(
    val user_id: Int,
    val streak_count: Int
)

data class LogStreakMilestoneResponse(
    val status: String,
    val message: String
)

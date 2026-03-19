package com.simats.speakwell.api.models

data class ScheduleResponse(
    val status: String,
    val message: String,
    val schedules: List<ScheduledSession>? = null
)

data class ScheduledSession(
    val id: Int,
    val date: String,
    val time: String,
    val created_at: String? = null
)

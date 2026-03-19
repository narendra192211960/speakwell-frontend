package com.simats.speakwell.api.models

data class ScheduleRequest(
    val user_id: Int,
    val scheduled_date: String,
    val scheduled_time: String
)

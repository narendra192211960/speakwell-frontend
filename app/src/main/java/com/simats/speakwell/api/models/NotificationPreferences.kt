package com.simats.speakwell.api.models

import com.google.gson.annotations.SerializedName

data class NotificationPreferences(
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("daily_practice_reminder") val dailyPracticeReminder: Boolean = false,
    @SerializedName("streak_milestone") val streakMilestone: Boolean = false,
    @SerializedName("weekly_progress") val weeklyProgress: Boolean = false
)

data class NotificationPreferencesResponse(
    @SerializedName("status") val status: String,
    @SerializedName("preferences") val preferences: NotificationPreferences?
)

data class UpdateNotificationPreferencesRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("daily_practice_reminder") val dailyPracticeReminder: Boolean? = null,
    @SerializedName("streak_milestone") val streakMilestone: Boolean? = null,
    @SerializedName("weekly_progress") val weeklyProgress: Boolean? = null
)

data class UpdateNotificationPreferencesResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String
)

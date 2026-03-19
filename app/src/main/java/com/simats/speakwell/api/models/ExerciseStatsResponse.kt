package com.simats.speakwell.api.models

data class ExerciseStatsResponse(
    val status: String,
    val exercise_stats: Map<String, ExerciseStat>
)

data class ExerciseStat(
    val avg_accuracy: Int,
    val words_practiced: Int
)

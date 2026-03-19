package com.simats.speakwell.api.models

data class ExerciseContentResponse(
    val status: String,
    val exercises: Map<String, List<String>>
)

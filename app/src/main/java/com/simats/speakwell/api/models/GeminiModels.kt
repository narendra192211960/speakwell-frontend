package com.simats.speakwell.api.models

import com.google.gson.annotations.SerializedName

/**
 * Data classes for Gemini API interaction.
 * Ref: https://ai.google.dev/api/rest/v1beta/models/generateContent
 */

data class GeminiRequest(
    @SerializedName("contents") val contents: List<Content>
)

data class GeminiResponse(
    @SerializedName("candidates") val candidates: List<Candidate>? = null,
    @SerializedName("promptFeedback") val promptFeedback: PromptFeedback? = null
)

data class Candidate(
    @SerializedName("content") val content: Content? = null,
    @SerializedName("finishReason") val finishReason: String? = null,
    @SerializedName("index") val index: Int? = null,
    @SerializedName("safetyRatings") val safetyRatings: List<SafetyRating>? = null
)

data class Content(
    @SerializedName("parts") val parts: List<Part>,
    @SerializedName("role") val role: String? = null
)

data class Part(
    @SerializedName("text") val text: String? = null
)

data class PromptFeedback(
    @SerializedName("safetyRatings") val safetyRatings: List<SafetyRating>? = null
)

data class SafetyRating(
    @SerializedName("category") val category: String,
    @SerializedName("probability") val probability: String
)

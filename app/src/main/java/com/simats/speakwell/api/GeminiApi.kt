package com.simats.speakwell.api

import com.simats.speakwell.api.models.GeminiRequest
import com.simats.speakwell.api.models.GeminiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for Google's Gemini AI API.
 */
interface GeminiApi {
    
    /**
     * Generates a response from the specified Gemini model.
     * @param model Model name (e.g., "gemini-2.5-flash")
     * @param apiKey API key for authentication
     * @param request Request body containing the prompt
     */
    @POST("{version}/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("version") version: String,
        @Path("model") model: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}

package com.simats.speakwell.api.models

data class RemoveProfilePictureRequest(
    val user_id: Int
)

data class RemoveProfilePictureResponse(
    val status: String,
    val message: String? = null
)

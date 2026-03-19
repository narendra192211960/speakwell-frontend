package com.simats.speakwell.api.models

data class UploadProfilePictureResponse(
    val status: String,
    val message: String? = null,
    val profile_picture_url: String? = null
)

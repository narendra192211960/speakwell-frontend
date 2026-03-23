package com.simats.speakwell.api.models

data class GetProfileResponse(
    val status: String,
    val message: String? = null,
    val user: ProfileUser? = null
)

data class ProfileUser(
    val id: Int,
    val name: String,
    val email: String,
    val phone_number: String?,
    val age: String?,
    val profile_picture: String? = null
)

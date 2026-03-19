package com.simats.speakwell.api.models

data class LoginResponse(
    val status: String,
    val message: String,
    val user: UserData? = null
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val age: String,
    val profile_picture: String? = null
)

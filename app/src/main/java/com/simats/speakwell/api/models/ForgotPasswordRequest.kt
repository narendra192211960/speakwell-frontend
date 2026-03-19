package com.simats.speakwell.api.models

data class ForgotPasswordRequest(
    val email: String,
    val newPassword: String
)

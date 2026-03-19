package com.simats.speakwell.api.models

data class ChangePasswordRequest(
    val user_id: Int,
    val old_password: String,
    val new_password: String
)

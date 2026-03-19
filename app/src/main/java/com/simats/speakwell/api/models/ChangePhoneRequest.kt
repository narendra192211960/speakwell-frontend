package com.simats.speakwell.api.models

data class ChangePhoneRequest(
    val user_id: Int,
    val new_phone: String
)

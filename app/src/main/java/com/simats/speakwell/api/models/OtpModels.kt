package com.simats.speakwell.api.models

data class SendOtpRequest(
    val email: String,
    val purpose: String = "signup"
)

data class SendOtpResponse(
    val status: String,
    val message: String
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)

data class VerifyOtpResponse(
    val status: String,
    val message: String
)

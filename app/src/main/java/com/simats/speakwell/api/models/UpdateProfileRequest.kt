package com.simats.speakwell.api.models

import com.google.gson.annotations.SerializedName

data class UpdateProfileRequest(
    @SerializedName("user_id")
    val userId: Int?, // Accept null for legacy support
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String, 
    @SerializedName("phone_number")
    val phoneNumber: String,
    @SerializedName("age")
    val age: String
)

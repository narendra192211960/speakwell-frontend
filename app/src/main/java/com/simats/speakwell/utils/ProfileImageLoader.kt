package com.simats.speakwell.utils

import android.content.Context
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.simats.speakwell.R

object ProfileImageLoader {
    fun loadProfileImage(context: Context, imageView: ImageView) {
        val sharedPrf = context.getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        val profilePicUrl = sharedPrf.getString("pref_profile_picture", null)

        if (!profilePicUrl.isNullOrEmpty()) {
            val finalUrl = profilePicUrl
                .replace("127.0.0.1", "10.73.250.173")
                .replace("localhost", "10.73.250.173")
                .replace("10.190.77.173", "10.73.250.173")
                .replace("10.98.10.173", "10.73.250.173")
            Glide.with(context)
                .load(finalUrl)
                .circleCrop()
                .placeholder(R.drawable.person_profile_blue) // Or ic_person depending on context, using blue default for simplicity
                .error(R.drawable.person_profile_blue)
                .into(imageView)
        } else {
            imageView.setImageResource(R.drawable.person_profile_blue)
        }
    }
}

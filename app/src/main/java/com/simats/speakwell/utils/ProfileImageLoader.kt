package com.simats.speakwell.utils

import android.content.Context
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.simats.speakwell.R

object ProfileImageLoader {
    fun loadProfileImage(context: Context, imageView: ImageView) {
        val sharedPrf = context.getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        val profilePicUrl = sharedPrf.getString("pref_profile_picture", null)
        val BASE_URL = "http://10.196.124.173:5000/"

        if (!profilePicUrl.isNullOrEmpty() && profilePicUrl != "null" && profilePicUrl != "undefined") {
            val finalUrl = if (profilePicUrl.startsWith("http")) {
                profilePicUrl
                    .replace("127.0.0.1", "10.196.124.173")
                    .replace("localhost", "10.196.124.173")
                    .replace("0.0.0.0", "10.196.124.173")
                    .replace("10.0.2.2", "10.196.124.173")
                    .replace("10.190.77.173", "10.196.124.173")
                    .replace("10.73.250.173", "10.196.124.173")
                    .replace("10.98.10.173", "10.196.124.173")
            } else {
                val cleanPath = if (profilePicUrl.startsWith("/")) profilePicUrl.substring(1) else profilePicUrl
                BASE_URL + cleanPath
            }

            Glide.with(context)
                .load(finalUrl)
                .circleCrop()
                .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .placeholder(R.drawable.person_profile_blue)
                .error(R.drawable.person_profile_blue)
                .into(imageView)
        } else {
            imageView.setImageResource(R.drawable.person_profile_blue)
        }
    }
}

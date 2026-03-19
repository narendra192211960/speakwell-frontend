package com.simats.speakwell

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.simats.speakwell.receivers.DailyReminderReceiver
import android.net.Uri
import android.app.AlertDialog
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.simats.speakwell.api.RetrofitClient
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        
        setupNotifications()
        
        // Update greeting with user's name
        updateGreeting()

        val btnStartTraining: Button = findViewById(R.id.btnStartTraining)
        val llNavTraining: android.widget.LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: android.widget.LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: android.widget.LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: android.widget.LinearLayout = findViewById(R.id.llNavProfile)
        val ivProfileIcon: android.widget.ImageView = findViewById(R.id.ivProfileIcon)

        ivProfileIcon.setOnClickListener {
            val intent = android.content.Intent(this, PersonalInfoActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        val navigateToTraining = {
            val intent = android.content.Intent(this, TrainingActivity::class.java)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        btnStartTraining.setOnClickListener { navigateToTraining() }
        llNavTraining.setOnClickListener { navigateToTraining() }
        
        llNavProgress.setOnClickListener {
            val intent = android.content.Intent(this, ProgressActivity::class.java)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavSchedule.setOnClickListener {
            val intent = android.content.Intent(this, PlanActivity::class.java)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavProfile.setOnClickListener {
            val intent = android.content.Intent(this, ProfileActivity::class.java)
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
    }

    override fun onResume() {
        super.onResume()
        updateGreeting()
    }

    private fun updateGreeting() {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", MODE_PRIVATE)
        val userName = sharedPrf.getString("pref_name", "SpeakWell User") ?: "SpeakWell User"
        val profilePicUrl = sharedPrf.getString("pref_profile_picture", null)
        
        val tvWelcomeName: android.widget.TextView = findViewById(R.id.tvWelcomeName)
        tvWelcomeName.text = "Welcome back,\n$userName"
        
        updateUserInterfaceProfileIcons()

        val tvGreeting: android.widget.TextView = findViewById(R.id.tvGreeting)
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)

        val greeting = when (hour) {
            in 0..11 -> "Good Morning!"
            in 12..14 -> "Good Afternoon!"
            in 15..19 -> "Good Evening!"
            in 20..23 -> "Good Night!"
            else -> "Good Afternoon!"
        }
        tvGreeting.text = greeting
    }

    private fun updateUserInterfaceProfileIcons() {
        val ivProfileIcon: android.widget.ImageView = findViewById(R.id.ivProfileIcon)
        com.simats.speakwell.utils.ProfileImageLoader.loadProfileImage(this, ivProfileIcon)
    }



    private fun setupNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                    if (isGranted) {
                        scheduleDailyReminder()
                    }
                }
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                scheduleDailyReminder()
            }
        } else {
            scheduleDailyReminder()
        }
    }

    private fun scheduleDailyReminder() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, DailyReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
        }

        // If time is already past 8:30 AM today, schedule for tomorrow
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                    )
                } else {
                    // Fallback to inexact repeating if permission not granted
                    alarmManager.setInexactRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Handle edge cases where Exact Alarm permission wasn't granted despite manifest
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }
}
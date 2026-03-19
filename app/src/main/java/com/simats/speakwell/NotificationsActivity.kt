package com.simats.speakwell

import android.content.Context
import android.content.Intent
import android.util.Log
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.UpdateNotificationPreferencesRequest
import com.simats.speakwell.api.models.NotificationPreferencesResponse
import com.simats.speakwell.api.models.UpdateNotificationPreferencesResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationsActivity : AppCompatActivity() {

    private lateinit var switchDaily: SwitchCompat
    private lateinit var switchStreak: SwitchCompat
    private lateinit var switchWeekly: SwitchCompat

    private var isLoadingPreferences = false
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        userId = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE).getInt("pref_id", -1)

        switchDaily = findViewById(R.id.switchDailyReminder)
        switchStreak = findViewById(R.id.switchStreakAlerts)
        switchWeekly = findViewById(R.id.switchWeeklySummary)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        llBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        setupBottomNavigation()

        if (userId != -1) {
            fetchPreferences()
        }
    }

    private fun fetchPreferences() {
        isLoadingPreferences = true
        RetrofitClient.instance.getNotificationPreferences(userId)
            .enqueue(object : Callback<NotificationPreferencesResponse> {
                override fun onResponse(
                    call: Call<NotificationPreferencesResponse>,
                    response: Response<NotificationPreferencesResponse>
                ) {
                    Log.d("Notifications", "Fetch response: ${response.code()} Body: ${response.body()}")
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val prefs = response.body()!!.preferences
                        if (prefs != null) {
                            switchDaily.isChecked = prefs.dailyPracticeReminder
                            switchStreak.isChecked = prefs.streakMilestone
                            switchWeekly.isChecked = prefs.weeklyProgress
                        }
                    } else {
                        Toast.makeText(this@NotificationsActivity, "Server error fetching preferences", Toast.LENGTH_SHORT).show()
                    }
                    isLoadingPreferences = false
                    attachToggleListeners()
                }

                override fun onFailure(call: Call<NotificationPreferencesResponse>, t: Throwable) {
                    Toast.makeText(this@NotificationsActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                    isLoadingPreferences = false
                    attachToggleListeners()
                }
            })
    }

    private fun attachToggleListeners() {
        switchDaily.setOnCheckedChangeListener { _, checked ->
            if (!isLoadingPreferences) updatePreference("daily_practice_reminder", checked)
        }
        switchStreak.setOnCheckedChangeListener { _, checked ->
            if (!isLoadingPreferences) updatePreference("streak_milestone", checked)
        }
        switchWeekly.setOnCheckedChangeListener { _, checked ->
            if (!isLoadingPreferences) updatePreference("weekly_progress", checked)
        }
    }

    private fun updatePreference(field: String, value: Boolean) {
        if (userId == -1) return
        Log.d("Notifications", "Updating field: $field to $value")

        val request = when (field) {
            "daily_practice_reminder" -> UpdateNotificationPreferencesRequest(userId, dailyPracticeReminder = value)
            "streak_milestone"        -> UpdateNotificationPreferencesRequest(userId, streakMilestone = value)
            "weekly_progress"         -> UpdateNotificationPreferencesRequest(userId, weeklyProgress = value)
            else -> return
        }

        RetrofitClient.instance.updateNotificationPreferences(request)
            .enqueue(object : Callback<UpdateNotificationPreferencesResponse> {
                override fun onResponse(
                    call: Call<UpdateNotificationPreferencesResponse>,
                    response: Response<UpdateNotificationPreferencesResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        Toast.makeText(this@NotificationsActivity, "Preference saved", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<UpdateNotificationPreferencesResponse>, t: Throwable) {
                    Toast.makeText(this@NotificationsActivity, "Failed to save preference", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun setupBottomNavigation() {
        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        llNavHome.setOnClickListener {
            finish()
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        llNavTraining.setOnClickListener {
            finish()
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        llNavProgress.setOnClickListener {
            finish()
            val intent = Intent(this, ProgressActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        llNavSchedule.setOnClickListener {
            finish()
            val intent = Intent(this, PlanActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        llNavProfile.setOnClickListener {
            finish()
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
    }
}

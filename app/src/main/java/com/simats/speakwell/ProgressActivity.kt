package com.simats.speakwell

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.PracticeAttemptResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProgressActivity : AppCompatActivity() {
    
    private lateinit var pbOverallProgress: ProgressBar
    private lateinit var tvOverallProgressLabel: TextView
    private lateinit var tvProgressStatus: TextView
    private lateinit var tvCurrentStreak: TextView
    private lateinit var tvAvgAccuracy: TextView
    private lateinit var tvSessionsCount: TextView
    private lateinit var tvWordsPracticed: TextView
    private lateinit var llDailyHistoryContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress)

        // Initialize UI components
        pbOverallProgress = findViewById(R.id.pbOverallProgress)
        tvOverallProgressLabel = findViewById(R.id.tvOverallProgressLabel)
        tvProgressStatus = findViewById(R.id.tvProgressStatus)
        tvCurrentStreak = findViewById(R.id.tvCurrentStreak)
        tvAvgAccuracy = findViewById(R.id.tvAvgAccuracy)
        tvSessionsCount = findViewById(R.id.tvSessionsCount)
        tvWordsPracticed = findViewById(R.id.tvWordsPracticed)
        llDailyHistoryContainer = findViewById(R.id.llDailyHistoryContainer)

        // Navigation
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        // Fetch Progress every time the screen becomes visible
        fetchInitialProgress()
    }

    private fun fetchInitialProgress() {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", android.content.Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)
        if (userId == -1) return

        RetrofitClient.instance.getProgress(userId).enqueue(object : Callback<com.simats.speakwell.api.models.ProgressResponse> {
            override fun onResponse(call: Call<com.simats.speakwell.api.models.ProgressResponse>, response: Response<com.simats.speakwell.api.models.ProgressResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val progressData = response.body()!!

                    val currentStreak = progressData.current_streak ?: 0
                    if (currentStreak > 0) {
                        val savedStreak = sharedPrf.getInt("local_streak", 0)
                        if (currentStreak > savedStreak) {
                            // Fetch preferences before showing notification
                            RetrofitClient.instance.getNotificationPreferences(userId).enqueue(object : Callback<com.simats.speakwell.api.models.NotificationPreferencesResponse> {
                                override fun onResponse(
                                    call: Call<com.simats.speakwell.api.models.NotificationPreferencesResponse>,
                                    prefResp: Response<com.simats.speakwell.api.models.NotificationPreferencesResponse>
                                ) {
                                    if (prefResp.isSuccessful && prefResp.body()?.status == "success") {
                                        val prefs = prefResp.body()?.preferences
                                        if (prefs?.streakMilestone == true) {
                                            com.simats.speakwell.utils.NotificationHelper.createNotificationChannels(this@ProgressActivity)
                                            com.simats.speakwell.utils.NotificationHelper.showStreakMilestone(this@ProgressActivity, currentStreak)
                                        }
                                    }
                                }

                                override fun onFailure(
                                    call: Call<com.simats.speakwell.api.models.NotificationPreferencesResponse>,
                                    t: Throwable
                                ) {
                                    android.util.Log.e("ProgressActivity", "Failed to fetch notification preferences: ${t.message}")
                                }
                            })

                            sharedPrf.edit().putInt("local_streak", currentStreak).apply()

                            // Log the streak milestone in the backend database
                            RetrofitClient.instance.logStreakMilestone(
                                com.simats.speakwell.api.models.LogStreakMilestoneRequest(userId, currentStreak)
                            ).enqueue(object : retrofit2.Callback<com.simats.speakwell.api.models.LogStreakMilestoneResponse> {
                                override fun onResponse(
                                    call: retrofit2.Call<com.simats.speakwell.api.models.LogStreakMilestoneResponse>,
                                    resp: retrofit2.Response<com.simats.speakwell.api.models.LogStreakMilestoneResponse>
                                ) {
                                    android.util.Log.d("ProgressActivity", "Streak milestone logged: ${resp.body()?.status}")
                                }
                                override fun onFailure(
                                    call: retrofit2.Call<com.simats.speakwell.api.models.LogStreakMilestoneResponse>,
                                    t: Throwable
                                ) {
                                    android.util.Log.e("ProgressActivity", "Failed to log streak milestone: ${t.message}")
                                }
                            })
                        }
                    }

                    updateProgressUI(progressData, false)
                }
            }
            override fun onFailure(call: Call<com.simats.speakwell.api.models.ProgressResponse>, t: Throwable) {
                // Silently fail or show placeholder
            }
        })
    }

    private fun updateProgressUI(data: com.simats.speakwell.api.models.ProgressResponse, animate: Boolean) {
        val progress = data.progress_percentage ?: 0
        tvOverallProgressLabel.text = "Overall Progress: $progress%"
        
        // Update stats
        tvCurrentStreak.text = (data.current_streak ?: 0).toString()
        tvAvgAccuracy.text = "${data.overall_accuracy ?: 0}%"
        tvSessionsCount.text = (data.completed_sessions ?: 0).toString()
        tvWordsPracticed.text = (data.total_words_practiced ?: 0).toString()

        if (progress > 0) {
            tvProgressStatus.text = "You're doing great! Keep it up."
        } else {
            tvProgressStatus.text = "Start practicing to track your improvement."
        }

        if (animate) {
            animateProgressBar(pbOverallProgress.progress, progress)
        } else {
            pbOverallProgress.progress = progress
            applyColorToProgressBar(pbOverallProgress, progress)
        }

        // Populate Daily History safely
        populateDailyHistory(data.daily_accuracy ?: emptyList())
    }

    private fun populateDailyHistory(dailyAccuracy: List<com.simats.speakwell.api.models.DailyAccuracy>) {
        llDailyHistoryContainer.removeAllViews()
        
        val inflater = android.view.LayoutInflater.from(this)
        
        for (day in dailyAccuracy) {
            val view = inflater.inflate(R.layout.item_daily_accuracy, llDailyHistoryContainer, false)
            
            val tvDayName = view.findViewById<TextView>(R.id.tvDayName)
            val pbDayProgress = view.findViewById<ProgressBar>(R.id.pbDayProgress)
            val tvDayAccuracy = view.findViewById<TextView>(R.id.tvDayAccuracy)
            
            val accuracy = day.accuracy ?: 0
            tvDayName.text = day.day_name ?: "Day"
            pbDayProgress.progress = accuracy
            tvDayAccuracy.text = "$accuracy%"
            
            // Apply Dynamic Colors
            val color = getAccuracyColor(accuracy)
            pbDayProgress.progressTintList = android.content.res.ColorStateList.valueOf(color)
            tvDayAccuracy.setTextColor(color)
            
            llDailyHistoryContainer.addView(view)
        }
    }

    private fun getAccuracyColor(progress: Int): Int {
        return when {
            progress >= 90 -> android.graphics.Color.parseColor("#22C55E") // Excellent — green
            progress >= 85 -> android.graphics.Color.parseColor("#1D4ED8") // Very Good — dark blue
            progress >= 75 -> android.graphics.Color.parseColor("#38BDF8") // Good — sky blue
            progress >= 60 -> android.graphics.Color.parseColor("#EAB308") // Average — yellow
            progress >= 50 -> android.graphics.Color.parseColor("#F97316") // Below Average — orange
            progress >= 30 -> android.graphics.Color.parseColor("#FCA5A5") // Needs Practice — light red
            progress >  0  -> android.graphics.Color.parseColor("#800000") // Beginner — maroon red
            else           -> android.graphics.Color.parseColor("#94A3B8") // 0% — gray
        }
    }

    private fun applyColorToProgressBar(progressBar: ProgressBar, progress: Int) {
        val color = getAccuracyColor(progress)
        progressBar.progressTintList = android.content.res.ColorStateList.valueOf(color)
    }

    private fun animateProgressBar(from: Int, to: Int) {
        val animator = ValueAnimator.ofInt(from, to)
        animator.duration = 1000
        animator.interpolator = AccelerateDecelerateInterpolator()
        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Int
            pbOverallProgress.progress = animatedValue
            applyColorToProgressBar(pbOverallProgress, animatedValue)
        }
        animator.start()
    }

    private fun setupNavigation() {
        findViewById<LinearLayout>(R.id.llNavHome).setOnClickListener { 
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llNavTraining).setOnClickListener { 
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llNavSchedule).setOnClickListener { 
            val intent = Intent(this, PlanActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.llNavProfile).setOnClickListener { 
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }
    }
}

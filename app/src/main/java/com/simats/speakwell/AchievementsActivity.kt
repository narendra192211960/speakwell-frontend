package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.AchievementData
import com.simats.speakwell.api.models.AchievementResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AchievementsActivity : AppCompatActivity() {

    private lateinit var tvFirstStepsDate: TextView
    private lateinit var tvDedicatedLearnerDate: TextView
    private lateinit var pbMasterPronunciation: ProgressBar
    private lateinit var tvMasterPronunciationPercent: TextView
    private lateinit var pbWordChampion: ProgressBar
    private lateinit var tvWordChampionPercent: TextView
    private lateinit var pbConsistencyKing: ProgressBar
    private lateinit var tvConsistencyKingPercent: TextView
    private lateinit var pbPerfectScore: ProgressBar
    private lateinit var tvPerfectScorePercent: TextView
    
    private lateinit var llFirstStepsContainer: LinearLayout
    private lateinit var llDedicatedLearnerContainer: LinearLayout
    private lateinit var llMasterPronunciationContainer: LinearLayout
    private lateinit var llWordChampionContainer: LinearLayout
    private lateinit var llConsistencyKingContainer: LinearLayout
    private lateinit var llPerfectScoreContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_achievements)

        // Initialize Views
        tvFirstStepsDate = findViewById(R.id.tvFirstStepsDate)
        tvDedicatedLearnerDate = findViewById(R.id.tvDedicatedLearnerDate)
        pbMasterPronunciation = findViewById(R.id.pbMasterPronunciation)
        tvMasterPronunciationPercent = findViewById(R.id.tvMasterPronunciationPercent)
        pbWordChampion = findViewById(R.id.pbWordChampion)
        tvWordChampionPercent = findViewById(R.id.tvWordChampionPercent)
        pbConsistencyKing = findViewById(R.id.pbConsistencyKing)
        tvConsistencyKingPercent = findViewById(R.id.tvConsistencyKingPercent)
        pbPerfectScore = findViewById(R.id.pbPerfectScore)
        tvPerfectScorePercent = findViewById(R.id.tvPerfectScorePercent)
        
        llFirstStepsContainer = findViewById(R.id.llFirstStepsContainer)
        llDedicatedLearnerContainer = findViewById(R.id.llDedicatedLearnerContainer)
        llMasterPronunciationContainer = findViewById(R.id.llMasterPronunciationContainer)
        llWordChampionContainer = findViewById(R.id.llWordChampionContainer)
        llConsistencyKingContainer = findViewById(R.id.llConsistencyKingContainer)
        llPerfectScoreContainer = findViewById(R.id.llPerfectScoreContainer)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        llBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Shared Navigation
        findViewById<LinearLayout>(R.id.llNavHome).setOnClickListener { navigateTo(MainActivity::class.java) }
        findViewById<LinearLayout>(R.id.llNavTraining).setOnClickListener { navigateTo(TrainingActivity::class.java) }
        findViewById<LinearLayout>(R.id.llNavProgress).setOnClickListener { navigateTo(ProgressActivity::class.java) }
        findViewById<LinearLayout>(R.id.llNavSchedule).setOnClickListener { navigateTo(PlanActivity::class.java) }
        findViewById<LinearLayout>(R.id.llNavProfile).setOnClickListener { navigateTo(ProfileActivity::class.java) }

        fetchAchievementData()
    }

    override fun onResume() {
        super.onResume()
        fetchAchievementData()
    }

    private fun navigateTo(cls: Class<*>) {
        finish()
        val intent = Intent(this, cls)
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }

    private fun fetchAchievementData() {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)

        if (userId == -1) return

        RetrofitClient.instance.getAchievements(userId).enqueue(object : Callback<AchievementResponse> {
            override fun onResponse(call: Call<AchievementResponse>, response: Response<AchievementResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    response.body()?.achievements?.let { updateUI(it) }
                }
            }

            override fun onFailure(call: Call<AchievementResponse>, t: Throwable) {
                Toast.makeText(this@AchievementsActivity, "Failed to load achievements", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(data: AchievementData) {
        val colorRed = android.graphics.Color.parseColor("#EF4444")
        val colorOrange = android.graphics.Color.parseColor("#FF6B00")
        val colorGold = android.graphics.Color.parseColor("#FFD700")
        val colorBlue = android.graphics.Color.parseColor("#3B82F6")
        val colorAmber = android.graphics.Color.parseColor("#F59E0B")
        val colorBrightRed = android.graphics.Color.parseColor("#FF3B30")
        val colorLocked = android.graphics.Color.parseColor("#94A3B8")

        // Apply shared background to all containers for consistency
        llFirstStepsContainer.setBackgroundResource(R.drawable.bg_achievement_unlocked)
        llDedicatedLearnerContainer.setBackgroundResource(R.drawable.bg_achievement_unlocked)
        llMasterPronunciationContainer.setBackgroundResource(R.drawable.bg_achievement_unlocked)
        llWordChampionContainer.setBackgroundResource(R.drawable.bg_achievement_unlocked)
        llConsistencyKingContainer.setBackgroundResource(R.drawable.bg_achievement_unlocked)
        llPerfectScoreContainer.setBackgroundResource(R.drawable.bg_achievement_unlocked)

        // 1. First Steps
        if (data.firstSessionDate != null) {
            tvFirstStepsDate.text = "${data.firstSessionDate} ✓"
            tvFirstStepsDate.setTextColor(colorRed)
            tvFirstStepsDate.visibility = View.VISIBLE
        } else {
            tvFirstStepsDate.visibility = View.GONE
        }

        // 2. Dedicated Learner
        if (data.currentStreak > 0) {
            tvDedicatedLearnerDate.text = "Current Streak: ${data.currentStreak} Days ✓"
            tvDedicatedLearnerDate.setTextColor(colorOrange)
            tvDedicatedLearnerDate.visibility = View.VISIBLE
        } else {
            tvDedicatedLearnerDate.visibility = View.GONE
        }

        // 3. Master Pronunciation (Goal: 90%)
        val masterProgress = (data.maxAccuracy * 100 / 90).coerceAtMost(100)
        pbMasterPronunciation.progress = masterProgress
        pbMasterPronunciation.progressTintList = android.content.res.ColorStateList.valueOf(colorGold)
        tvMasterPronunciationPercent.text = "${data.maxAccuracy}%"
        tvMasterPronunciationPercent.setTextColor(colorGold)

        // 4. Word Champion (Goal: 100 words)
        val wordProgress = (data.totalWords * 100 / 100).coerceAtMost(100)
        pbWordChampion.progress = wordProgress
        pbWordChampion.progressTintList = android.content.res.ColorStateList.valueOf(colorBlue)
        tvWordChampionPercent.text = "${data.totalWords}/100"
        tvWordChampionPercent.setTextColor(colorBlue)

        // 5. Consistency King (Goal: 30 sessions)
        val sessionProgress = (data.totalSessions * 100 / 30).coerceAtMost(100)
        pbConsistencyKing.progress = sessionProgress
        pbConsistencyKing.progressTintList = android.content.res.ColorStateList.valueOf(colorAmber)
        tvConsistencyKingPercent.text = "${data.totalSessions}/30"
        tvConsistencyKingPercent.setTextColor(colorAmber)

        // 6. Perfect Score (100% or nothing)
        pbPerfectScore.progressTintList = android.content.res.ColorStateList.valueOf(colorBrightRed)
        if (data.hasPerfectScore) {
            pbPerfectScore.progress = 100
            tvPerfectScorePercent.text = "Unlocked! ✓"
            tvPerfectScorePercent.setTextColor(colorBrightRed)
        } else {
            pbPerfectScore.progress = 0
            tvPerfectScorePercent.text = "0/1"
            tvPerfectScorePercent.setTextColor(colorLocked)
        }
    }
}

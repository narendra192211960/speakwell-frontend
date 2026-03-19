package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)
        
        val llPersonalInfo: LinearLayout = findViewById(R.id.llPersonalInfo)
        val llAchievements: LinearLayout = findViewById(R.id.llAchievements)
        val llPrivacy: LinearLayout = findViewById(R.id.llPrivacy)
        val llNotificationPrefs: LinearLayout = findViewById(R.id.llNotificationPrefs)
        val llHelp: LinearLayout = findViewById(R.id.llHelp)
        val llLogout: LinearLayout = findViewById(R.id.llLogout)

        llPersonalInfo.setOnClickListener {
            startActivity(Intent(this, PersonalInfoActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        llAchievements.setOnClickListener {
            startActivity(Intent(this, AchievementsActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        llPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        llNotificationPrefs.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        llHelp.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        val llAIChatBot: LinearLayout = findViewById(R.id.llAIChatBot)
        llAIChatBot.setOnClickListener {
            startActivity(Intent(this, ChatBotActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }


        llNavHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavTraining.setOnClickListener {
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavProgress.setOnClickListener {
            val intent = Intent(this, ProgressActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavSchedule.setOnClickListener {
            val intent = Intent(this, PlanActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavProfile.setOnClickListener {
            // Already on Profile
        }

        llLogout.setOnClickListener {
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            // Clear the activity stack so user can't go back to profile
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            finish()
        }
        
        // Setup placeholders for settings items
        setupSettingsClickListeners()
    }

    private fun setupSettingsClickListeners() {
        // Just showing toasts for now as these are placeholders
        val settingsItems = listOf(
            "Personal Information", "Achievements & Badges", "Privacy & Security",
            "Notification Preferences", "Help & FAQs"
        )
        
        // If I had IDs for each row, I'd set them here. 
        // For now, it's a visual implementation.
    }

    override fun onResume() {
        super.onResume()
        updateProfileIcons()
    }

    private fun updateProfileIcons() {
        // Removed dynamic ProfileImageLoader as the user wants the Settings icon to persist
    }
}

package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class PrivacyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        val llChangePassword: LinearLayout = findViewById(R.id.llChangePassword)
        val llChangePhoneNumber: LinearLayout = findViewById(R.id.llChangePhoneNumber)

        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        llBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        llChangePassword.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
            overridePendingTransition(0, 0)
        }

        llChangePhoneNumber.setOnClickListener {
            startActivity(Intent(this, ChangePhoneNumberActivity::class.java))
            overridePendingTransition(0, 0)
        }




        setupBottomNavigation(llNavHome, llNavTraining, llNavProgress, llNavSchedule, llNavProfile)
    }

    private fun setupBottomNavigation(
        home: LinearLayout, training: LinearLayout, progress: LinearLayout,
        schedule: LinearLayout, profile: LinearLayout
    ) {
        home.setOnClickListener {
            finish()
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        training.setOnClickListener {
            finish()
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        progress.setOnClickListener {
            finish()
            val intent = Intent(this, ProgressActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        schedule.setOnClickListener {
            finish()
            val intent = Intent(this, PlanActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        profile.setOnClickListener {
            finish()
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
    }
}

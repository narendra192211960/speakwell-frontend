package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val btnNext: Button = findViewById(R.id.btnNext)
        btnNext.setOnClickListener {
            // Navigate to Tutorial Step 1 — do NOT finish() so back returns here
            val intent = Intent(this, TutorialStep1Activity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }
}

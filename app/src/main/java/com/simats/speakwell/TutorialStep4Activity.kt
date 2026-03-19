package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TutorialStep4Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tutorial_step4)

        val btnNext: Button = findViewById(R.id.btnNext)
        val tvSkip: TextView = findViewById(R.id.tvSkip)
        val ivBack: ImageView = findViewById(R.id.ivBack)

        // Back arrow — just finish this activity, Android pops back to Step 3
        ivBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        // Next — keep this activity on back stack, do NOT finish()
        btnNext.setOnClickListener {
            val intent = Intent(this, TutorialStep5Activity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        tvSkip.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }
}

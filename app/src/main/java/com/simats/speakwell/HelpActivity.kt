package com.simats.speakwell

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class HelpActivity : AppCompatActivity() {

    private lateinit var tvAns1: TextView
    private lateinit var tvAns2: TextView
    private lateinit var tvAns3: TextView
    private lateinit var tvAns4: TextView
    private lateinit var tvAns5: TextView

    private lateinit var ivArrow1: ImageView
    private lateinit var ivArrow2: ImageView
    private lateinit var ivArrow3: ImageView
    private lateinit var ivArrow4: ImageView
    private lateinit var ivArrow5: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        
        // FAQ Answers
        tvAns1 = findViewById(R.id.tvAns1)
        tvAns2 = findViewById(R.id.tvAns2)
        tvAns3 = findViewById(R.id.tvAns3)
        tvAns4 = findViewById(R.id.tvAns4)
        tvAns5 = findViewById(R.id.tvAns5)

        // FAQ Arrows
        ivArrow1 = findViewById(R.id.ivArrow1)
        ivArrow2 = findViewById(R.id.ivArrow2)
        ivArrow3 = findViewById(R.id.ivArrow3)
        ivArrow4 = findViewById(R.id.ivArrow4)
        ivArrow5 = findViewById(R.id.ivArrow5)

        // FAQ Layouts (Click Listeners)
        findViewById<LinearLayout>(R.id.llFaq1).setOnClickListener { toggleFaq(1) }
        findViewById<LinearLayout>(R.id.llFaq2).setOnClickListener { toggleFaq(2) }
        findViewById<LinearLayout>(R.id.llFaq3).setOnClickListener { toggleFaq(3) }
        findViewById<LinearLayout>(R.id.llFaq4).setOnClickListener { toggleFaq(4) }
        findViewById<LinearLayout>(R.id.llFaq5).setOnClickListener { toggleFaq(5) }

        // Resources
        findViewById<LinearLayout>(R.id.llTrainingTips).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        // Email Support
        findViewById<MaterialButton>(R.id.btnSendEmail).setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf("aispeakwell@gmail.com"))
                putExtra(Intent.EXTRA_SUBJECT, "SpeakWell App Support Request")
                putExtra(Intent.EXTRA_TEXT, "Please describe your issue or question here.")
            }
            try {
                startActivity(Intent.createChooser(emailIntent, "Send Email..."))
            } catch (e: Exception) {
                Toast.makeText(this, "No email application found", Toast.LENGTH_SHORT).show()
            }
        }

        llBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupBottomNavigation()
    }

    private fun toggleFaq(index: Int) {
        val answers = listOf(tvAns1, tvAns2, tvAns3, tvAns4, tvAns5)
        val arrows = listOf(ivArrow1, ivArrow2, ivArrow3, ivArrow4, ivArrow5)

        for (i in answers.indices) {
            if (i == index - 1) {
                // Toggle the selected one
                val isCurrentlyVisible = answers[i].visibility == View.VISIBLE
                if (isCurrentlyVisible) {
                    answers[i].visibility = View.GONE
                    arrows[i].animate().rotation(0f).setDuration(200).start()
                } else {
                    answers[i].visibility = View.VISIBLE
                    arrows[i].animate().rotation(180f).setDuration(200).start()
                }
            } else {
                // Hide all others (Accordion behavior)
                answers[i].visibility = View.GONE
                arrows[i].animate().rotation(0f).setDuration(200).start()
            }
        }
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

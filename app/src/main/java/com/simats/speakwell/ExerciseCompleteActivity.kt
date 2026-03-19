package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.SessionSummaryResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ExerciseCompleteActivity : AppCompatActivity() {

    private lateinit var tvAvgAccuracy: TextView
    private lateinit var tvWordsPracticed: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var btnBackToTraining: AppCompatButton
    private lateinit var btnPracticeAgain: AppCompatButton

    private var sessionId: String? = null
    private var exerciseName: String? = null
    private var wordList: Array<String>? = null
    private var totalItems: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise_complete)

        // Get intent extras
        sessionId = intent.getStringExtra("SESSION_ID")
        exerciseName = intent.getStringExtra("EXERCISE_NAME")
        wordList = intent.getStringArrayExtra("WORD_LIST")
        totalItems = intent.getIntExtra("TOTAL_ITEMS", 0)

        // Initialize UI
        tvAvgAccuracy = findViewById(R.id.tvAvgAccuracy)
        tvWordsPracticed = findViewById(R.id.tvWordsPracticed)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        btnBackToTraining = findViewById(R.id.btnBackToTraining)
        btnPracticeAgain = findViewById(R.id.btnPracticeAgain)

        // Fetch session summary
        if (sessionId != null) {
            fetchSessionSummary(sessionId!!)
        } else {
            Toast.makeText(this, "Session ID not found", Toast.LENGTH_SHORT).show()
        }

        // Button listeners
        btnBackToTraining.setOnClickListener {
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        btnPracticeAgain.setOnClickListener {
            val intent = Intent(this, PracticeActivity::class.java)
            intent.putExtra("EXERCISE_NAME", exerciseName)
            intent.putExtra("WORD_LIST", wordList)
            intent.putExtra("TOTAL_ITEMS", totalItems)
            intent.putExtra("CURRENT_WORD_INDEX", 0)
            startActivity(intent)
            finish()
        }
    }

    private fun fetchSessionSummary(sessionId: String) {
        RetrofitClient.instance.getSessionSummary(sessionId).enqueue(object : Callback<SessionSummaryResponse> {
            override fun onResponse(call: Call<SessionSummaryResponse>, response: Response<SessionSummaryResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val summary = response.body()!!
                    runOnUiThread {
                        tvAvgAccuracy.text = "${summary.avg_accuracy.toInt()}%"
                        tvWordsPracticed.text = summary.words_practiced.toString()

                        if (summary.words_practiced == 0) {
                            tvSubtitle.text = "No practice attempts recorded."
                        }
                    }
                } else {
                    android.util.Log.e("ExerciseComplete", "Failed to fetch summary: ${response.code()}")
                    Toast.makeText(this@ExerciseCompleteActivity, "Failed to load summary", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<SessionSummaryResponse>, t: Throwable) {
                android.util.Log.e("ExerciseComplete", "Error: ${t.message}")
                Toast.makeText(this@ExerciseCompleteActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onBackPressed() {
        super.onBackPressed()
        // Default to back to training to avoid session repetition without reset
        val intent = Intent(this, TrainingActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }
}

package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class TrainingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_training)

        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)
        
        val btnStartBasicVowels: android.widget.Button = findViewById(R.id.btnStartBasicVowels)
        val btnStartSimpleWords: android.widget.Button = findViewById(R.id.btnStartSimpleWords)
        val btnStartNumbers: android.widget.Button = findViewById(R.id.btnStartNumbers)
        val btnStartRLSounds: android.widget.Button = findViewById(R.id.btnStartRLSounds)
        val btnStartShortSentences: android.widget.Button = findViewById(R.id.btnStartShortSentences)
        val btnStartTHSound: android.widget.Button = findViewById(R.id.btnStartTHSound)
        val btnStartComplexSentences: android.widget.Button = findViewById(R.id.btnStartComplexSentences)
        val btnStartTongueTwisters: android.widget.Button = findViewById(R.id.btnStartTongueTwisters)
        val btnStartMedicalTerms: android.widget.Button = findViewById(R.id.btnStartMedicalTerms)
        val btnStartParagraphReading: com.google.android.material.button.MaterialButton = findViewById(R.id.btnStartParagraphReading)
        val btnStartSelfExercise: com.google.android.material.button.MaterialButton = findViewById(R.id.btnStartSelfExercise)


        val exerciseButtons = listOf(
            Triple(btnStartBasicVowels, "Basic Vowel Sounds", 8),
            Triple(btnStartSimpleWords, "Simple Words - Daily Life", 15),
            Triple(btnStartNumbers, "Numbers 1-10", 10),
            Triple(btnStartRLSounds, "R and L Sounds", 12),
            Triple(btnStartShortSentences, "Short Sentences", 8),
            Triple(btnStartTHSound, "TH Sound Practice", 8),
            Triple(btnStartComplexSentences, "Complex Sentences", 8),
            Triple(btnStartTongueTwisters, "Tongue Twisters", 5),
            Triple(btnStartMedicalTerms, "Medical Terminology", 8),
            Triple(btnStartParagraphReading, "Paragraph Reading", 5),
            Triple(btnStartSelfExercise, "Self Exercise", 1)
        )

        exerciseButtons.forEach { (button, name, totalItems) ->
            button.setOnClickListener {
                val intent = Intent(this, ExerciseActivity::class.java)
                intent.putExtra("EXERCISE_NAME", name)
                intent.putExtra("TOTAL_ITEMS", totalItems)
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }

        val chipAll: android.widget.TextView = findViewById(R.id.chipAll)
        val chipVowels: android.widget.TextView = findViewById(R.id.chipVowels)
        val chipWords: android.widget.TextView = findViewById(R.id.chipWords)
        val chipNumbers: android.widget.TextView = findViewById(R.id.chipNumbers)
        val chipConsonants: android.widget.TextView = findViewById(R.id.chipConsonants)
        val chipSentences: android.widget.TextView = findViewById(R.id.chipSentences)
        val chipFluency: android.widget.TextView = findViewById(R.id.chipFluency)
        val chipParagraphs: android.widget.TextView = findViewById(R.id.chipParagraphs)
        val chipSelfExercise: android.widget.TextView = findViewById(R.id.chipSelfExercise)

        val chips = listOf(chipAll, chipVowels, chipWords, chipNumbers, chipConsonants, chipSentences, chipFluency, chipParagraphs, chipSelfExercise)
        val exerciseCards = listOf(
            findViewById<androidx.cardview.widget.CardView>(R.id.cardBasicVowels),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardSimpleWords),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardNumbers),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardRLSounds),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardShortSentences),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardTHSound),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardComplexSentences),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardTongueTwisters),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardMedicalTerms),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardParagraphReading),
            findViewById<androidx.cardview.widget.CardView>(R.id.cardSelfExercise)
        )

        // Attach press/lift animation to every card
        exerciseCards.forEach { card ->
            card.setOnTouchListener { view, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        view.animate().scaleX(0.96f).scaleY(0.96f)
                            .translationZ(8f).setDuration(120).start()
                    }
                    android.view.MotionEvent.ACTION_UP,
                    android.view.MotionEvent.ACTION_CANCEL -> {
                        view.animate().scaleX(1f).scaleY(1f)
                            .translationZ(4f).setDuration(180).start()
                        view.performClick()
                    }
                }
                true
            }
        }

        fun filterExercises(category: String) {
            exerciseCards.forEach { card ->
                if (category == "all" || card.tag == category) {
                    card.visibility = android.view.View.VISIBLE
                } else {
                    card.visibility = android.view.View.GONE
                }
            }
            findViewById<android.view.View>(R.id.viewSpacer)?.visibility = if (category == "all") android.view.View.VISIBLE else android.view.View.GONE
            // Reset scroll position to top so filtered cards are immediately visible
            findViewById<android.widget.ScrollView>(R.id.svExerciseGrid)?.scrollTo(0, 0)
        }

        fun updateChipUI(selectedChip: android.widget.TextView) {
            chips.forEach { chip ->
                if (chip == selectedChip) {
                    chip.setBackgroundResource(R.drawable.chip_selected)
                    chip.setTextColor(android.graphics.Color.WHITE)
                    chip.setTypeface(null, android.graphics.Typeface.BOLD)
                } else {
                    chip.setBackgroundResource(R.drawable.chip_unselected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
                    chip.setTypeface(null, android.graphics.Typeface.NORMAL)
                }
            }
        }

        chipAll.setOnClickListener { 
            updateChipUI(chipAll)
            filterExercises("all")
        }
        chipVowels.setOnClickListener { 
            updateChipUI(chipVowels)
            filterExercises("vowels")
        }
        chipWords.setOnClickListener { 
            updateChipUI(chipWords)
            filterExercises("words")
        }
        chipNumbers.setOnClickListener { 
            updateChipUI(chipNumbers)
            filterExercises("numbers")
        }
        chipConsonants.setOnClickListener { 
            updateChipUI(chipConsonants)
            filterExercises("consonants")
        }
        chipSentences.setOnClickListener { 
            updateChipUI(chipSentences)
            filterExercises("sentences")
        }
        chipFluency.setOnClickListener { 
            updateChipUI(chipFluency)
            filterExercises("fluency")
        }
        chipParagraphs.setOnClickListener {
            updateChipUI(chipParagraphs)
            filterExercises("paragraphs")
        }
        chipSelfExercise.setOnClickListener {
            updateChipUI(chipSelfExercise)
            filterExercises("self_exercise")
        }

        llNavHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavTraining.setOnClickListener {
            // Already on Training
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
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
        // Add more click listeners for other nav items and exercise buttons as needed
    }

    override fun onResume() {
        super.onResume()
        fetchExerciseStats()
    }

    private fun fetchExerciseStats() {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", android.content.Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)
        if (userId == -1) return

        com.simats.speakwell.api.RetrofitClient.instance.getExerciseStats(userId).enqueue(object : retrofit2.Callback<com.simats.speakwell.api.models.ExerciseStatsResponse> {
            override fun onResponse(
                call: retrofit2.Call<com.simats.speakwell.api.models.ExerciseStatsResponse>,
                response: retrofit2.Response<com.simats.speakwell.api.models.ExerciseStatsResponse>
            ) {
                if (response.isSuccessful) {
                    val stats = response.body()?.exercise_stats ?: return
                    updateStatsUI(stats)
                }
            }

            override fun onFailure(call: retrofit2.Call<com.simats.speakwell.api.models.ExerciseStatsResponse>, t: Throwable) {
                android.util.Log.e("TrainingActivity", "Error fetching exercise stats: ${t.message}")
            }
        })
    }

    private fun updateStatsUI(stats: Map<String, com.simats.speakwell.api.models.ExerciseStat>) {
        runOnUiThread {
            // Map exercise names to their corresponding TextView IDs
            val statMappings = mapOf(
                "Basic Vowel Sounds" to Pair(R.id.tvAccuracyBasicVowels, R.id.tvWordsBasicVowels),
                "Simple Words - Daily Life" to Pair(R.id.tvAccuracySimpleWords, R.id.tvWordsSimpleWords),
                "Numbers 1-10" to Pair(R.id.tvAccuracyNumbers, R.id.tvWordsNumbers),
                "R and L Sounds" to Pair(R.id.tvAccuracyRLSounds, R.id.tvWordsRLSounds),
                "Short Sentences" to Pair(R.id.tvAccuracyShortSentences, R.id.tvWordsShortSentences),
                "TH Sound Practice" to Pair(R.id.tvAccuracyTHSound, R.id.tvWordsTHSound),
                "Complex Sentences" to Pair(R.id.tvAccuracyComplexSentences, R.id.tvWordsComplexSentences),
                "Tongue Twisters" to Pair(R.id.tvAccuracyTongueTwisters, R.id.tvWordsTongueTwisters),
                "Medical Terminology" to Pair(R.id.tvAccuracyMedicalTerms, R.id.tvWordsMedicalTerms),
                "Paragraph Reading" to Pair(R.id.tvAccuracyParagraphReading, R.id.tvWordsParagraphReading),
                "Self Exercise" to Pair(R.id.tvAccuracySelfExercise, R.id.tvWordsSelfExercise)
            )

            statMappings.forEach { (name, ids) ->
                val stat = stats[name]
                if (stat != null) {
                    try {
                        findViewById<android.widget.TextView>(ids.first)?.text = "Avg Accuracy: ${stat.avg_accuracy}%"
                        findViewById<android.widget.TextView>(ids.second)?.text = "Words Practiced: ${stat.words_practiced}"
                    } catch (e: Exception) {
                        android.util.Log.w("TrainingActivity", "View not found for exercise: $name")
                    }
                }
            }
        }
    }
}

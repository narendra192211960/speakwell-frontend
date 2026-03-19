package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.ExerciseContentResponse

class ExerciseActivity : AppCompatActivity() {

    private var wordList: Array<String> = arrayOf("eat")
    private var exerciseName: String = "Exercise"
    private var totalItems: Int = 8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise)

        // Get exercise name and initial total items from Intent
        exerciseName = intent.getStringExtra("EXERCISE_NAME") ?: "Exercise"
        totalItems = intent.getIntExtra("TOTAL_ITEMS", 8)

        // Initialize UI components
        val btnClose: ImageView = findViewById(R.id.btnClose)
        val tvExerciseTitle: TextView = findViewById(R.id.tvExerciseTitle)
        val tvProgress: TextView = findViewById(R.id.tvProgress)
        val progressBar: ProgressBar = findViewById(R.id.progressBar)
        val tvPercentage: TextView = findViewById(R.id.tvPercentage)
        val btnLetsBegin: MaterialButton = findViewById(R.id.btnLetsBegin)

        // Set exercise title
        tvExerciseTitle.text = exerciseName

        // Initial Progress Setup
        updateProgressUI(tvProgress, progressBar, tvPercentage)

        // Fetch Dynamic word list from Backend
        fetchExerciseContent(tvProgress, progressBar, tvPercentage)

        // Close button click listener
        btnClose.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Let's Begin button click listener
        btnLetsBegin.setOnClickListener {
            val intent = Intent(this, PracticeActivity::class.java)
            intent.putExtra("EXERCISE_NAME", exerciseName)
            intent.putExtra("CURRENT_ITEM", 1)
            intent.putExtra("TOTAL_ITEMS", wordList.size)
            intent.putExtra("WORD_LIST", wordList)
            intent.putExtra("CURRENT_WORD_INDEX", 0)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Bottom Navigation
        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        setupBottomNavigation(llNavHome, llNavTraining, llNavProgress, llNavSchedule, llNavProfile)
    }

    private fun fetchExerciseContent(tvProgress: TextView, progressBar: ProgressBar, tvPercentage: TextView) {
        RetrofitClient.instance.getExercises().enqueue(object : retrofit2.Callback<ExerciseContentResponse> {
            override fun onResponse(call: retrofit2.Call<ExerciseContentResponse>, response: retrofit2.Response<ExerciseContentResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val exercises = response.body()?.exercises
                    val fetchedList = exercises?.get(exerciseName)
                    if (fetchedList != null) {
                        wordList = fetchedList.toTypedArray()
                    } else {
                        // Key missing in successful response, use fallback
                        wordList = getFallbackList(exerciseName)
                    }
                    totalItems = wordList.size
                    updateProgressUI(tvProgress, progressBar, tvPercentage)
                } else {
                    // Response not successful, use fallback
                    wordList = getFallbackList(exerciseName)
                    totalItems = wordList.size
                    updateProgressUI(tvProgress, progressBar, tvPercentage)
                }
            }

            override fun onFailure(call: retrofit2.Call<ExerciseContentResponse>, t: Throwable) {
                // Network failure, use fallback
                wordList = getFallbackList(exerciseName)
                totalItems = wordList.size
                updateProgressUI(tvProgress, progressBar, tvPercentage)
                android.util.Log.e("ExerciseActivity", "Failed to fetch exercises", t)
            }
        })
    }

    private fun getFallbackList(exerciseName: String): Array<String> {
        return when (exerciseName) {
            "Basic Vowel Sounds" -> arrayOf("eat eat eat", "it it it", "ice ice ice", "at at at", "hot hot hot", "out out out", "boot boot boot", "but but but")
            "Simple Words - Daily Life" -> arrayOf("hello hello hello", "thank you thank you thank you", "water water water", "food food food", "help help help", "yes yes yes", "no no no", "please please please", "home home home", "sorry sorry sorry", "doctor doctor doctor", "phone phone phone", "money money money", "friend friend friend", "family family family")
            "Numbers 1-10" -> arrayOf("One One One", "Two Two Two", "Three Three Three", "Four Four Four", "Five Five Five", "Six Six Six", "Seven Seven Seven", "Eight Eight Eight", "Nine Nine Nine", "Ten Ten Ten")
            "R and L Sounds" -> arrayOf("Red Red Red", "Led Led Led", "Right Right Right", "Light Light Light", "Road Road Road", "Load Road Road", "Pray Pray Pray", "Play Play Play", "Rice Rice Rice", "Lice Rice Rice", "Read Read Read", "Lead Lead Lead")
            "Short Sentences" -> arrayOf("How are you today?", "I am feeling well.", "The weather is nice.", "Thank you very much.", "Please open the door.", "I will try again.", "This is very good.", "Can you help me?")
            "TH Sound Practice" -> arrayOf("the the the", "this this this", "that that that", "three three three", "think think think", "thank thank thank", "mother mother mother", "father father father")
            "Complex Sentences" -> arrayOf("I would like to schedule an appointment.", "Could you please help me with this?", "The rehabilitation program is very helpful.", "I have been practicing every single day.", "I am trying to improve my speech step by step.", "The doctor advised me to practice slowly and clearly.", "Recording my voice helps me understand my mistakes.", "Consistent practice will improve my communication skills.")
            "Paragraph Reading" -> arrayOf("I wake up early. I drink water and eat breakfast. I start my day with a smile.", "I went to the market with my friend. We bought milk and fruits. It was a good day.", "I practice my speech every day. I speak clearly and slowly. This helps me improve.", "We planned a short trip. The weather was cool and pleasant. We enjoyed a lot.", "Helping others is a good habit. I speak kindly. Good words make people happy.")
            "Tongue Twisters" -> arrayOf("She sells seashells by the seashore.", "Peter Piper picked a peck of pickled peppers.", "Red lorry, yellow lorry.", "Betty bought butter but the butter was bitter.", "Fresh fried fish, fresh fried fish.")
            "Medical Terminology" -> arrayOf("rehabilitation", "therapy", "medication", "appointment", "diagnosis", "treatment", "recovery", "exercise")
            "Self Exercise" -> arrayOf("Choose your own topic and then speak atleast 3 minutes")
            else -> arrayOf("eat")
        }
    }

    private fun updateProgressUI(tvProgress: TextView, progressBar: ProgressBar, tvPercentage: TextView) {
        val currentItem = 1
        val percentage = ((currentItem.toFloat() / totalItems.toFloat()) * 100).toInt()
        
        tvProgress.text = "$currentItem / $totalItems"
        progressBar.progress = percentage
        tvPercentage.text = "$percentage%"
    }

    private fun setupBottomNavigation(
        home: LinearLayout, training: LinearLayout, progress: LinearLayout,
        schedule: LinearLayout, profile: LinearLayout
    ) {
        home.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        training.setOnClickListener {
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        progress.setOnClickListener {
            val intent = Intent(this, ProgressActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        schedule.setOnClickListener {
            val intent = Intent(this, PlanActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        profile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }
    }
}

package com.simats.speakwell

import android.Manifest
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.PracticeAttemptRequest
import com.simats.speakwell.api.models.PracticeAttemptResponse
import com.simats.speakwell.utils.NotificationHelper
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class PracticeActivity : AppCompatActivity() {
    
    private val RECORD_AUDIO_PERMISSION_CODE = 101
    private var isRecording = false
    private var isPaused = false
    private var isAnalyzing = false
    private var waveformAnimators = mutableListOf<ValueAnimator>()
    private var tts: TextToSpeech? = null
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    private var sessionId = java.util.UUID.randomUUID().toString()
    
    // Speech Recognition
    private var speechRecognizer: SpeechRecognizer? = null
    private var recognizedText: String = ""
    
    // Session Statistics
    private var sessionAccuracies = mutableListOf<Int>()
    private var secondsElapsed = 0
    private val timerHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private lateinit var timerRunnable: Runnable

    // Word list and progress tracking
    private lateinit var wordList: Array<String>
    private var currentWordIndex = 0
    private var currentItem = 1
    private var totalItems = 8
    private lateinit var exerciseName: String

    // UI Components
    private lateinit var btnTapToRecord: LinearLayout
    private lateinit var recordingUI: LinearLayout
    private lateinit var btnPause: LinearLayout
    private lateinit var btnStopFinish: LinearLayout
    private lateinit var tvPauseText: TextView
    private lateinit var tvInstructions: TextView
    private lateinit var analyzingPage: LinearLayout
    private lateinit var resultsPage: LinearLayout
    private lateinit var ivSpinner: ImageView
    private lateinit var tvScore: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var btnNextWord: LinearLayout
    private lateinit var tvNextWordText: TextView
    private lateinit var btnTryAgain: LinearLayout
    private lateinit var tvRecognitionResult: TextView
    private lateinit var tvLiveResult: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvLiveAccuracy: TextView
    
    // Exercise Complete Page components
    private lateinit var exerciseCompletePage: LinearLayout
    private lateinit var tvAvgAccuracy: TextView
    private lateinit var tvWordsPracticed: TextView
    private lateinit var btnBackToTraining: View
    private lateinit var btnPracticeAgain: View
    
    // Practice UI elements to hide during analysis
    private lateinit var tvPracticeLabel: TextView
    private lateinit var tvWord: TextView
    private lateinit var btnPlayExample: LinearLayout
    
    // Progress UI elements
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvPercentage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_practice)

        // Get data from Intent
        exerciseName = intent.getStringExtra("EXERCISE_NAME") ?: "Exercise"
        currentItem = intent.getIntExtra("CURRENT_ITEM", 1)
        totalItems = intent.getIntExtra("TOTAL_ITEMS", 8)
        
        // Get word list and current word index
        wordList = intent.getStringArrayExtra("WORD_LIST") ?: arrayOf("eat")
        currentWordIndex = intent.getIntExtra("CURRENT_WORD_INDEX", 0)

        // Initialize UI components
        val btnClose: ImageView = findViewById(R.id.btnClose)
        val tvExerciseTitle: TextView = findViewById(R.id.tvExerciseTitle)
        tvProgress = findViewById(R.id.tvProgress)
        progressBar = findViewById(R.id.progressBar)
        tvPercentage = findViewById(R.id.tvPercentage)
        tvWord = findViewById(R.id.tvWord)
        this.btnPlayExample = findViewById(R.id.btnPlayExample)
        
        btnTapToRecord = findViewById(R.id.btnTapToRecord)
        recordingUI = findViewById(R.id.recordingUI)
        btnPause = findViewById(R.id.btnPause)
        btnStopFinish = findViewById(R.id.btnStopFinish)
        tvPauseText = findViewById(R.id.tvPauseText)
        tvInstructions = findViewById(R.id.tvInstructions)
        analyzingPage = findViewById(R.id.analyzingPage)
        resultsPage = findViewById(R.id.resultsPage)
        ivSpinner = findViewById(R.id.ivSpinner)
        tvScore = findViewById(R.id.tvScore)
        tvFeedback = findViewById(R.id.tvFeedback)
        btnNextWord = findViewById(R.id.btnNextWord)
        tvNextWordText = btnNextWord.findViewById<TextView>(R.id.tvNextWordText)
        btnTryAgain = findViewById(R.id.btnTryAgain)
        tvPracticeLabel = findViewById(R.id.tvPracticeLabel)
        tvRecognitionResult = findViewById(R.id.tvRecognitionResult)
        tvLiveResult = findViewById(R.id.tvLiveResult)
        tvTimer = findViewById(R.id.tvTimer)
        tvLiveAccuracy = findViewById(R.id.tvLiveAccuracy)

        // Initialize Exercise Complete components (Simplified)
        btnBackToTraining = findViewById(R.id.btnBackToTraining)
        btnPracticeAgain = findViewById(R.id.btnPracticeAgain)

        // Initialize SpeechRecognizer
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            setupSpeechRecognizer()
        } else {
            Toast.makeText(this, "Speech recognition not available on this device", Toast.LENGTH_LONG).show()
        }

        // Set exercise title
        tvExerciseTitle.text = exerciseName

        // Set word to practice
        updateWordDisplay()

        // Special UI for Self Exercise
        if (exerciseName == "Self Exercise") {
            btnPlayExample.visibility = View.GONE
            tvPracticeLabel.text = "Goal:"
            tvWord.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 20f)
        }

        // Calculate and set progress
        updateProgress()

        // Initialize TextToSpeech
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        // Initialize Timer Runnable
        timerRunnable = object : Runnable {
            override fun run() {
                if (isRecording && !isPaused) {
                    secondsElapsed++
                    val minutes = secondsElapsed / 60
                    val secs = secondsElapsed % 60
                    tvTimer.text = String.format("%02d:%02d / 03:00", minutes, secs)
                    
                    if (exerciseName == "Self Exercise") {
                        val durationAccuracy = ((secondsElapsed.toFloat() / 180f) * 100).toInt().coerceIn(0, 100)
                        tvLiveAccuracy.visibility = android.view.View.VISIBLE
                        tvLiveAccuracy.text = "Current Accuracy: $durationAccuracy%"
                    }
                    
                    timerHandler.postDelayed(this, 1000)
                }
            }
        }

        // All click listeners with immediate sound
        btnClose.setOnClickListener {
            playClickSound()
            stopRecording()
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        btnPlayExample.setOnClickListener {
            playClickSound()
            val currentWord = wordList[currentWordIndex]
            tts?.speak(currentWord, TextToSpeech.QUEUE_FLUSH, null, null)
        }

        btnTapToRecord.setOnClickListener {
            playClickSound()
            if (checkRecordAudioPermission()) {
                // Permission already granted — start recording directly, no dialog needed
                startRecording()
            } else {
                // Permission not yet granted — show dialog only this once
                showMicrophonePermissionDialog()
            }
        }

        btnPause.setOnClickListener {
            playClickSound()
            togglePauseRecording()
        }

        btnStopFinish.setOnClickListener {
            // Set analyzing flag BEFORE stopping to catch results in onError/onResults
            isAnalyzing = true
            showAnalyzingOverlay()
            stopRecording()
            // playClickSound() moved inside stopRecording or after to avoid audio conflict
            playClickSound()
        }

        btnNextWord.setOnClickListener {
            playClickSound()
            handleNextWord()
        }

        btnTryAgain.setOnClickListener {
            playClickSound()
            handleTryAgain()
        }

        btnBackToTraining.setOnClickListener {
            playClickSound()
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        btnPracticeAgain.setOnClickListener {
            playClickSound()
            handlePracticeAgain()
        }

        // Bottom Navigation
        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        setupBottomNavigation(llNavHome, llNavTraining, llNavProgress, llNavSchedule, llNavProfile)
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                android.util.Log.d("PracticeActivity", "onReadyForSpeech")
            }
            override fun onBeginningOfSpeech() {
                android.util.Log.d("PracticeActivity", "onBeginningOfSpeech")
                isRecording = true
            }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                android.util.Log.d("PracticeActivity", "onEndOfSpeech")
                // Don't set isRecording = false here yet, wait for results or error
            }
            override fun onError(error: Int) {
                isRecording = false
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client side error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No match found"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognition service busy"
                    SpeechRecognizer.ERROR_SERVER -> "Server error"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                    11 -> "Server disconnected (Error 11)"
                    else -> "Unknown error: $error"
                }
                android.util.Log.e("PracticeActivity", "Speech recognition error: $errorMessage ($error)")
                
                if (error == 11 || error == SpeechRecognizer.ERROR_CLIENT) {
                    android.util.Log.d("PracticeActivity", "Fatal/Client mic error $error. Cleaning up.")
                    try {
                        speechRecognizer?.destroy()
                    } catch (e: Exception) {}
                    speechRecognizer = null
                }
                
                // If we are analyzing, move to results even on error
                if (isAnalyzing) {
                    runOnUiThread {
                        showResultsPage(recognizedText)
                        isAnalyzing = false
                    }
                    return // Skip the toast if we're transitioning to results
                }

                // If it's a serious error (not a timeout or lack of speech), show it to the user
                if (error != SpeechRecognizer.ERROR_NO_MATCH && error != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    runOnUiThread {
                        Toast.makeText(this@PracticeActivity, "Mic Note: $errorMessage", Toast.LENGTH_SHORT).show()
                    }
                }
                
                if (recognizedText.isEmpty()) {
                    recognizedText = "No speech detected. Please try again"
                }
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    // Pick the best candidate based on highest confidence (index 0)
                    val bestMatch = matches[0]
                    recognizedText = convertNumbersToWords(bestMatch)
                } else {
                    if (recognizedText.isEmpty()) {
                        recognizedText = "No speech detected. Please try again"
                    }
                }
                
                // If we are currently in the analyzing overlay, show results immediately
                if (isAnalyzing) {
                    showResultsPage(recognizedText)
                    isAnalyzing = false
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    // Pick the highest confidence candidate for partial results
                    val bestPartial = matches[0]
                    val partial = convertNumbersToWords(bestPartial)
                    recognizedText = partial // Update current text
                    
                    tvLiveResult.visibility = View.VISIBLE
                    tvLiveResult.text = partial

                    // Calculate and show dynamic accuracy separately (for non-Self Exercise)
                    if (exerciseName != "Self Exercise") {
                        val currentWord = wordList[currentWordIndex]
                        val dynamicAccuracy = calculateAccuracy(partial, currentWord)
                        
                        tvLiveAccuracy.visibility = View.VISIBLE
                        tvLiveAccuracy.text = "Current Accuracy: $dynamicAccuracy%"
                    }
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun showMicrophonePermissionDialog() {
        // Always show this dialog every time user wants to record
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Microphone Access")
            .setMessage("Allow SpeakWell to access your microphone to record your pronunciation?")
            .setPositiveButton("Allow") { _, _ ->
                // Check if system permission is granted
                if (checkRecordAudioPermission()) {
                    // Permission already granted, start recording
                    android.util.Log.d("PracticeActivity", "Permission already granted, starting recording")
                    startRecording()
                } else {
                    // Need to request system permission
                    android.util.Log.d("PracticeActivity", "Requesting system permission")
                    requestRecordAudioPermission()
                }
            }
            .setNegativeButton("Deny") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(this, "Microphone access is required to record", Toast.LENGTH_SHORT).show()
            }
            .setCancelable(false)
            .show()
    }

    private fun checkRecordAudioPermission(): Boolean {
        val hasPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        
        android.util.Log.d("PracticeActivity", "Check permission: $hasPermission")
        return hasPermission
    }

    private fun requestRecordAudioPermission() {
        android.util.Log.d("PracticeActivity", "Requesting microphone permission")
        
        // Check if we should show rationale
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)) {
            // Show explanation dialog
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Microphone Permission Required")
                .setMessage("This app needs microphone access to record your pronunciation for practice.")
                .setPositiveButton("Grant Permission") { _, _ ->
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.RECORD_AUDIO),
                        RECORD_AUDIO_PERMISSION_CODE
                    )
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                    Toast.makeText(this, "Microphone permission is required to record", Toast.LENGTH_SHORT).show()
                }
                .show()
        } else {
            // Request permission directly
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                RECORD_AUDIO_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        android.util.Log.d("PracticeActivity", "onRequestPermissionsResult called - requestCode: $requestCode")
        
        if (requestCode == RECORD_AUDIO_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                android.util.Log.d("PracticeActivity", "Permission GRANTED - starting recording")
                Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show()
                startRecording()
            } else {
                android.util.Log.d("PracticeActivity", "Permission DENIED")
                Toast.makeText(this, "Microphone permission is required to record", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun playClickSound() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
    }

    private fun startRecording() {
        try {
            // Hide tap to record button, show recording UI
            btnTapToRecord.visibility = View.GONE
            recordingUI.visibility = View.VISIBLE
            tvInstructions.visibility = View.GONE

            isRecording = true
            isPaused = false
            recognizedText = "" // Reset text

            // Reset all live labels before starting
            resetLiveLabels()

            // Show live result label manually as "Listening..."
            tvLiveResult.visibility = View.VISIBLE
            tvLiveResult.text = "Listening..."

            // Start Speech Recognition
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toString())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 10) // Increased candidates
                
                // Allow longer silences to prevent cutting off repeated words
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 3000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
                
                // Additional hint for literal recognition
                putExtra("android.speech.extra.DICTATION_MODE", true)
            }
            
            // Stable Reset: Cancel any ongoing session instead of destroying the whole service
            // Only recreate if the recognizer is null or has crashed
            if (speechRecognizer == null) {
                android.util.Log.d("PracticeActivity", "Initializing SpeechRecognizer")
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
                setupSpeechRecognizer()
            } else {
                // Cancel clears the state without forcing a binder disconnect
                speechRecognizer?.cancel()
            }
            
            speechRecognizer?.startListening(intent)

            // Start waveform animation
            startWaveformAnimation()

            // Start Timer for Self Exercise
            if (exerciseName == "Self Exercise") {
                tvTimer.visibility = View.VISIBLE
                if (!isPaused) { // Only reset if not resuming from real pause
                   // secondsElapsed = 0 // Uncomment if you want to reset on every tap
                }
                timerHandler.removeCallbacks(timerRunnable)
                timerHandler.post(timerRunnable)
            }

            Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to start recording", Toast.LENGTH_SHORT).show()
        }
    }

    private fun togglePauseRecording() {
        if (!isRecording && !isPaused) return

        if (isPaused) {
            // Resume
            isPaused = false
            isRecording = true
            tvPauseText.text = "Pause"
            
            // Restart mic
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toString())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            }
            speechRecognizer?.cancel()
            speechRecognizer?.startListening(intent)
            
            startWaveformAnimation()
            Toast.makeText(this, "Recording resumed", Toast.LENGTH_SHORT).show()
        } else {
            // Pause
            isPaused = true
            tvPauseText.text = "Resume"
            
            // Stop listening but don't finish
            speechRecognizer?.stopListening()
            
            stopWaveformAnimation()
            timerHandler.removeCallbacks(timerRunnable)
            Toast.makeText(this, "Recording paused", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopRecording() {
        if (isRecording) {
            isRecording = false
            isPaused = false
            stopWaveformAnimation()
            timerHandler.removeCallbacks(timerRunnable)
            
            // Only stop listening if we are still recording/listening
            try {
                // If speechRecognizer is null, it might have been destroyed in onError
                speechRecognizer?.stopListening()
                android.util.Log.d("PracticeActivity", "stopListening() called")
            } catch (e: Exception) {
                android.util.Log.e("PracticeActivity", "Error stopping listener: ${e.message}")
            }
        }
    }

    private fun startWaveformAnimation() {
        stopWaveformAnimation() // Clear any existing animations

        val waveViews = listOf(
            findViewById<View>(R.id.wave1),
            findViewById<View>(R.id.wave2),
            findViewById<View>(R.id.wave3),
            findViewById<View>(R.id.wave4),
            findViewById<View>(R.id.wave5),
            findViewById<View>(R.id.wave6),
            findViewById<View>(R.id.wave7),
            findViewById<View>(R.id.wave8),
            findViewById<View>(R.id.wave9),
            findViewById<View>(R.id.wave10),
            findViewById<View>(R.id.wave11),
            findViewById<View>(R.id.wave12)
        )

        waveViews.forEachIndexed { index, view ->
            val minHeight = 15
            val maxHeight = 50
            val duration = 300L + (index * 50L)

            val animator = ValueAnimator.ofInt(minHeight, maxHeight).apply {
                this.duration = duration
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                interpolator = AccelerateDecelerateInterpolator()
                
                addUpdateListener { animation ->
                    val height = animation.animatedValue as Int
                    val layoutParams = view.layoutParams
                    layoutParams.height = height
                    view.layoutParams = layoutParams
                }
                
                start()
            }
            
            waveformAnimators.add(animator)
        }
    }

    private fun stopWaveformAnimation() {
        waveformAnimators.forEach { it.cancel() }
        waveformAnimators.clear()
    }

    private fun showAnalyzingOverlay() {
        // Hide recording UI components
        recordingUI.visibility = View.GONE
        tvInstructions.visibility = View.GONE
        
        // Hide practice UI elements (word, label, play button)
        tvPracticeLabel.visibility = View.GONE
        tvWord.visibility = View.GONE
        btnPlayExample.visibility = View.GONE
        
        // Show analyzing page
        analyzingPage.visibility = View.VISIBLE
        
        // Start rotation animation
        val rotateAnimation = android.view.animation.AnimationUtils.loadAnimation(
            this,
            R.anim.rotate_animation
        )
        ivSpinner.startAnimation(rotateAnimation)
        
        // Set analyzing flag
        isAnalyzing = true
        
        // Fallback: If onResults doesn't trigger within 4 seconds, show results anyway
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (isAnalyzing) {
                android.util.Log.w("PracticeActivity", "Analyzing timeout: showing results with '$recognizedText'")
                showResultsPage(recognizedText)
                isAnalyzing = false
            }
        }, 4000)
    }

    private fun showResultsPage(finalText: String) {
        // Hide analyzing page if visible
        analyzingPage.visibility = View.GONE
        ivSpinner.clearAnimation()
        
        // Clean up the text
        val textToEvaluate = if (finalText.isNullOrEmpty() || 
            finalText == "No speech detected. Please try again" || 
            finalText == "Listening...") {
            ""
        } else {
            finalText
        }

        // Calculate actual accuracy
        val currentWord = wordList[currentWordIndex]
        val accuracy = if (textToEvaluate.isEmpty()) {
            0
        } else if (exerciseName == "Self Exercise") {
            ((secondsElapsed.toFloat() / 180f) * 100).toInt().coerceIn(0, 100)
        } else {
            calculateAccuracy(textToEvaluate, currentWord)
        }
        
        // Add to session accuracies
        sessionAccuracies.add(accuracy)
        
        // Display Accuracy: XX%
        tvScore.text = "Accuracy: $accuracy%"
        
        // Set feedback based on new accuracy tiers
        val tip = when {
            textToEvaluate.isEmpty() -> 
                "No speech detected. Please try again."
            accuracy >= 90 -> 
                "Outstanding performance! Your pronunciation is excellent. Keep maintaining this consistency."
            accuracy >= 80 -> 
                "Very good job! Minor pronunciation improvements will make it perfect."
            accuracy >= 70 -> 
                "Good attempt! Focus on clarity and stress on difficult words."
            accuracy >= 60 -> 
                "Fair effort. Try slowing down and pronouncing each word carefully."
            accuracy >= 50 -> 
                "Needs improvement. Practice word-by-word pronunciation."
            exerciseName == "Self Exercise" && secondsElapsed >= 180 ->
                "Amazing! You reached the 3-minute goal. Your fluency is improving!"
            exerciseName == "Self Exercise" ->
                "Good effort! You spoke for ${secondsElapsed/60}m ${secondsElapsed%60}s. Keep practicing to reach the 3-minute mark."
            else -> 
                "Keep practicing. Try repeating the sentence slowly and clearly."
        }
        
        tvFeedback.text = tip
        
        // Show recognition result clearly
        if (textToEvaluate.isNotEmpty()) {
            tvRecognitionResult.text = "You Said: $textToEvaluate"
        } else {
            tvRecognitionResult.text = "You Said: No speech detected"
        }
        
        // Save to backend
        saveAttemptToBackend(currentWord, accuracy, tip, textToEvaluate)
        
        // Check if this is the last word
        val isLastWord = (currentWordIndex >= wordList.size - 1)
        
        // Fallback UI check
        if (textToEvaluate.isEmpty()) {
            tvRecognitionResult.text = "You Said: No speech detected"
            tvScore.text = "Accuracy: 0%"
        }
        
        if (isLastWord) {
            // Change button to green "Finish Exercise"
            tvNextWordText.text = "Finish Exercise"
            btnNextWord.setBackgroundResource(R.drawable.bg_finish_button)
        } else {
            // Keep as "Next Word" with primary color
            tvNextWordText.text = "Next Word"
            btnNextWord.setBackgroundResource(R.drawable.bg_button_primary)
        }
        
        // Show results page
        resultsPage.visibility = View.VISIBLE
    }

    private fun handleNextWord() {
        // Move to next word
        currentWordIndex++
        
        // Check if we've completed all words
        if (currentWordIndex >= wordList.size) {
            showExerciseCompletePage()
            return
        }
        
        // Update current item for progress tracking
        currentItem = currentWordIndex + 1
        
        // Hide results page
        resultsPage.visibility = View.GONE
        
        // Show practice UI elements
        tvPracticeLabel.visibility = View.VISIBLE
        tvWord.visibility = View.VISIBLE
        btnPlayExample.visibility = View.VISIBLE
        
        // Show initial practice UI
        btnTapToRecord.visibility = View.VISIBLE
        tvInstructions.visibility = View.VISIBLE
        
        // Reset live labels
        resetLiveLabels()

        // Update word display and progress
        updateWordDisplay()
        updateProgress()
        
        Toast.makeText(this, "Moving to next word...", Toast.LENGTH_SHORT).show()
    }

    private fun handleTryAgain() {
        // Hide results page
        resultsPage.visibility = View.GONE
        
        // Show practice UI elements
        tvPracticeLabel.visibility = View.VISIBLE
        tvWord.visibility = View.VISIBLE
        if (exerciseName != "Self Exercise") {
            btnPlayExample.visibility = View.VISIBLE
        } else {
            btnPlayExample.visibility = View.GONE
        }

        resetLiveLabels()
        
        // Show initial practice UI to allow re-recording
        btnTapToRecord.visibility = View.VISIBLE
        tvInstructions.visibility = View.VISIBLE
        
        Toast.makeText(this, "Try recording again!", Toast.LENGTH_SHORT).show()
    }

    private fun handlePracticeAgain() {
        // Reset session data
        currentWordIndex = 0
        currentItem = 1
        sessionAccuracies.clear()
        sessionId = java.util.UUID.randomUUID().toString() // New session ID
        
        // Hide complete page
        exerciseCompletePage.visibility = View.GONE
        
        // Show practice UI elements
        tvPracticeLabel.visibility = View.VISIBLE
        tvWord.visibility = View.VISIBLE
        if (exerciseName != "Self Exercise") {
            btnPlayExample.visibility = View.VISIBLE
        } else {
            btnPlayExample.visibility = View.GONE
        }

        resetLiveLabels()
        
        // Reset display
        updateWordDisplay()
        updateProgress()
        
        // Show initial practice UI
        btnTapToRecord.visibility = View.VISIBLE
        tvInstructions.visibility = View.VISIBLE
        
        Toast.makeText(this, "Starting exercise again!", Toast.LENGTH_SHORT).show()
    }

    private fun resetLiveLabels() {
        // Reset timer for Self Exercise
        secondsElapsed = 0
        tvTimer.text = "00:00 / 03:00"
        tvTimer.visibility = View.GONE
        
        // Reset accuracy
        tvLiveAccuracy.visibility = View.GONE
        tvLiveAccuracy.text = "Current Accuracy: 0%"
        
        // Reset transcription
        tvLiveResult.visibility = View.GONE
        tvLiveResult.text = "Listening..."
        recognizedText = ""
    }

    private fun showExerciseCompletePage() {
        val intent = Intent(this, ExerciseCompleteActivity::class.java)
        intent.putExtra("SESSION_ID", sessionId)
        intent.putExtra("EXERCISE_NAME", exerciseName)
        intent.putExtra("WORD_LIST", wordList)
        intent.putExtra("TOTAL_ITEMS", totalItems)
        startActivity(intent)
        finish() // Close PracticeActivity
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
    
    private fun updateWordDisplay() {
        if (currentWordIndex < wordList.size) {
            val text = wordList[currentWordIndex]
            tvWord.text = text
            
            // Adjust text size based on length (e.g. for paragraphs)
            if (text.length > 30) {
                tvWord.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 20f)
            } else {
                tvWord.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 36f)
            }
        }
    }
    
    private fun updateProgress() {
        val percentage = ((currentItem.toFloat() / totalItems.toFloat()) * 100).toInt()
        tvProgress.text = "$currentItem / $totalItems"
        progressBar.progress = percentage
        tvPercentage.text = "$percentage%"
    }

    /**
     * Calculates accuracy percentage between recognized speech and target text.
     *
     * - Strips punctuation and lowercases both strings before comparing.
     * - Accuracy = (target words correctly spoken) / (total target words) * 100
     * - If user says every word in the target → 100%
     * - If one word is missing → proportional reduction (e.g. 9/10 = 90%)
     * - Extra words spoken beyond target do NOT penalize the score.
     */
    private fun calculateAccuracy(recognized: String, target: String): Int {
        // Normalize: lowercase + remove all punctuation
        fun normalize(text: String) = text
            .lowercase(Locale.getDefault())
            .replace(Regex("[^a-z0-9\\s]"), "")
            .trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }

        val targetWords    = normalize(target)
        val recognizedWords = normalize(recognized)

        if (targetWords.isEmpty()) return 0
        if (recognizedWords.isEmpty()) return 0

        // Count how many target words the user said (order-aware, each target word counted once)
        val recognizedQueue = recognizedWords.toMutableList()
        var matched = 0

        for (targetWord in targetWords) {
            val idx = recognizedQueue.indexOf(targetWord)
            if (idx != -1) {
                matched++
                recognizedQueue.removeAt(idx)
            }
        }

        val accuracy = (matched.toFloat() / targetWords.size.toFloat() * 100).toInt()
        return accuracy.coerceIn(0, 100)
    }

    /**
     * Helper function to convert digits into words (e.g., "111" -> "one one one").
     * This prevents Google Speech Recognition from auto-formatting numbers.
     */
    private fun convertNumbersToWords(input: String): String {
        return input.replace(Regex("\\b\\d+\\b")) { matchResult ->
            val numberString = matchResult.value
            val words = mutableListOf<String>()
            
            for (char in numberString) {
                val word = when (char) {
                    '0' -> "zero"
                    '1' -> "one"
                    '2' -> "two"
                    '3' -> "three"
                    '4' -> "four"
                    '5' -> "five"
                    '6' -> "six"
                    '7' -> "seven"
                    '8' -> "eight"
                    '9' -> "nine"
                    else -> char.toString()
                }
                words.add(word)
            }
            words.joinToString(" ")
        }
    }

    private fun saveAttemptToBackend(expected: String, accuracy: Int, tip: String, transcript: String) {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", android.content.Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)

        if (userId == -1) {
            android.util.Log.e("PracticeActivity", "User ID not found in SharedPreferences")
            return
        }

        val currentTime = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        
        val request = PracticeAttemptRequest(
            user_id = userId,
            session_id = sessionId!!,
            exercise_name = exerciseName ?: "General Practice",
            expected_sentence = expected,
            recognized_text = if (transcript.isEmpty()) "No speech detected" else transcript,
            accuracy = accuracy,
            feedback = tip,
            date_time = currentTime
        )

        RetrofitClient.instance.saveAttempt(request).enqueue(object : Callback<PracticeAttemptResponse> {
            override fun onResponse(call: Call<PracticeAttemptResponse>, response: Response<PracticeAttemptResponse>) {
                if (response.isSuccessful) {
                    android.util.Log.d("PracticeActivity", "Attempt saved successfully")
                    
                    val currentStreak = response.body()?.current_streak ?: 0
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
                                            NotificationHelper.createNotificationChannels(this@PracticeActivity)
                                            NotificationHelper.showStreakMilestone(this@PracticeActivity, currentStreak)
                                        }
                                    }
                                }

                                override fun onFailure(
                                    call: Call<com.simats.speakwell.api.models.NotificationPreferencesResponse>,
                                    t: Throwable
                                ) {
                                    android.util.Log.e("PracticeActivity", "Failed to fetch notification preferences: ${t.message}")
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
                                    android.util.Log.d("PracticeActivity", "Streak milestone logged: ${resp.body()?.status}")
                                }
                                override fun onFailure(
                                    call: retrofit2.Call<com.simats.speakwell.api.models.LogStreakMilestoneResponse>,
                                    t: Throwable
                                ) {
                                    android.util.Log.e("PracticeActivity", "Failed to log streak milestone: ${t.message}")
                                }
                            })
                        }
                    }
                } else {
                    android.util.Log.e("PracticeActivity", "Failed to save attempt: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<PracticeAttemptResponse>, t: Throwable) {
                android.util.Log.e("PracticeActivity", "Error saving attempt: ${t.message}")
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        // Release SpeechRecognizer
        speechRecognizer?.destroy()
        // Release TextToSpeech
        tts?.stop()
        tts?.shutdown()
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

package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class ChangePhoneNumberActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_phone_number)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        val tilNewPhoneNumber = findViewById<TextInputLayout>(R.id.tilNewPhoneNumber)
        val etNewPhoneNumber = findViewById<TextInputEditText>(R.id.etNewPhoneNumber)
        val btnUpdatePhoneNumber: MaterialButton = findViewById(R.id.btnUpdatePhoneNumber)

        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        val sharedPrf = getSharedPreferences("SpeakWellPrefs", android.content.Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)

        llBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        btnUpdatePhoneNumber.setOnClickListener {
            val newPhoneNumber = etNewPhoneNumber.text.toString().trim()

            if (newPhoneNumber.isEmpty()) {
                Toast.makeText(this, "Please enter a new phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPhoneNumber.length != 10) {
                Toast.makeText(this, "Phone number must be 10 digits only", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val firstChar = newPhoneNumber[0]
            if (firstChar in '0'..'5') {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userId == -1) {
                Toast.makeText(this, "User session error. Please login again.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Block if user enters their current phone number
            val currentPhone = sharedPrf.getString("pref_phone", "") ?: ""
            if (newPhoneNumber == currentPhone) {
                showPhoneError(tilNewPhoneNumber, "already registered")
                return@setOnClickListener
            }

            btnUpdatePhoneNumber.isEnabled = false
            Toast.makeText(this, "Updating phone number...", Toast.LENGTH_SHORT).show()

            val request = com.simats.speakwell.api.models.ChangePhoneRequest(userId, newPhoneNumber)
            com.simats.speakwell.api.RetrofitClient.instance.updatePhone(request).enqueue(object : retrofit2.Callback<com.simats.speakwell.api.models.ChangePhoneResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.speakwell.api.models.ChangePhoneResponse>, response: retrofit2.Response<com.simats.speakwell.api.models.ChangePhoneResponse>) {
                    btnUpdatePhoneNumber.isEnabled = true
                    if (response.isSuccessful && response.body() != null) {
                        val apiResponse = response.body()!!
                        if (apiResponse.status == "success") {
                            Toast.makeText(this@ChangePhoneNumberActivity, apiResponse.message, Toast.LENGTH_SHORT).show()
                            // Update stored phone number
                            val editor = sharedPrf.edit()
                            editor.putString("pref_phone", newPhoneNumber)
                            editor.apply()
                            finish()
                        } else {
                            // Server returned 200 but with error status (e.g. duplicate phone)
                            val msg = apiResponse.message ?: "Update failed"
                            showPhoneError(tilNewPhoneNumber, msg)
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        val errorMessage = if (errorBody != null) {
                            try {
                                val errorObj = com.google.gson.Gson().fromJson(errorBody, com.simats.speakwell.api.models.ChangePhoneResponse::class.java)
                                errorObj.message ?: "Update failed: ${response.code()}"
                            } catch (e: Exception) {
                                "Update failed: ${response.code()}"
                            }
                        } else {
                            "Update failed: ${response.code()}"
                        }
                        showPhoneError(tilNewPhoneNumber, errorMessage)
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.speakwell.api.models.ChangePhoneResponse>, t: Throwable) {
                    btnUpdatePhoneNumber.isEnabled = true
                    Toast.makeText(this@ChangePhoneNumberActivity, "Network error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
        }

        setupBottomNavigation(llNavHome, llNavTraining, llNavProgress, llNavSchedule, llNavProfile)
    }

    private fun showPhoneError(
        til: com.google.android.material.textfield.TextInputLayout,
        serverMessage: String
    ) {
        // Detect duplicate-phone errors from the server message
        val displayMessage = if (serverMessage.contains("already", ignoreCase = true) ||
            serverMessage.contains("exist", ignoreCase = true) ||
            serverMessage.contains("registered", ignoreCase = true) ||
            serverMessage.contains("duplicate", ignoreCase = true) ||
            serverMessage.contains("taken", ignoreCase = true)
        ) {
            "Phone number is already registered. Please use a different number."
        } else {
            serverMessage
        }

        // Show error inline on the input field
        til.error = displayMessage
        til.isErrorEnabled = true

        // Also show as toast for visibility
        Toast.makeText(this, displayMessage, Toast.LENGTH_LONG).show()

        // Clear the error when user starts editing
        til.editText?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                til.error = null
                til.isErrorEnabled = false
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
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

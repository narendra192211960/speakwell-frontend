package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.simats.speakwell.utils.setupPasswordToggle

class ChangePasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        val etOldPassword = findViewById<EditText>(R.id.etOldPassword)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        
        etOldPassword.setupPasswordToggle()
        etNewPassword.setupPasswordToggle()
        etConfirmPassword.setupPasswordToggle()
        val btnUpdatePassword: MaterialButton = findViewById(R.id.btnUpdatePassword)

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

        btnUpdatePassword.setOnClickListener {
            val oldPassword = etOldPassword.text.toString()
            val newPassword = etNewPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val hasUpperCase = newPassword.any { it.isUpperCase() }
            val hasNumber = newPassword.any { it.isDigit() }
            val hasSpecialChar = newPassword.any { !it.isLetterOrDigit() }

            if (newPassword.length < 8 || !hasUpperCase || !hasNumber || !hasSpecialChar) {
                Toast.makeText(this, "Password must be at least 8 characters long and include at least one uppercase letter, one number, and one special character.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (oldPassword == newPassword) {
                Toast.makeText(this, "New password cannot be same as old password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userId == -1) {
                Toast.makeText(this, "User session error. Please login again.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnUpdatePassword.isEnabled = false
            Toast.makeText(this, "Updating password...", Toast.LENGTH_SHORT).show()

            val request = com.simats.speakwell.api.models.ChangePasswordRequest(userId, oldPassword, newPassword)
            com.simats.speakwell.api.RetrofitClient.instance.changePassword(request).enqueue(object : retrofit2.Callback<com.simats.speakwell.api.models.ChangePasswordResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.speakwell.api.models.ChangePasswordResponse>, response: retrofit2.Response<com.simats.speakwell.api.models.ChangePasswordResponse>) {
                    btnUpdatePassword.isEnabled = true
                    if (response.isSuccessful && response.body() != null) {
                        val apiResponse = response.body()!!
                        Toast.makeText(this@ChangePasswordActivity, apiResponse.message, Toast.LENGTH_SHORT).show()
                        if (apiResponse.status == "success") {
                            finish()
                        }
                    } else {
                        Toast.makeText(this@ChangePasswordActivity, "Update failed", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.speakwell.api.models.ChangePasswordResponse>, t: Throwable) {
                    btnUpdatePassword.isEnabled = true
                    Toast.makeText(this@ChangePasswordActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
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

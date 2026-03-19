package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.ForgotPasswordRequest
import com.simats.speakwell.api.models.ForgotPasswordResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.text.Editable
import android.text.TextWatcher
import com.simats.speakwell.utils.ValidationUtils
import com.simats.speakwell.utils.setupPasswordToggle

class ResetPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        val email = intent.getStringExtra("EMAIL") ?: ""
        if (email.isEmpty()) {
            Toast.makeText(this, "Email is missing. Please restart the process.", Toast.LENGTH_SHORT).show()
            navigateToLogin()
            return
        }

        val etNewPassword: EditText = findViewById(R.id.etNewPassword)
        val etConfirmPassword: EditText = findViewById(R.id.etConfirmPassword)
        val btnResetPassword: Button = findViewById(R.id.btnResetPassword)
        val btnBackToLogin: Button = findViewById(R.id.btnBackToLogin)
        val ivBack: ImageButton = findViewById(R.id.ivBack)
        
        etNewPassword.setupPasswordToggle()
        etConfirmPassword.setupPasswordToggle()

        btnResetPassword.setOnClickListener {
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            var isValid = true

            val hasUpperCase = newPassword.any { it.isUpperCase() }
            val hasNumber = newPassword.any { it.isDigit() }
            val hasSpecialChar = newPassword.any { !it.isLetterOrDigit() }

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "must enter all required fields", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (newPassword.isEmpty()) {
                etNewPassword.error = "New password is required"
                isValid = false
            } else if (newPassword.length < 8 || !hasUpperCase || !hasNumber || !hasSpecialChar) {
                etNewPassword.error = "Password must be at least 8 characters long and include at least one uppercase letter, one number, and one special character."
                isValid = false
            }

            if (confirmPassword.isEmpty()) {
                etConfirmPassword.error = "Confirm password is required"
                isValid = false
            } else if (confirmPassword != newPassword) {
                etConfirmPassword.error = "Passwords do not match"
                isValid = false
            }

            if (isValid) {
                btnResetPassword.isEnabled = false
                Toast.makeText(this, "Resetting password...", Toast.LENGTH_SHORT).show()

                val request = ForgotPasswordRequest(email, newPassword)
                RetrofitClient.instance.forgotPassword(request).enqueue(object : Callback<ForgotPasswordResponse> {
                    override fun onResponse(call: Call<ForgotPasswordResponse>, response: Response<ForgotPasswordResponse>) {
                        btnResetPassword.isEnabled = true
                        if (response.isSuccessful && response.body() != null) {
                            val forgotResponse = response.body()!!
                            if (forgotResponse.status == "success") {
                                Toast.makeText(this@ResetPasswordActivity, forgotResponse.message, Toast.LENGTH_LONG).show()
                                navigateToLogin()
                            } else {
                                Toast.makeText(this@ResetPasswordActivity, forgotResponse.message, Toast.LENGTH_LONG).show()
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            val errorMessage = try {
                                val errorObj = com.google.gson.Gson().fromJson(errorBody, ForgotPasswordResponse::class.java)
                                errorObj.message
                            } catch (e: Exception) {
                                "Reset failed: ${response.code()}"
                            }
                            Toast.makeText(this@ResetPasswordActivity, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<ForgotPasswordResponse>, t: Throwable) {
                        btnResetPassword.isEnabled = true
                        Toast.makeText(this@ResetPasswordActivity, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
            }
        }

        btnBackToLogin.setOnClickListener { navigateToLogin() }
        ivBack.setOnClickListener { navigateToLogin() }

        // Real-time email validation removed as email is verified via OTP
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        finish()
    }
}

package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.SignUpRequest
import com.simats.speakwell.api.models.SignUpResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.text.Editable
import android.text.TextWatcher
import com.simats.speakwell.utils.ValidationUtils
import com.simats.speakwell.utils.NetworkErrorUtils
import com.simats.speakwell.utils.setupPasswordToggle

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        var isEmailVerified = false

        val ivBack: android.widget.ImageButton = findViewById(R.id.ivBack)
        val llTabLogin: LinearLayout = findViewById(R.id.llTabLogin)
        val tvLoginLink: android.widget.TextView = findViewById(R.id.tvLoginLink)
        val btnCreateAccount: Button = findViewById(R.id.btnCreateAccount)

        val etFullName: android.widget.EditText = findViewById(R.id.etFullName)
        val etEmail: android.widget.EditText = findViewById(R.id.etEmail)
        val etPassword: android.widget.EditText = findViewById(R.id.etPassword)
        val etConfirmPassword: android.widget.EditText = findViewById(R.id.etConfirmPassword)
        val etPhoneNumber: android.widget.EditText = findViewById(R.id.etPhoneNumber)
        val etAge: android.widget.EditText = findViewById(R.id.etAge)
        
        // OTP UI bindings
        val btnGenerateOtp: Button = findViewById(R.id.btnGenerateOtp)
        val llOtpSection: LinearLayout = findViewById(R.id.llOtpSection)
        val etOtp: android.widget.EditText = findViewById(R.id.etOtp)
        val btnVerifyOtp: Button = findViewById(R.id.btnVerifyOtp)
        val tvOtpTimer: android.widget.TextView = findViewById(R.id.tvOtpTimer)
        val btnResendOtp: android.widget.TextView = findViewById(R.id.btnResendOtp)

        etPassword.setupPasswordToggle()
        etConfirmPassword.setupPasswordToggle()

        fun setRegistrationFieldsEnabled(enabled: Boolean) {
            etPassword.isEnabled = enabled
            etConfirmPassword.isEnabled = enabled
            etPhoneNumber.isEnabled = enabled
            etAge.isEnabled = enabled
            btnCreateAccount.isEnabled = enabled
        }
        
        // Fields now enabled initially
        // setRegistrationFieldsEnabled(false)

        var countDownTimer: android.os.CountDownTimer? = null

        fun startOtpTimer() {
            btnResendOtp.isEnabled = false
            btnResendOtp.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.text_muted))
            countDownTimer?.cancel()
            countDownTimer = object : android.os.CountDownTimer(300000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val minutes = (millisUntilFinished / 1000) / 60
                    val seconds = (millisUntilFinished / 1000) % 60
                    tvOtpTimer.text = String.format("%02d:%02d", minutes, seconds)
                    
                    if (millisUntilFinished <= 270000) { // 30 seconds passed
                        btnResendOtp.isEnabled = true
                        btnResendOtp.setTextColor(androidx.core.content.ContextCompat.getColor(this@SignUpActivity, R.color.primary_light))
                    }
                }

                override fun onFinish() {
                    tvOtpTimer.text = "00:00"
                    btnResendOtp.isEnabled = true
                    btnResendOtp.setTextColor(androidx.core.content.ContextCompat.getColor(this@SignUpActivity, R.color.primary_light))
                }
            }.start()
        }

        btnGenerateOtp.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                etEmail.error = "Email Address is required"
                return@setOnClickListener
            }
            if (!ValidationUtils.isValidEmail(email)) {
                etEmail.error = "Invalid email format"
                return@setOnClickListener
            }

            btnGenerateOtp.isEnabled = false
            Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show()

            val request = com.simats.speakwell.api.models.SendOtpRequest(email)
            RetrofitClient.instance.sendOtp(request).enqueue(object : Callback<com.simats.speakwell.api.models.SendOtpResponse> {
                override fun onResponse(call: Call<com.simats.speakwell.api.models.SendOtpResponse>, response: Response<com.simats.speakwell.api.models.SendOtpResponse>) {
                    btnGenerateOtp.isEnabled = true
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status == "success") {
                            Toast.makeText(this@SignUpActivity, "OTP sent successfully", Toast.LENGTH_SHORT).show()
                            llOtpSection.visibility = android.view.View.VISIBLE
                            etEmail.isEnabled = false
                            btnGenerateOtp.visibility = android.view.View.GONE
                            startOtpTimer()
                        } else {
                            val msg = body?.message ?: "Failed to send OTP"
                            Toast.makeText(this@SignUpActivity, msg, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        var msg = "Failed to send OTP"
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            try {
                                val errorObj = com.google.gson.Gson().fromJson(errorBody, com.simats.speakwell.api.models.SendOtpResponse::class.java)
                                if (errorObj?.message != null) {
                                    msg = errorObj.message
                                }
                            } catch (e: Exception) {
                                // ignore
                            }
                        }
                        Toast.makeText(this@SignUpActivity, msg, Toast.LENGTH_LONG).show()
                    }
                }
                override fun onFailure(call: Call<com.simats.speakwell.api.models.SendOtpResponse>, t: Throwable) {
                    btnGenerateOtp.isEnabled = true
                    val msg = NetworkErrorUtils.getReadableError(t)
                    Toast.makeText(this@SignUpActivity, msg, Toast.LENGTH_LONG).show()
                }
            })
        }

        btnResendOtp.setOnClickListener {
            btnGenerateOtp.performClick()
        }

        btnVerifyOtp.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val otp = etOtp.text.toString().trim()

            if (otp.length != 6) {
                etOtp.error = "Enter 6-digit OTP"
                return@setOnClickListener
            }

            btnVerifyOtp.isEnabled = false
            val request = com.simats.speakwell.api.models.VerifyOtpRequest(email, otp)
            RetrofitClient.instance.verifyOtp(request).enqueue(object : Callback<com.simats.speakwell.api.models.VerifyOtpResponse> {
                override fun onResponse(call: Call<com.simats.speakwell.api.models.VerifyOtpResponse>, response: Response<com.simats.speakwell.api.models.VerifyOtpResponse>) {
                    btnVerifyOtp.isEnabled = true
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status == "success") {
                            Toast.makeText(this@SignUpActivity, "OTP Verified Successfully", Toast.LENGTH_SHORT).show()
                            countDownTimer?.cancel()
                            tvOtpTimer.visibility = android.view.View.GONE
                            btnResendOtp.visibility = android.view.View.GONE
                            etOtp.isEnabled = false
                            btnVerifyOtp.visibility = android.view.View.GONE
                            
                            // Enable the rest of the form
                            isEmailVerified = true
                            setRegistrationFieldsEnabled(true)
                        } else {
                            val msg = body?.message ?: "Incorrect OTP. Please try again."
                            etOtp.error = msg
                            Toast.makeText(this@SignUpActivity, msg, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        var msg = "Incorrect OTP. Please try again."
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            try {
                                val errorObj = com.google.gson.Gson().fromJson(errorBody, com.simats.speakwell.api.models.VerifyOtpResponse::class.java)
                                if (errorObj?.message != null) {
                                    msg = errorObj.message
                                }
                            } catch (e: Exception) {
                                // ignore
                            }
                        }
                        etOtp.error = msg
                        Toast.makeText(this@SignUpActivity, msg, Toast.LENGTH_LONG).show()
                    }
                }
                override fun onFailure(call: Call<com.simats.speakwell.api.models.VerifyOtpResponse>, t: Throwable) {
                    btnVerifyOtp.isEnabled = true
                    val msg = NetworkErrorUtils.getReadableError(t)
                    Toast.makeText(this@SignUpActivity, msg, Toast.LENGTH_LONG).show()
                }
            })
        }

        ivBack.setOnClickListener {
            // LoginActivity is already on the back stack — just pop back to it
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        llTabLogin.setOnClickListener {
            // LoginActivity is already on the back stack — just pop back to it
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        tvLoginLink.setOnClickListener {
            // LoginActivity is already on the back stack — just pop back to it
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        btnCreateAccount.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()
            val phoneNumber = etPhoneNumber.text.toString().trim()
            val age = etAge.text.toString().trim()

            var isValid = true

            // Clear previous errors
            etFullName.error = null
            etEmail.error = null
            etPassword.error = null
            etConfirmPassword.error = null
            etPhoneNumber.error = null
            etAge.error = null

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || phoneNumber.isEmpty() || age.isEmpty()) {
                Toast.makeText(this, "must enter all required fields", Toast.LENGTH_SHORT).show()
                isValid = false
            } else if (!isEmailVerified) {
                Toast.makeText(this, "please verify your email", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (fullName.isEmpty()) {
                etFullName.error = "Full Name is required"
                isValid = false
            }
            if (email.isEmpty()) {
                etEmail.error = "Email Address is required"
                isValid = false
            } else if (!ValidationUtils.isValidEmail(email)) {
                etEmail.error = "Invalid email format. Please enter a valid email address"
                isValid = false
            }
            val hasUpperCase = password.any { it.isUpperCase() }
            val hasNumber = password.any { it.isDigit() }
            val hasSpecialChar = password.any { !it.isLetterOrDigit() }

            if (password.isEmpty()) {
                etPassword.error = "Password is required"
                isValid = false
            } else if (password.length < 8 || !hasUpperCase || !hasNumber || !hasSpecialChar) {
                etPassword.error = "Password must be at least 8 characters long and include at least one uppercase letter, one number, and one special character."
                isValid = false
            }
            if (confirmPassword.isEmpty()) {
                etConfirmPassword.error = "Confirm Password is required"
                isValid = false
            } else if (password != confirmPassword) {
                etConfirmPassword.error = "Passwords do not match."
                isValid = false
            }
            if (phoneNumber.isEmpty()) {
                etPhoneNumber.error = "Phone Number is required"
                isValid = false
            } else if (phoneNumber.length != 10) {
                etPhoneNumber.error = "Phone Number must be 10 digits"
                isValid = false
            } else {
                val firstChar = phoneNumber[0]
                if (firstChar !in '6'..'9') {
                    etPhoneNumber.error = "Enter a valid Indian mobile number"
                    isValid = false
                }
            }
            if (age.isEmpty()) {
                etAge.error = "Age is required"
                isValid = false
            }

            if (isValid) {
                // Disable button to prevent multiple clicks
                btnCreateAccount.isEnabled = false
                Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show()

                // Create request object (matching your Python server's keys)
                val signUpRequest = SignUpRequest(fullName, email, password, phoneNumber, age)

                // Make API call
                RetrofitClient.instance.signUp(signUpRequest).enqueue(object : Callback<SignUpResponse> {
                    override fun onResponse(call: Call<SignUpResponse>, response: Response<SignUpResponse>) {
                        btnCreateAccount.isEnabled = true
                        if (response.isSuccessful && response.body() != null) {
                            val signUpResponse = response.body()!!
                            if (signUpResponse.status == "success") {
                                Toast.makeText(this@SignUpActivity, signUpResponse.message, Toast.LENGTH_LONG).show()
                                // Navigate back to LoginActivity
                                val intent = Intent(this@SignUpActivity, LoginActivity::class.java)
                                startActivity(intent)
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                                finish()
                            } else {
                                Toast.makeText(this@SignUpActivity, signUpResponse.message, Toast.LENGTH_LONG).show()
                            }
                        } else {
                            // Parse error message from server
                            val errorBody = response.errorBody()?.string()
                            val errorMessage = if (errorBody != null) {
                                try {
                                    val errorObj = com.google.gson.Gson().fromJson(errorBody, SignUpResponse::class.java)
                                    errorObj.message
                                } catch (e: Exception) {
                                    "Sign up failed: ${response.code()}"
                                }
                            } else {
                                "Sign up failed: ${response.code()}"
                            }
                            Toast.makeText(this@SignUpActivity, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<SignUpResponse>, t: Throwable) {
                        btnCreateAccount.isEnabled = true
                        val errorMsg = NetworkErrorUtils.getReadableError(t)
                        Toast.makeText(this@SignUpActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                })
            }
        }

        // Real-time email validation
        etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val email = s.toString().trim()
                if (email.isNotEmpty() && !ValidationUtils.isValidEmail(email)) {
                    etEmail.error = "Invalid email format. Please enter a valid email address"
                } else {
                    etEmail.error = null
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}

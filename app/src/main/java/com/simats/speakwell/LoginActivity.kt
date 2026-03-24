package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.LoginRequest
import com.simats.speakwell.api.models.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.text.Editable
import android.text.TextWatcher
import com.simats.speakwell.utils.ValidationUtils
import com.simats.speakwell.utils.NetworkErrorUtils
import com.simats.speakwell.utils.setupPasswordToggle

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btnLogin: Button = findViewById(R.id.btnLogin)
        val tvForgotPassword: TextView = findViewById(R.id.tvForgotPassword)
        val tvTabSignUp: TextView = findViewById(R.id.tvTabSignUp)
        val tvSignUpLink: TextView = findViewById(R.id.tvSignUpLink)

        val etEmail: EditText = findViewById(R.id.etEmail)
        val etPassword: EditText = findViewById(R.id.etPassword)
        
        etPassword.setupPasswordToggle()

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            var isValid = true

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "must enter all required fields", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (email.isEmpty()) {
                etEmail.error = "Email Address is required"
                isValid = false
            } else if (!ValidationUtils.isValidEmail(email)) {
                etEmail.error = "Invalid email format. Please enter a valid email address"
                isValid = false
            }
            if (password.isEmpty()) {
                etPassword.error = "Password is required"
                isValid = false
            }

            if (isValid) {
                // Disable button to prevent multiple clicks
                btnLogin.isEnabled = false
                Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show()

                // Create request object
                val loginRequest = LoginRequest(email, password)

                // Make API call
                RetrofitClient.instance.login(loginRequest).enqueue(object : Callback<LoginResponse> {
                    override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                        btnLogin.isEnabled = true
                        if (response.isSuccessful && response.body() != null) {
                            val loginResponse = response.body()!!
                            if (loginResponse.status == "success") {
                                Toast.makeText(this@LoginActivity, loginResponse.message, Toast.LENGTH_SHORT).show()
                                
                                // Save user data for PersonalInfoActivity
                                val sharedPrf = getSharedPreferences("SpeakWellPrefs", android.content.Context.MODE_PRIVATE)
                                val editor = sharedPrf.edit()
                                loginResponse.user?.let { user ->
                                    editor.putInt("pref_id", user.id)
                                    editor.putString("pref_name", user.name)
                                    editor.putString("pref_email", user.email)
                                    editor.putString("pref_phone", user.phone)
                                    editor.putString("pref_age", user.age)
                                    editor.putString("pref_profile_picture", user.profile_picture)
                                    editor.apply()
                                }

                                // Navigate to SubscriptionActivity after login
                                val intent = Intent(this@LoginActivity, SubscriptionActivity::class.java)
                                startActivity(intent)
                                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                                finish()
                            } else {
                                Toast.makeText(this@LoginActivity, loginResponse.message, Toast.LENGTH_LONG).show()
                            }
                        } else {
                            // Parse error message from server
                            val errorBody = response.errorBody()?.string()
                            val errorMessage = if (errorBody != null) {
                                try {
                                    val errorObj = com.google.gson.Gson().fromJson(errorBody, LoginResponse::class.java)
                                    errorObj.message
                                } catch (e: Exception) {
                                    "Login failed: ${response.code()}"
                                }
                            } else {
                                "Login failed: ${response.code()}"
                            }
                            Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                        btnLogin.isEnabled = true
                        val errorMsg = NetworkErrorUtils.getReadableError(t)
                        Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                })
            }
        }

        tvForgotPassword.setOnClickListener {
            // Navigate to Forgot Password screen
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }


        tvTabSignUp.setOnClickListener {
            // Navigate to Sign Up screen — do NOT finish() so back returns to Login
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        tvSignUpLink.setOnClickListener {
            // Navigate to Sign Up screen — do NOT finish() so back returns to Login
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }

        // Clear error as user types and show real-time validation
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

        etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                etPassword.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}

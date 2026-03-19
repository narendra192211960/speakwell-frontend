package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.SendOtpRequest
import com.simats.speakwell.api.models.SendOtpResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.simats.speakwell.utils.ValidationUtils
import com.simats.speakwell.utils.NetworkErrorUtils

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val etEmail: EditText = findViewById(R.id.etEmail)
        val btnSendOtp: Button = findViewById(R.id.btnSendOtp)
        val btnBackToLogin: Button = findViewById(R.id.btnBackToLogin)
        val ivBack: ImageButton = findViewById(R.id.ivBack)

        btnSendOtp.setOnClickListener {
            val email = etEmail.text.toString().trim()

            if (email.isEmpty()) {
                etEmail.error = "Email Address is required"
                return@setOnClickListener
            }
            if (!ValidationUtils.isValidEmail(email)) {
                etEmail.error = "Invalid email format. Please enter a valid email address"
                return@setOnClickListener
            }

            btnSendOtp.isEnabled = false
            Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show()

            val request = SendOtpRequest(email, "forgot_password")
            RetrofitClient.instance.sendOtp(request).enqueue(object : Callback<SendOtpResponse> {
                override fun onResponse(call: Call<SendOtpResponse>, response: Response<SendOtpResponse>) {
                    btnSendOtp.isEnabled = true
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status == "success") {
                            Toast.makeText(this@ForgotPasswordActivity, "OTP sent successfully", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@ForgotPasswordActivity, OtpVerificationActivity::class.java)
                            intent.putExtra("EMAIL", email)
                            startActivity(intent)
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                        } else {
                            // Backend returned HTTP 200 but status is not "success" (e.g., Email is not registered)
                            val msg = body?.message ?: "Failed to send OTP"
                            Toast.makeText(this@ForgotPasswordActivity, msg, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        // Backend returned a non-200 HTTP code
                        var msg = "Failed to send OTP"
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            try {
                                val errorObj = com.google.gson.Gson().fromJson(errorBody, SendOtpResponse::class.java)
                                if (errorObj?.message != null) {
                                    msg = errorObj.message
                                }
                            } catch (e: Exception) {
                                // ignore
                            }
                        }
                        Toast.makeText(this@ForgotPasswordActivity, msg, Toast.LENGTH_LONG).show()
                    }
                }
                
                override fun onFailure(call: Call<SendOtpResponse>, t: Throwable) {
                    btnSendOtp.isEnabled = true
                    val msg = NetworkErrorUtils.getReadableError(t)
                    Toast.makeText(this@ForgotPasswordActivity, msg, Toast.LENGTH_LONG).show()
                }
            })
        }

        btnBackToLogin.setOnClickListener { navigateToLogin() }
        ivBack.setOnClickListener { navigateToLogin() }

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
    
    // Back navigation should just close this activity if it was launched properly, 
    // but better to explicitly navigate to login to be safe depending on intent flags.
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // Clear task so we don't build up backstack
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        finish()
    }
}

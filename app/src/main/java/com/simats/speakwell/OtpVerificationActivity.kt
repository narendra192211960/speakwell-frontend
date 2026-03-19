package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.SendOtpRequest
import com.simats.speakwell.api.models.SendOtpResponse
import com.simats.speakwell.api.models.VerifyOtpRequest
import com.simats.speakwell.api.models.VerifyOtpResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.simats.speakwell.utils.NetworkErrorUtils

class OtpVerificationActivity : AppCompatActivity() {

    private var countDownTimer: CountDownTimer? = null
    private var attempts = 0
    private val MAX_ATTEMPTS = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        val email = intent.getStringExtra("EMAIL") ?: ""
        if (email.isEmpty()) {
            Toast.makeText(this, "Email is missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val tvEmailDisplay: TextView = findViewById(R.id.tvEmailDisplay)
        val etOtp: EditText = findViewById(R.id.etOtp)
        val btnVerifyOtp: Button = findViewById(R.id.btnVerifyOtp)
        val btnResendOtp: TextView = findViewById(R.id.btnResendOtp)
        val tvOtpTimer: TextView = findViewById(R.id.tvOtpTimer)
        val ivBack: ImageButton = findViewById(R.id.ivBack)

        tvEmailDisplay.text = email

        fun startOtpTimer() {
            btnResendOtp.isEnabled = false
            btnResendOtp.setTextColor(ContextCompat.getColor(this, R.color.text_muted))
            countDownTimer?.cancel()
            
            // 60 seconds timer
            countDownTimer = object : CountDownTimer(60000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val seconds = (millisUntilFinished / 1000) % 60
                    tvOtpTimer.text = String.format("00:%02d", seconds)
                }

                override fun onFinish() {
                    tvOtpTimer.text = "00:00"
                    btnResendOtp.isEnabled = true
                    btnResendOtp.setTextColor(ContextCompat.getColor(this@OtpVerificationActivity, R.color.primary_light))
                }
            }.start()
        }

        startOtpTimer()

        btnResendOtp.setOnClickListener {
            btnResendOtp.isEnabled = false
            Toast.makeText(this, "Resending OTP...", Toast.LENGTH_SHORT).show()

            val request = SendOtpRequest(email, "forgot_password")
            RetrofitClient.instance.sendOtp(request).enqueue(object : Callback<SendOtpResponse> {
                override fun onResponse(call: Call<SendOtpResponse>, response: Response<SendOtpResponse>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status == "success") {
                            Toast.makeText(this@OtpVerificationActivity, "OTP resent successfully", Toast.LENGTH_SHORT).show()
                            startOtpTimer()
                        } else {
                            btnResendOtp.isEnabled = true
                            val msg = body?.message ?: "Failed to resend OTP"
                            Toast.makeText(this@OtpVerificationActivity, msg, Toast.LENGTH_LONG).show()
                        }
                    } else {
                        btnResendOtp.isEnabled = true
                        var msg = "Failed to resend OTP"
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
                        Toast.makeText(this@OtpVerificationActivity, msg, Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<SendOtpResponse>, t: Throwable) {
                    btnResendOtp.isEnabled = true
                    val msg = NetworkErrorUtils.getReadableError(t)
                    Toast.makeText(this@OtpVerificationActivity, msg, Toast.LENGTH_LONG).show()
                }
            })
        }

        btnVerifyOtp.setOnClickListener {
            val otp = etOtp.text.toString().trim()

            if (otp.length != 6) {
                etOtp.error = "Enter 6-digit OTP"
                return@setOnClickListener
            }
            
            if (attempts >= MAX_ATTEMPTS) {
                Toast.makeText(this, "Maximum attempts reached. Please request a new OTP.", Toast.LENGTH_LONG).show()
                etOtp.isEnabled = false
                btnVerifyOtp.isEnabled = false
                return@setOnClickListener
            }

            btnVerifyOtp.isEnabled = false
            val request = VerifyOtpRequest(email, otp)
            RetrofitClient.instance.verifyOtp(request).enqueue(object : Callback<VerifyOtpResponse> {
                override fun onResponse(call: Call<VerifyOtpResponse>, response: Response<VerifyOtpResponse>) {
                    btnVerifyOtp.isEnabled = true
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status == "success") {
                            Toast.makeText(this@OtpVerificationActivity, "OTP Verified Successfully", Toast.LENGTH_SHORT).show()
                            countDownTimer?.cancel()
                            
                            val intent = Intent(this@OtpVerificationActivity, ResetPasswordActivity::class.java)
                            intent.putExtra("EMAIL", email)
                            startActivity(intent)
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                            finish()
                        } else {
                            attempts++
                            val remaining = MAX_ATTEMPTS - attempts
                            val msg = body?.message ?: "Invalid OTP."
                            etOtp.error = "Invalid OTP. $remaining attempts remaining."
                            Toast.makeText(this@OtpVerificationActivity, "$msg ($remaining attempts remaining)", Toast.LENGTH_LONG).show()
                            
                            if (attempts >= MAX_ATTEMPTS) {
                                etOtp.isEnabled = false
                                btnVerifyOtp.isEnabled = false
                                Toast.makeText(this@OtpVerificationActivity, "Maximum attempts reached. Please request a new OTP.", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        attempts++
                        val remaining = MAX_ATTEMPTS - attempts
                        var msg = "Invalid OTP."
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            try {
                                val errorObj = com.google.gson.Gson().fromJson(errorBody, VerifyOtpResponse::class.java)
                                if (errorObj?.message != null) {
                                    msg = errorObj.message
                                }
                            } catch (e: Exception) {
                                // ignore
                            }
                        }
                        etOtp.error = "Invalid OTP. $remaining attempts remaining."
                        Toast.makeText(this@OtpVerificationActivity, "$msg ($remaining attempts remaining)", Toast.LENGTH_LONG).show()
                        
                        if (attempts >= MAX_ATTEMPTS) {
                            etOtp.isEnabled = false
                            btnVerifyOtp.isEnabled = false
                            Toast.makeText(this@OtpVerificationActivity, "Maximum attempts reached. Please request a new OTP.", Toast.LENGTH_LONG).show()
                        }
                    }
                }

                override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                    btnVerifyOtp.isEnabled = true
                    val msg = NetworkErrorUtils.getReadableError(t)
                    Toast.makeText(this@OtpVerificationActivity, msg, Toast.LENGTH_LONG).show()
                }
            })
        }

        ivBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}

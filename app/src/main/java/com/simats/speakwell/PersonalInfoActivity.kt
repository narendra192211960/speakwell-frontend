package com.simats.speakwell

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import android.app.AlertDialog
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.UpdateProfileRequest
import com.simats.speakwell.api.models.UpdateProfileResponse
import com.simats.speakwell.api.models.GetProfileResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.text.Editable
import android.text.TextWatcher
import com.simats.speakwell.utils.ValidationUtils

class PersonalInfoActivity : AppCompatActivity() {

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            try {
                ivBigProfilePic.setImageBitmap(bitmap)
                
                val tempFile = File(cacheDir, "profile_pic_${System.currentTimeMillis()}.jpg")
                val out = FileOutputStream(tempFile)
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
                out.flush()
                out.close()
                uploadFile(tempFile)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to process photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                ivBigProfilePic.setImageURI(uri)
                
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                val tempFile = File(cacheDir, "profile_pic_${System.currentTimeMillis()}.jpg")
                val out = FileOutputStream(tempFile)
                inputStream?.copyTo(out)
                out.close()
                inputStream?.close()
                uploadFile(tempFile)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to get image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            takePhotoLauncher.launch(null)
        } else {
            Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    private lateinit var ivBigProfilePic: ImageView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAge: EditText
    private lateinit var btnSave: Button
    private lateinit var tvEditToggle: TextView
    private lateinit var ivAgeMinus: ImageView
    private lateinit var ivAgePlus: ImageView
    private lateinit var llEmailArea: LinearLayout
    private lateinit var llPhoneArea: LinearLayout
    
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_info)

        // Initialize Views
        ivBigProfilePic = findViewById(R.id.ivBigProfilePic)
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etAge = findViewById(R.id.etAge)
        btnSave = findViewById(R.id.btnSave)
        tvEditToggle = findViewById(R.id.tvEditToggle)
        ivAgeMinus = findViewById(R.id.ivAgeMinus)
        ivAgePlus = findViewById(R.id.ivAgePlus)
        llEmailArea = findViewById(R.id.llEmailArea)
        llPhoneArea = findViewById(R.id.llPhoneArea)

        val llBack: LinearLayout = findViewById(R.id.llBack)
        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        // Load saved values
        loadPersonalInformation()

        val cvEditProfilePic: androidx.cardview.widget.CardView = findViewById(R.id.cvEditProfilePic)

        // Set Click Listeners
        cvEditProfilePic.setOnClickListener {
            val sharedPrf = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
            val profilePicUrl = sharedPrf.getString("pref_profile_picture", null)
            val options = if (profilePicUrl.isNullOrEmpty()) {
                arrayOf("Take Photo", "Choose from Gallery")
            } else {
                arrayOf("Take Photo", "Choose from Gallery", "Remove Photo")
            }
            
            AlertDialog.Builder(this)
                .setTitle("Profile Options")
                .setItems(options) { _, which ->
                    val selection = options[which]
                    when (selection) {
                        "Take Photo" -> {
                            if (androidx.core.content.ContextCompat.checkSelfPermission(this@PersonalInfoActivity, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                takePhotoLauncher.launch(null)
                            } else {
                                requestCameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        }
                        "Choose from Gallery" -> pickGalleryLauncher.launch("image/*")
                        "Remove Photo" -> removeProfilePicture()
                    }
                }
                .show()
        }

        tvEditToggle.setOnClickListener {
            toggleEditMode()
        }

        btnSave.setOnClickListener {
            saveAllInformation()
        }

        ivAgeMinus.setOnClickListener {
            adjustAge(-1)
        }

        ivAgePlus.setOnClickListener {
            adjustAge(1)
        }

        llBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Real-time email validation
        etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isEditMode) {
                    val email = s.toString().trim()
                    if (email.isNotEmpty() && !ValidationUtils.isValidEmail(email)) {
                        etEmail.error = "Invalid email format. Please enter a valid email address"
                    } else {
                        etEmail.error = null
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        setupBottomNavigation(llNavHome, llNavTraining, llNavProgress, llNavSchedule, llNavProfile)
    }

    private fun toggleEditMode() {
        isEditMode = !isEditMode
        
        val cvEditProfilePic: androidx.cardview.widget.CardView = findViewById(R.id.cvEditProfilePic)
        if (isEditMode) {
            // Enter Edit Mode
            enableFields(true)
            tvEditToggle.text = "Cancel"
            btnSave.visibility = View.VISIBLE
            ivAgeMinus.visibility = View.VISIBLE
            ivAgePlus.visibility = View.VISIBLE
            cvEditProfilePic.visibility = View.VISIBLE
        } else {
            // Exit Edit Mode (Cancel)
            enableFields(false)
            tvEditToggle.text = "Edit"
            btnSave.visibility = View.GONE
            ivAgeMinus.visibility = View.GONE
            ivAgePlus.visibility = View.GONE
            cvEditProfilePic.visibility = View.GONE
            loadPersonalInformation() // Reset to last saved state
        }
    }

    private fun enableFields(enable: Boolean) {
        etName.isEnabled = enable
        etEmail.isEnabled = false
        etPhone.isEnabled = false
        etAge.isEnabled = enable

        if (enable) {
            // Edit Mode: restricted fields turn gray
            llEmailArea.setBackgroundColor(android.graphics.Color.parseColor("#E2E8F0"))
            llPhoneArea.setBackgroundColor(android.graphics.Color.parseColor("#E2E8F0"))
        } else {
            // Normal Mode: reset background
            llEmailArea.setBackgroundColor(android.graphics.Color.parseColor("#F8FAFC"))
            llPhoneArea.setBackgroundColor(android.graphics.Color.parseColor("#F8FAFC"))
        }
    }

    private fun saveAllInformation() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val age = etAge.text.toString().trim()

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_SHORT).show()
            return
        }

        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.error = "Invalid email format. Please enter a valid email address"
            return
        }

        // Phone Validation (Indian standard)
        if (phone.isNotEmpty()) {
            if (phone.length != 10) {
                etPhone.error = "Phone Number must be 10 digits"
                return
            }
            if (phone[0] !in '6'..'9') {
                etPhone.error = "Enter a valid Indian mobile number"
                return
            }
        }

        val sharedPref = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("pref_id", -1)

        // Disable UI during save
        btnSave.isEnabled = false
        Toast.makeText(this, "Updating profile...", Toast.LENGTH_SHORT).show()

        val updateRequest = UpdateProfileRequest(
            userId = if (userId != -1) userId else null,
            name = name,
            email = email,
            phoneNumber = phone,
            age = age
        )

        RetrofitClient.instance.updateProfile(updateRequest).enqueue(object : Callback<UpdateProfileResponse> {
            override fun onResponse(call: Call<UpdateProfileResponse>, response: Response<UpdateProfileResponse>) {
                btnSave.isEnabled = true
                if (response.isSuccessful && response.body() != null) {
                    val updateResponse = response.body()!!
                    if (updateResponse.status == "success") {
                        // Success! Update local storage
                        val sharedPref = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("pref_name", name)
                            putString("pref_email", email)
                            putString("pref_phone", phone)
                            putString("pref_age", age)
                            apply()
                        }

                        Toast.makeText(this@PersonalInfoActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                        
                        // Switch back to read-only mode
                        isEditMode = false
                        enableFields(false)
                        tvEditToggle.text = "Edit"
                        btnSave.visibility = View.GONE
                        ivAgeMinus.visibility = View.GONE
                        ivAgePlus.visibility = View.GONE
                        findViewById<androidx.cardview.widget.CardView>(R.id.cvEditProfilePic).visibility = View.GONE
                    } else {
                        Toast.makeText(this@PersonalInfoActivity, updateResponse.message, Toast.LENGTH_LONG).show()
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = if (errorBody != null) {
                        try {
                            val errorObj = com.google.gson.Gson().fromJson(errorBody, UpdateProfileResponse::class.java)
                            errorObj.message
                        } catch (e: Exception) {
                            "Update failed: ${response.code()}"
                        }
                    } else {
                        "Update failed: ${response.code()}"
                    }
                    Toast.makeText(this@PersonalInfoActivity, errorMessage, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<UpdateProfileResponse>, t: Throwable) {
                btnSave.isEnabled = true
                Toast.makeText(this@PersonalInfoActivity, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun adjustAge(amount: Int) {
        val currentAgeStr = etAge.text.toString().trim()
        val currentAge = currentAgeStr.toIntOrNull() ?: 0
        val newAge = (currentAge + amount).coerceIn(0, 120)
        etAge.setText(newAge.toString())
    }

    private fun loadPersonalInformation() {
        val sharedPref = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        etName.setText(sharedPref.getString("pref_name", ""))
        etEmail.setText(sharedPref.getString("pref_email", ""))
        
        val phone = sharedPref.getString("pref_phone", "")
        etPhone.setText(phone)
        
        val age = sharedPref.getString("pref_age", "")
        etAge.setText(age)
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

    override fun onResume() {
        super.onResume()
        updateProfileImage()
        syncUserProfile()
    }

    private fun syncUserProfile() {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)
        if (userId == -1) return

        RetrofitClient.instance.getProfile(userId).enqueue(object : Callback<GetProfileResponse> {
            override fun onResponse(call: Call<GetProfileResponse>, response: Response<GetProfileResponse>) {
                val body = response.body()
                if (response.isSuccessful && body?.status == "success" && body.user != null) {
                    val user = body.user
                    // Update local storage with fresh data
                    with(sharedPrf.edit()) {
                        putString("pref_name", user.name)
                        putString("pref_email", user.email)
                        putString("pref_phone", user.phone_number ?: "")
                        putString("pref_age", user.age ?: "")
                        if (user.profile_picture != null) {
                            putString("pref_profile_picture", user.profile_picture)
                        } else {
                            remove("pref_profile_picture")
                        }
                        apply()
                    }
                    // Only refresh UI if we are NOT in edit mode
                    if (!isEditMode) {
                        loadPersonalInformation()
                        updateProfileImage()
                    }
                }
            }
            override fun onFailure(call: Call<GetProfileResponse>, t: Throwable) {
                // Silently fail if network is down
            }
        })
    }

    private fun updateProfileImage() {
        if (::ivBigProfilePic.isInitialized) {
            com.simats.speakwell.utils.ProfileImageLoader.loadProfileImage(this, ivBigProfilePic)
        }
    }

    private fun removeProfilePicture() {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)
        if (userId == -1) return

        Toast.makeText(this, "Removing photo...", Toast.LENGTH_SHORT).show()
        val request = com.simats.speakwell.api.models.RemoveProfilePictureRequest(userId)
        
        RetrofitClient.instance.removeProfilePicture(request).enqueue(object : Callback<com.simats.speakwell.api.models.RemoveProfilePictureResponse> {
            override fun onResponse(call: Call<com.simats.speakwell.api.models.RemoveProfilePictureResponse>, response: Response<com.simats.speakwell.api.models.RemoveProfilePictureResponse>) {
                val body = response.body()
                if (response.isSuccessful && body?.status == "success") {
                    sharedPrf.edit().remove("pref_profile_picture").apply()
                    updateProfileImage()
                    Toast.makeText(this@PersonalInfoActivity, "Profile picture removed", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@PersonalInfoActivity, "Failed to remove photo: ${body?.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.simats.speakwell.api.models.RemoveProfilePictureResponse>, t: Throwable) {
                Toast.makeText(this@PersonalInfoActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun uploadFile(file: File) {
        val sharedPrf = getSharedPreferences("SpeakWellPrefs", Context.MODE_PRIVATE)
        val userId = sharedPrf.getInt("pref_id", -1)
        if (userId == -1) return

        Toast.makeText(this, "Uploading photo...", Toast.LENGTH_SHORT).show()
        val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val multipartBody = MultipartBody.Part.createFormData("image", file.name, requestBody)
        val userIdBody = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        RetrofitClient.instance.uploadProfilePicture(userIdBody, multipartBody).enqueue(object : Callback<com.simats.speakwell.api.models.UploadProfilePictureResponse> {
            override fun onResponse(call: Call<com.simats.speakwell.api.models.UploadProfilePictureResponse>, response: Response<com.simats.speakwell.api.models.UploadProfilePictureResponse>) {
                val body = response.body()
                if (response.isSuccessful && body?.status == "success" && body.profile_picture_url != null) {
                    val url = body.profile_picture_url.replace("0.0.0.0", "10.196.124.173")
                    sharedPrf.edit().putString("pref_profile_picture", url).commit()
                    
                    // Clear the image view first to avoid showing the old local image if Glide takes a moment
                    ivBigProfilePic.setImageDrawable(null)
                    updateProfileImage()
                    
                    Toast.makeText(this@PersonalInfoActivity, "Profile picture updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@PersonalInfoActivity, "Failed to upload: ${body?.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.simats.speakwell.api.models.UploadProfilePictureResponse>, t: Throwable) {
                Toast.makeText(this@PersonalInfoActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

package com.simats.speakwell

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.CalendarView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.button.MaterialButton
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.simats.speakwell.api.RetrofitClient
import com.simats.speakwell.api.models.ScheduleRequest
import com.simats.speakwell.api.models.ScheduleResponse
import com.simats.speakwell.api.models.ScheduledSession
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class PlanActivity : AppCompatActivity() {

    private lateinit var tvCurrentTime: TextView
    private lateinit var tvCurrentDate: TextView
    private lateinit var calendarView: CalendarView
    private lateinit var chipGroupTimeSlots: com.google.android.material.chip.ChipGroup
    private lateinit var llUpcomingSessions: LinearLayout
    private lateinit var tvNoSessions: TextView
    private var selectedDate: Calendar = Calendar.getInstance()
    private var selectedTime: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var lastFetchedSessions: List<ScheduledSession> = emptyList()
    
    // Define available time slots (hourly from 8 AM to 8 PM)
    private val timeSlots = listOf(
        "08:00 AM", "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
        "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM",
        "06:00 PM", "07:00 PM", "08:00 PM"
    )

    private val clockRunnable = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plan)

        tvCurrentTime = findViewById(R.id.tvCurrentTime)
        tvCurrentDate = findViewById(R.id.tvCurrentDate)
        calendarView = findViewById(R.id.calendarView)
        chipGroupTimeSlots = findViewById(R.id.chipGroupTimeSlots)
        llUpcomingSessions = findViewById(R.id.llUpcomingSessions)
        tvNoSessions = findViewById(R.id.tvNoSessions)

        // Load upcoming sessions
        loadUpcomingSessions()

        // Initialize clock
        updateClock()
        handler.post(clockRunnable)

        // Set min date to today to disable past dates
        calendarView.minDate = System.currentTimeMillis()

        // Generate initial time slots
        generateTimeSlots()

        // Handle Calendar selection
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate.set(year, month, dayOfMonth)
            val sdf = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault())
            val formattedDate = sdf.format(selectedDate.time)
            Toast.makeText(this, "Selected: $formattedDate", Toast.LENGTH_SHORT).show()
            
            // Re-generate/update time slots based on selected date
            generateTimeSlots()
        }

        val llNavHome: LinearLayout = findViewById(R.id.llNavHome)
        val llNavTraining: LinearLayout = findViewById(R.id.llNavTraining)
        val llNavProgress: LinearLayout = findViewById(R.id.llNavProgress)
        val llNavSchedule: LinearLayout = findViewById(R.id.llNavSchedule)
        val llNavProfile: LinearLayout = findViewById(R.id.llNavProfile)

        val btnSaveSchedule: MaterialButton = findViewById(R.id.btnSaveSchedule)

        llNavHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavTraining.setOnClickListener {
            val intent = Intent(this, TrainingActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavProgress.setOnClickListener {
            val intent = Intent(this, ProgressActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        llNavSchedule.setOnClickListener {
            // Already on Schedule
        }

        llNavProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        btnSaveSchedule.setOnClickListener {
            if (selectedTime != null) {
                saveSchedule(selectedTime!!)
            } else {
                Toast.makeText(this, "Please select a time slot first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateSelectedTime(time: String) {
        selectedTime = time
        Toast.makeText(this, "Selected: $time", Toast.LENGTH_SHORT).show()
    }

    private fun saveSchedule(time: String) {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val dateStr = sdf.format(selectedDate.time)
        
        val sharedPreferences = getSharedPreferences("SpeakWellPrefs", MODE_PRIVATE)
        val userId = sharedPreferences.getInt("pref_id", -1)
        
        if (userId <= 0) {
            Toast.makeText(this, "Session expired. Please logout and login again.", Toast.LENGTH_LONG).show()
            return
        }

        // Final validation for past date/time before sending
        val now = Calendar.getInstance()
        val selectedDateTime = Calendar.getInstance().apply {
            this.time = selectedDate.time
            val timeCal = parseTime(time)
            if (timeCal != null) {
                set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                set(Calendar.SECOND, 0)
            }
        }

        if (selectedDateTime.before(now)) {
            Toast.makeText(this, "You cannot schedule a session in the past.", Toast.LENGTH_LONG).show()
            return
        }

        val request = ScheduleRequest(userId, dateStr, time)
        
        RetrofitClient.instance.saveSchedule(request).enqueue(object : Callback<ScheduleResponse> {
            override fun onResponse(call: Call<ScheduleResponse>, response: Response<ScheduleResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.status == "success") {
                        Toast.makeText(this@PlanActivity, body.message, Toast.LENGTH_LONG).show()
                        loadUpcomingSessions()
                    } else {
                        Toast.makeText(this@PlanActivity, body.message, Toast.LENGTH_SHORT).show()
                    }
                } else if (response.code() == 409) {
                    Toast.makeText(this@PlanActivity, "This session is already scheduled please select different session", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@PlanActivity, "Scheduling failed. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ScheduleResponse>, t: Throwable) {
                Toast.makeText(this@PlanActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun loadUpcomingSessions() {
        val sharedPreferences = getSharedPreferences("SpeakWellPrefs", MODE_PRIVATE)
        val userId = sharedPreferences.getInt("pref_id", -1)
        if (userId <= 0) return

        RetrofitClient.instance.getSchedules(userId).enqueue(object : Callback<ScheduleResponse> {
            override fun onResponse(call: Call<ScheduleResponse>, response: Response<ScheduleResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    lastFetchedSessions = response.body()!!.schedules ?: emptyList()
                    displaySessions(lastFetchedSessions)
                }
            }
            override fun onFailure(call: Call<ScheduleResponse>, t: Throwable) {
                // Silent fail
            }
        })
    }

    private fun displaySessions(sessions: List<ScheduledSession>) {
        llUpcomingSessions.removeAllViews()
        
        // Filter out expired sessions for real-time cleanup
        val now = Calendar.getInstance()
        val upcomingSessions = sessions.filter { session ->
            val sessionTime = parseDateTime(session.date, session.time)
            sessionTime == null || sessionTime.after(now)
        }

        if (upcomingSessions.isEmpty()) {
            tvNoSessions.visibility = View.VISIBLE
        } else {
            tvNoSessions.visibility = View.GONE
            for (session in upcomingSessions) {
                val sessionView = layoutInflater.inflate(R.layout.item_upcoming_session, llUpcomingSessions, false)
                val tvDate = sessionView.findViewById<TextView>(R.id.tvSessionDate)
                val tvTime = sessionView.findViewById<TextView>(R.id.tvSessionTime)
                val btnDelete = sessionView.findViewById<ImageView>(R.id.btnDeleteSession)
                
                tvDate.text = session.date
                tvTime.text = session.time
                
                btnDelete.setOnClickListener {
                    deleteSession(session.id)
                }

                llUpcomingSessions.addView(sessionView)
            }
        }
    }

    private fun deleteSession(scheduleId: Int) {
        val sharedPreferences = getSharedPreferences("SpeakWellPrefs", MODE_PRIVATE)
        val userId = sharedPreferences.getInt("pref_id", -1)
        if (userId <= 0) return

        val request = mapOf("id" to scheduleId, "user_id" to userId)

        RetrofitClient.instance.deleteSchedule(request).enqueue(object : Callback<ScheduleResponse> {
            override fun onResponse(call: Call<ScheduleResponse>, response: Response<ScheduleResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@PlanActivity, "Session cancelled", Toast.LENGTH_SHORT).show()
                    loadUpcomingSessions()
                }
            }
            override fun onFailure(call: Call<ScheduleResponse>, t: Throwable) {
                Toast.makeText(this@PlanActivity, "Failed to cancel session", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun generateTimeSlots() {
        chipGroupTimeSlots.removeAllViews()
        val now = Calendar.getInstance()
        val isToday = isSameDay(selectedDate, now)

        for (slot in timeSlots) {
            val chip = com.google.android.material.chip.Chip(this).apply {
                text = slot
                isCheckable = true
                isClickable = true
                setChipBackgroundColorResource(R.color.selector_chip_background)
                setChipStrokeColorResource(R.color.primary_light)
                setChipStrokeWidth(2f)
                setTextColor(getColorStateList(R.color.selector_chip_text))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        updateSelectedTime(slot)
                    }
                }
            }

            // Logic to disable past time slots if today is selected
            if (isToday) {
                val slotTime = parseTime(slot)
                if (slotTime != null) {
                    val slotCalendar = Calendar.getInstance().apply {
                        time = now.time
                        set(Calendar.HOUR_OF_DAY, slotTime.get(Calendar.HOUR_OF_DAY))
                        set(Calendar.MINUTE, slotTime.get(Calendar.MINUTE))
                    }
                    if (slotCalendar.before(now)) {
                        chip.apply {
                            isEnabled = false
                            alpha = 0.3f
                            setTextColor(getColor(R.color.text_muted))
                        }
                    }
                }
            }

            // Persistence logic: Automatically select the chip if it matches selectedTime and is enabled
            if (chip.isEnabled && slot == selectedTime) {
                chip.isChecked = true
            } else if (!chip.isEnabled && slot == selectedTime) {
                // If it was selected but now it's disabled (e.g. switched to 'Today' and time passed), reset it
                selectedTime = null
            }

            chipGroupTimeSlots.addView(chip)
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun parseTime(timeStr: String): Calendar? {
        return try {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val date = sdf.parse(timeStr)
            val cal = Calendar.getInstance()
            if (date != null) cal.time = date
            cal
        } catch (e: Exception) {
            null
        }
    }

    private fun parseDateTime(dateStr: String, timeStr: String): Calendar? {
        return try {
            val sdf = SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault())
            val date = sdf.parse("$dateStr $timeStr")
            val cal = Calendar.getInstance()
            if (date != null) cal.time = date
            cal
        } catch (e: Exception) {
            null
        }
    }

    private fun updateClock() {
        val now = Calendar.getInstance()
        val timeSdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
        val dateSdf = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault())
        
        tvCurrentTime.text = timeSdf.format(now.time)
        tvCurrentDate.text = dateSdf.format(now.time)

        // Periodically refresh the list to remove sessions as they pass
        if (now.get(Calendar.SECOND) == 0 && lastFetchedSessions.isNotEmpty()) {
            displaySessions(lastFetchedSessions)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(clockRunnable)
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .setHour(hour)
            .setMinute(minute)
            .setTitleText("Select Custom Time")
            .setInputMode(MaterialTimePicker.INPUT_MODE_KEYBOARD)
            .build()

        picker.addOnPositiveButtonClickListener {
            val selectedHour = picker.hour
            val selectedMinute = picker.minute
            
            val amPm = if (selectedHour < 12) "AM" else "PM"
            val hour12 = when {
                selectedHour == 0 -> 12
                selectedHour > 12 -> selectedHour - 12
                else -> selectedHour
            }
            val time = String.format("%02d:%02d %s", hour12, selectedMinute, amPm)
            updateSelectedTime(time)
        }

        picker.show(supportFragmentManager, "MATERIAL_TIME_PICKER")
    }

    override fun onResume() {
        super.onResume()
        updateProfileIcons()
    }

    private fun updateProfileIcons() {
        // Removed dynamic ProfileImageLoader as the user wants the Settings icon to persist
    }
}

package com.simats.speakwell.api

import com.simats.speakwell.api.models.ForgotPasswordRequest
import com.simats.speakwell.api.models.ForgotPasswordResponse
import com.simats.speakwell.api.models.LoginRequest
import com.simats.speakwell.api.models.LoginResponse
import com.simats.speakwell.api.models.PracticeAttemptRequest
import com.simats.speakwell.api.models.PracticeAttemptResponse
import com.simats.speakwell.api.models.SignUpRequest
import com.simats.speakwell.api.models.SignUpResponse
import com.simats.speakwell.api.models.ChangePasswordRequest
import com.simats.speakwell.api.models.ChangePasswordResponse
import com.simats.speakwell.api.models.ChangePhoneRequest
import com.simats.speakwell.api.models.ChangePhoneResponse
import com.simats.speakwell.api.models.UpdateProfileRequest
import com.simats.speakwell.api.models.UpdateProfileResponse
import com.simats.speakwell.api.models.ScheduleRequest
import com.simats.speakwell.api.models.ScheduleResponse
import com.simats.speakwell.api.models.ProgressResponse
import com.simats.speakwell.api.models.SessionSummaryResponse
import com.simats.speakwell.api.models.NotificationPreferencesResponse
import com.simats.speakwell.api.models.UpdateNotificationPreferencesRequest
import com.simats.speakwell.api.models.UpdateNotificationPreferencesResponse
import com.simats.speakwell.api.models.AchievementResponse
import com.simats.speakwell.api.models.ExerciseContentResponse
import com.simats.speakwell.api.models.SendOtpRequest
import com.simats.speakwell.api.models.SendOtpResponse
import com.simats.speakwell.api.models.VerifyOtpRequest
import com.simats.speakwell.api.models.VerifyOtpResponse
import com.simats.speakwell.api.models.LogStreakMilestoneRequest
import com.simats.speakwell.api.models.LogStreakMilestoneResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Multipart
import retrofit2.http.Part
import com.simats.speakwell.api.models.UploadProfilePictureResponse
import com.simats.speakwell.api.models.GetProfileResponse

interface ApiService {
    @POST("send_otp")
    fun sendOtp(@Body request: SendOtpRequest): Call<SendOtpResponse>

    @POST("verify_otp")
    fun verifyOtp(@Body request: VerifyOtpRequest): Call<VerifyOtpResponse>

    @POST("signup")
    fun signUp(@Body request: SignUpRequest): Call<SignUpResponse>

    @POST("login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("update_profile")
    fun updateProfile(@Body request: UpdateProfileRequest): Call<UpdateProfileResponse>

    @retrofit2.http.GET("get_profile/{user_id}")
    fun getProfile(@retrofit2.http.Path("user_id") userId: Int): Call<GetProfileResponse>

    @POST("change_password")
    fun changePassword(@Body request: ChangePasswordRequest): Call<ChangePasswordResponse>

    @POST("update_phone")
    fun updatePhone(@Body request: ChangePhoneRequest): Call<ChangePhoneResponse>

    @POST("forgot_password")
    fun forgotPassword(@Body request: ForgotPasswordRequest): Call<ForgotPasswordResponse>

    @POST("save_attempt")
    fun saveAttempt(@Body request: PracticeAttemptRequest): Call<PracticeAttemptResponse>

    @retrofit2.http.GET("get_progress/{user_id}")
    fun getProgress(@retrofit2.http.Path("user_id") userId: Int): Call<ProgressResponse>

    @POST("save_schedule")
    fun saveSchedule(@Body request: ScheduleRequest): Call<ScheduleResponse>

    @retrofit2.http.GET("get_schedules/{user_id}")
    fun getSchedules(@retrofit2.http.Path("user_id") userId: Int): Call<ScheduleResponse>

    @POST("delete_schedule")
    fun deleteSchedule(@Body request: Map<String, Int>): Call<ScheduleResponse>

    @retrofit2.http.GET("get_session_summary/{session_id}")
    fun getSessionSummary(@retrofit2.http.Path("session_id") sessionId: String): Call<SessionSummaryResponse>

    @retrofit2.http.GET("get_notification_preferences/{user_id}")
    fun getNotificationPreferences(@retrofit2.http.Path("user_id") userId: Int): Call<NotificationPreferencesResponse>

    @POST("update_notification_preferences")
    fun updateNotificationPreferences(@Body request: UpdateNotificationPreferencesRequest): Call<UpdateNotificationPreferencesResponse>

    @retrofit2.http.GET("get_achievements/{user_id}")
    fun getAchievements(@retrofit2.http.Path("user_id") userId: Int): Call<AchievementResponse>
    
    @retrofit2.http.GET("get_exercises")
    fun getExercises(): Call<ExerciseContentResponse>

    @retrofit2.http.GET("get_exercise_stats/{user_id}")
    fun getExerciseStats(@retrofit2.http.Path("user_id") userId: Int): Call<com.simats.speakwell.api.models.ExerciseStatsResponse>

    @Multipart
    @POST("upload_profile_picture")
    fun uploadProfilePicture(
        @Part("user_id") userId: RequestBody,
        @Part image: MultipartBody.Part
    ): Call<UploadProfilePictureResponse>

    @POST("remove_profile_picture")
    fun removeProfilePicture(@Body request: com.simats.speakwell.api.models.RemoveProfilePictureRequest): Call<com.simats.speakwell.api.models.RemoveProfilePictureResponse>

    @POST("log_streak_milestone")
    fun logStreakMilestone(@Body request: LogStreakMilestoneRequest): Call<LogStreakMilestoneResponse>
}

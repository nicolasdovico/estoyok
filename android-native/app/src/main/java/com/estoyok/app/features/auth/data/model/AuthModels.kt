package com.estoyok.app.features.auth.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("email_verified_at") val emailVerifiedAt: String?,
    @SerializedName("is_premium") val isPremium: Boolean,
    @SerializedName("has_premium_access") val hasPremiumAccess: Boolean? = false,
    @SerializedName("has_used_trial") val hasUsedTrial: Boolean? = false,
    @SerializedName("subscription_provider") val subscriptionProvider: String? = null,
    @SerializedName("checkin_interval_hours") val checkinIntervalHours: Int,
    @SerializedName("allow_sms_whatsapp_checkin") val allowSmsWhatsappCheckin: Boolean,
    @SerializedName("notify_self_whatsapp_on_inactivity") val notifySelfWhatsappOnInactivity: Boolean? = false,
    @SerializedName("quiet_hours_enabled") val quietHoursEnabled: Boolean? = false,
    @SerializedName("quiet_hours_start") val quietHoursStart: String? = "22:00",
    @SerializedName("quiet_hours_end") val quietHoursEnd: String? = "08:00",
    @SerializedName("wifi_checkin_enabled") val wifiCheckinEnabled: Boolean? = false,
    @SerializedName("safe_wifi_ssid") val safeWifiSsid: String? = null,
    @SerializedName("sensor_checkin_enabled") val sensorCheckinEnabled: Boolean? = false,
    @SerializedName("proximity_alerts_enabled") val proximityAlertsEnabled: Boolean? = true,
    @SerializedName("wifi_auto_checkin_enabled") val wifiAutoCheckinEnabled: Boolean? = false,
    @SerializedName("share_contact_responses") val shareContactResponses: Boolean? = true,
    @SerializedName("last_check_in_at") val lastCheckInAt: String?,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("disclaimer_accepted_at") val disclaimerAcceptedAt: String? = null,
    @SerializedName("current_location") val currentLocation: com.estoyok.app.features.tracking.data.model.MemberLocationDto? = null,
    @SerializedName("created_at") val createdAt: String
) {
    val isUserPremium: Boolean
        get() = isPremium || (hasPremiumAccess == true)

    val isWifiAutoCheckinActive: Boolean
        get() = (wifiCheckinEnabled == true) || (wifiAutoCheckinEnabled == true)
}

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("device_name") val deviceName: String = "android",
    @SerializedName("device_uuid") val deviceUuid: String? = null,
    @SerializedName("platform") val platform: String = "android"
)

data class GoogleLoginRequest(
    @SerializedName("id_token") val idToken: String,
    @SerializedName("device_name") val deviceName: String = "android",
    @SerializedName("device_uuid") val deviceUuid: String? = null,
    @SerializedName("platform") val platform: String = "android"
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    @SerializedName("phone") val phone: String? = null
)

data class VerifyEmailRequest(
    @SerializedName("email") val email: String,
    @SerializedName("code") val code: String
)

data class ResendOtpRequest(
    @SerializedName("email") val email: String
)

data class AuthResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto
)

data class MessageResponse(
    @SerializedName("message") val message: String,
    @SerializedName("email") val email: String? = null
)

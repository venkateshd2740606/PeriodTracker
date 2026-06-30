package com.periodtracker.domain.model

enum class AppTheme(val displayName: String) {
    SYSTEM("System"), LIGHT("Light"), DARK("Dark")
}

data class UserPreferences(
    val appTheme: AppTheme = AppTheme.SYSTEM,
    val adsEnabled: Boolean = true,
    val consentGiven: Boolean = true,
    val analyticsEnabled: Boolean = true,
    val personalizedAds: Boolean = false,
    val language: String = "system",
    val averageCycleDays: Int = 28,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = ""
)

data class CycleLog(
    val id: Long = 0,
    val periodStartDate: String,
    val periodEndDate: String,
    val cycleLengthEstimate: Int? = null,
    val cramps: Boolean = false,
    val moodLow: Boolean = false,
    val headache: Boolean = false,
    val bloating: Boolean = false
)

data class CycleInsights(
    val averageCycleDays: Int,
    val nextPeriodStart: String?,
    val ovulationWindowStart: String?,
    val ovulationWindowEnd: String?,
    val totalCyclesLogged: Int
)

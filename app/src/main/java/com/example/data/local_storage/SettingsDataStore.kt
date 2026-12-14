package com.example.data.local_storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "codeto_settings")

data class AppSettings(
    val onboardingCompleted: Boolean = false,
    val fontSizeScale: Float = 1.0f,
    val soundEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val dailyGoalLessons: Int = 2,
    val displayName: String = "برنامه‌نویس کدتو",
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FONT_SIZE_SCALE = floatPreferencesKey("font_size_scale")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val DAILY_GOAL_LESSONS = intPreferencesKey("daily_goal_lessons")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            fontSizeScale = prefs[Keys.FONT_SIZE_SCALE] ?: 1.0f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            dailyGoalLessons = prefs[Keys.DAILY_GOAL_LESSONS] ?: 2,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "برنامه‌نویس کدتو",
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setFontSizeScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SCALE] = scale }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setDailyGoalLessons(count: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_LESSONS] = count }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[Keys.DISPLAY_NAME] = name.ifBlank { "برنامه‌نویس کدتو" } }
    }
}

package com.h9smartdrive.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("h9_preferences")

data class UserSettings(
    val demoMode: Boolean = true,
    val darkMode: Boolean = true,
    val language: String = "ar",
    val dashboardStyle: String = "modern",
    val use24HourClock: Boolean = true,
    val autoStart: Boolean = false,
    val speedOffsetKph: Int = 0,
    val fullscreenMode: Boolean = false,
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val demo = booleanPreferencesKey("demo_mode")
        val dark = booleanPreferencesKey("dark_mode")
        val language = stringPreferencesKey("language")
        val style = stringPreferencesKey("dashboard_style")
        val use24HourClock = booleanPreferencesKey("use_24_hour_clock")
        val autoStart = booleanPreferencesKey("auto_start")
        val speedOffsetKph = intPreferencesKey("speed_offset_kph")
        val fullscreenMode = booleanPreferencesKey("fullscreen_mode")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { values ->
        UserSettings(
            demoMode = values[Keys.demo] ?: true,
            darkMode = values[Keys.dark] ?: true,
            language = values[Keys.language] ?: "ar",
            dashboardStyle = values[Keys.style] ?: "modern",
            use24HourClock = values[Keys.use24HourClock] ?: true,
            autoStart = values[Keys.autoStart] ?: false,
            speedOffsetKph = (values[Keys.speedOffsetKph] ?: 0).coerceIn(-5, 5),
            fullscreenMode = values[Keys.fullscreenMode] ?: false,
        )
    }

    suspend fun setDemoMode(enabled: Boolean) = context.dataStore.edit { it[Keys.demo] = enabled }
    suspend fun setDarkMode(enabled: Boolean) = context.dataStore.edit { it[Keys.dark] = enabled }
    suspend fun setLanguage(language: String) = context.dataStore.edit { it[Keys.language] = language }
    suspend fun setStyle(style: String) = context.dataStore.edit { it[Keys.style] = style }
    suspend fun setUse24HourClock(enabled: Boolean) = context.dataStore.edit { it[Keys.use24HourClock] = enabled }
    suspend fun setAutoStart(enabled: Boolean) = context.dataStore.edit { it[Keys.autoStart] = enabled }
    suspend fun setSpeedOffsetKph(offset: Int) = context.dataStore.edit {
        it[Keys.speedOffsetKph] = offset.coerceIn(-5, 5)
    }
    suspend fun setFullscreenMode(enabled: Boolean) = context.dataStore.edit {
        it[Keys.fullscreenMode] = enabled
    }

    suspend fun isAutoStartEnabled(): Boolean = settings.first().autoStart
}

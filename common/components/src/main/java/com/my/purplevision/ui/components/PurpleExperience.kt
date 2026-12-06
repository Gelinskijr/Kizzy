package com.my.purplevision.ui.components

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

object PurpleExperience {

    private var prefs: SharedPreferences? = null

    var sounds by mutableStateOf(true)
        private set

    var startup by mutableStateOf(true)
        private set

    var haptics by mutableStateOf(false)
        private set

    var volume by mutableStateOf(0.65f)
        private set

    var motion by mutableStateOf(true)
        private set

    var performanceMode by mutableStateOf(false)
        private set

    fun updateMotion(value: Boolean) {
        motion = value
        prefs?.edit()?.putBoolean("motion", value)?.apply()
    }

    fun updatePerformanceMode(value: Boolean) {
        performanceMode = value
        prefs?.edit()?.putBoolean("performance", value)?.apply()
    }

    fun init(context: Context) {
        val storage = context.getSharedPreferences(
            "purple_experience",
            Context.MODE_PRIVATE
        )

        prefs = storage

        motion = storage.getBoolean("motion", true)
        performanceMode = storage.getBoolean("performance", false)

        sounds = storage.getBoolean("sounds", true)
        startup = storage.getBoolean("startup", true)
        haptics = storage.getBoolean("haptics", false)
        volume = storage.getFloat("volume", 0.65f)
            .coerceIn(0f, 1f)
    }

    fun updateSounds(value: Boolean) {
        sounds = value
        prefs?.edit()?.putBoolean("sounds", value)?.apply()
    }

    fun updateStartup(value: Boolean) {
        startup = value
        prefs?.edit()?.putBoolean("startup", value)?.apply()
    }

    fun updateHaptics(value: Boolean) {
        haptics = value
        prefs?.edit()?.putBoolean("haptics", value)?.apply()
    }

    fun updateVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        prefs?.edit()?.putFloat("volume", volume)?.apply()
    }

    fun reset() {
        updateMotion(true)
        updatePerformanceMode(false)
        updateSounds(true)
        updateStartup(true)
        updateHaptics(false)
        updateVolume(0.65f)
    }
}

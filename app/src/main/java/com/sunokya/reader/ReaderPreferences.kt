package com.sunokya.reader

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

enum class ReadingLanguage(val tag: String, val langCode: String) {
    HINDI("hi-IN", "hi"),
    ENGLISH_INDIA("en-IN", "en"),
    ENGLISH_US("en-US", "en");

    companion object {
        fun fromTag(tag: String?): ReadingLanguage =
            entries.firstOrNull { it.tag == tag } ?: HINDI
    }
}

enum class ReadingSpeedPreset(val rate: Float) {
    SLOW(0.75f),
    NORMAL(1.0f),
    FAST(1.35f)
}

data class VoiceSettings(
    val language: ReadingLanguage = ReadingLanguage.HINDI,
    val speedRate: Float = ReadingSpeedPreset.SLOW.rate
)

class ReaderPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _voiceSettings = MutableStateFlow(loadVoiceSettings())
    val voiceSettings: StateFlow<VoiceSettings> = _voiceSettings.asStateFlow()

    private fun loadVoiceSettings(): VoiceSettings {
        val lang = ReadingLanguage.fromTag(prefs.getString(KEY_LANGUAGE, ReadingLanguage.HINDI.tag))
        val rawSpeed = prefs.getFloat(KEY_SPEED, ReadingSpeedPreset.SLOW.rate)
        return VoiceSettings(
            language = lang,
            speedRate = normalizeSpeed(rawSpeed)
        )
    }

    fun setLanguage(language: ReadingLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        _voiceSettings.value = _voiceSettings.value.copy(language = language)
    }

    fun setSpeedRate(rate: Float) {
        val clamped = normalizeSpeed(rate)
        prefs.edit().putFloat(KEY_SPEED, clamped).apply()
        _voiceSettings.value = _voiceSettings.value.copy(speedRate = clamped)
    }

    companion object {
        const val MIN_SPEED = 0.50f
        const val MAX_SPEED = 2.00f
        private const val PREFS_NAME = "chat_reader_prefs"
        private const val KEY_LANGUAGE = "reading_language"
        private const val KEY_SPEED = "reading_speed"

        fun normalizeSpeed(rate: Float): Float {
            val clamped = rate.coerceIn(MIN_SPEED, MAX_SPEED)
            return (clamped * 20f).roundToInt() / 20f
        }
    }
}

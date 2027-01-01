package com.sunokya.reader

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ReadingLanguage(val tag: String, val langCode: String) {
    HINDI("hi-IN", "hi"),
    ENGLISH_INDIA("en-IN", "en"),
    ENGLISH_US("en-US", "en");

    companion object {
        fun fromTag(tag: String?): ReadingLanguage =
            entries.firstOrNull { it.tag == tag } ?: HINDI
    }
}

enum class ReadingSpeed(val rate: Float) {
    SLOW(0.75f),
    NORMAL(1.0f),
    FAST(1.2f);

    companion object {
        fun fromRate(rate: Float): ReadingSpeed =
            entries.minByOrNull { kotlin.math.abs(it.rate - rate) } ?: SLOW
    }
}

data class VoiceSettings(
    val language: ReadingLanguage = ReadingLanguage.HINDI,
    val speed: ReadingSpeed = ReadingSpeed.SLOW
)

class ReaderPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _voiceSettings = MutableStateFlow(loadVoiceSettings())
    val voiceSettings: StateFlow<VoiceSettings> = _voiceSettings.asStateFlow()

    private fun loadVoiceSettings(): VoiceSettings {
        val lang = ReadingLanguage.fromTag(prefs.getString(KEY_LANGUAGE, ReadingLanguage.HINDI.tag))
        val speed = ReadingSpeed.fromRate(prefs.getFloat(KEY_SPEED, ReadingSpeed.SLOW.rate))
        return VoiceSettings(language = lang, speed = speed)
    }

    fun setLanguage(language: ReadingLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        _voiceSettings.value = _voiceSettings.value.copy(language = language)
    }

    fun setSpeed(speed: ReadingSpeed) {
        prefs.edit().putFloat(KEY_SPEED, speed.rate).apply()
        _voiceSettings.value = _voiceSettings.value.copy(speed = speed)
    }

    companion object {
        private const val PREFS_NAME = "chat_reader_prefs"
        private const val KEY_LANGUAGE = "reading_language"
        private const val KEY_SPEED = "reading_speed"
    }
}

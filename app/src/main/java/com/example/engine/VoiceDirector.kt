package com.example.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class VoiceDirector(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isAvailable = MutableStateFlow(true)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                selectPreferredLocale(preferHindi = false)
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.0f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
            } else {
                _isAvailable.value = false
            }
        }
    }

    private fun selectPreferredLocale(preferHindi: Boolean) {
        val engine = tts ?: return
        val targets = if (preferHindi) {
            listOf(Locale.forLanguageTag("hi-IN"), Locale.forLanguageTag("en-IN"), Locale.US)
        } else {
            listOf(Locale.forLanguageTag("en-IN"), Locale.forLanguageTag("hi-IN"), Locale.US)
        }
        for (loc in targets) {
            val res = engine.setLanguage(loc)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                break
            }
        }
    }

    fun speak(rawText: String, isHindi: Boolean) {
        val engine = tts ?: return
        if (!isReady) return
        val cleaned = cleanForSpeech(rawText)
        if (cleaned.isBlank()) return
        selectPreferredLocale(preferHindi = isHindi)
        _isSpeaking.value = true
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "vigyan_narration_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        /**
         * Strictly strips markdown symbols, asterisks, emojis, HTML tags,
         * and code characters so Hinglish/Hindi TTS narration sounds clean and natural.
         */
        fun cleanForSpeech(input: String): String {
            return input
                // Replace common chemical/math arrows & operators with speakable pauses/words
                .replace("→", " gives ")
                .replace("≡", " triple bond ")
                .replace("↓", " precipitate ")
                .replace("↑", " gas ")
                .replace("μ", " mu ")
                .replace("θ", " theta ")
                .replace("°", " degree ")
                .replace("✓", "")
                // Remove code fences and inline backticks
                .replace(Regex("```[\\s\\S]*?```"), " ")
                .replace(Regex("[`*_~#<>|\\[\\]{}^]"), "")
                // Strip emojis & pictographs & variation selectors
                .replace(Regex("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{FE0F}\\x{200D}]"), "")
                // Collapse extra spaces
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}

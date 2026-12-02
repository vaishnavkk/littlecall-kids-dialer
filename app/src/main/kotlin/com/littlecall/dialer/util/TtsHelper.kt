package com.littlecall.dialer.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.littlecall.dialer.data.VoiceLanguage
import java.util.Locale

class TtsHelper(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeech: Pair<String, VoiceLanguage>? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                applyBestVoice(VoiceLanguage.ENGLISH_INDIA)
                pendingSpeech?.let { (text, language) ->
                    pendingSpeech = null
                    speak(text, language)
                }
            }
        }
    }

    fun speakAnnouncement(kidName: String, language: VoiceLanguage) {
        speak(language.formatAnnouncement(kidName), language)
    }

    fun speakTestVoice(language: VoiceLanguage) {
        speak(language.sampleAnnouncement(), language)
    }

    fun speak(text: String, language: VoiceLanguage = VoiceLanguage.ENGLISH_INDIA) {
        if (!isReady) {
            pendingSpeech = text to language
            return
        }
        val activeLanguage = applyBestVoice(language)
        val spokenText = if (activeLanguage == language) {
            text
        } else {
            // If requested language pack isn't installed and we fell back to en-IN,
            // speak the English (India) phrasing if this was a sample or keep text as-is.
            text
        }
        tts?.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "littlecall_tts")
    }

    fun stop() {
        pendingSpeech = null
        tts?.stop()
    }

    fun shutdown() {
        pendingSpeech = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    private fun applyBestVoice(language: VoiceLanguage): VoiceLanguage {
        val engine = tts ?: return language
        val targetLocale = language.toLocale()

        if (selectVoiceForLocale(engine, targetLocale)) {
            return language
        }

        // Fallback gracefully to English (India) if requested language pack is missing
        if (language != VoiceLanguage.ENGLISH_INDIA) {
            val enInLocale = VoiceLanguage.ENGLISH_INDIA.toLocale()
            if (selectVoiceForLocale(engine, enInLocale)) {
                return VoiceLanguage.ENGLISH_INDIA
            }
        }

        engine.language = Locale.getDefault()
        return VoiceLanguage.ENGLISH_INDIA
    }

    private fun selectVoiceForLocale(engine: TextToSpeech, locale: Locale): Boolean {
        val availableVoices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptyList())
        val bestVoice = pickBestIndianVoice(availableVoices, locale)
        if (bestVoice != null) {
            val result = engine.setVoice(bestVoice)
            if (result != TextToSpeech.ERROR) {
                return true
            }
        }
        val langResult = engine.setLanguage(locale)
        return langResult != TextToSpeech.LANG_MISSING_DATA &&
            langResult != TextToSpeech.LANG_NOT_SUPPORTED
    }

    companion object {
        internal fun pickBestIndianVoice(voices: Collection<Voice>, targetLocale: Locale): Voice? {
            val matching = voices.filter { voice ->
                voice.locale != null &&
                    voice.locale.language.equals(targetLocale.language, ignoreCase = true)
            }
            if (matching.isEmpty()) return null

            return matching.maxByOrNull { voice ->
                var score = 0
                if (voice.locale.country.equals(targetLocale.country, ignoreCase = true)) {
                    score += 100
                }
                if (voice.name.contains("google", ignoreCase = true) ||
                    voice.name.contains("-in-", ignoreCase = true)
                ) {
                    score += 40
                }
                if (!voice.isNetworkConnectionRequired) {
                    score += 20
                }
                if (voice.quality >= Voice.QUALITY_HIGH) {
                    score += 10
                }
                score
            }
        }
    }
}

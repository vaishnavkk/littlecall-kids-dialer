package com.littlecall.dialer.data

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import java.util.Locale

const val MIN_OPTIONAL_CONTACT_LIMIT = 1
const val MAX_OPTIONAL_CONTACT_LIMIT = 30
const val DEFAULT_OPTIONAL_CONTACT_LIMIT = 6

val KID_NAME_SUGGESTIONS = listOf(
    "Amma",
    "Achan",
    "Ammamma",
    "Appooppan",
    "Mummy",
    "Papa",
    "Dadi",
    "Nana",
)

enum class VoiceLanguage(
    val code: String,
    val displayName: String,
    val languageTag: String,
    val countryTag: String,
) {
    ENGLISH_INDIA(
        code = "en-IN",
        displayName = "English (India)",
        languageTag = "en",
        countryTag = "IN",
    ),
    MALAYALAM(
        code = "ml-IN",
        displayName = "Malayalam",
        languageTag = "ml",
        countryTag = "IN",
    ),
    HINDI(
        code = "hi-IN",
        displayName = "Hindi",
        languageTag = "hi",
        countryTag = "IN",
    );

    fun toLocale(): Locale = Locale.Builder()
        .setLanguage(languageTag)
        .setRegion(countryTag)
        .build()

    fun formatAnnouncement(kidName: String): String = when (this) {
        ENGLISH_INDIA -> "Calling $kidName"
        MALAYALAM -> "$kidName നെ വിളിക്കുന്നു"
        HINDI -> "$kidName को कॉल कर रहे हैं"
    }

    fun sampleAnnouncement(): String = when (this) {
        ENGLISH_INDIA -> formatAnnouncement("Amma")
        MALAYALAM -> formatAnnouncement("അമ്മ")
        HINDI -> formatAnnouncement("अम्मा")
    }

    companion object {
        fun fromCode(code: String?): VoiceLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH_INDIA
    }
}

@Immutable
@Serializable
data class SafeContact(
    val id: String,
    val kidCallName: String = "",
    val realContactName: String? = null,
    val phoneNumber: String,
    val photoUri: String? = null,
    val avatarId: String? = null,
    private val name: String? = null,
) {
    val displayKidName: String
        get() = kidCallName.ifBlank { name.orEmpty() }.ifBlank { phoneNumber }

    val parentDisplayLabel: String
        get() {
            val kid = displayKidName
            val real = realContactName?.trim().orEmpty()
            return if (real.isNotBlank() && !real.equals(kid, ignoreCase = true)) {
                "$kid ($real)"
            } else {
                kid
            }
        }
}

@Immutable
@Serializable
data class LittleCallSettings(
    val isContactLimitEnabled: Boolean = false,
    val maxContacts: Int = DEFAULT_OPTIONAL_CONTACT_LIMIT,
    val voiceReadoutEnabled: Boolean = true,
    val voiceLanguageCode: String = VoiceLanguage.ENGLISH_INDIA.code,
) {
    val voiceLanguage: VoiceLanguage
        get() = VoiceLanguage.fromCode(voiceLanguageCode)

    val effectiveMaxContacts: Int?
        get() = if (isContactLimitEnabled) maxContacts else null
}

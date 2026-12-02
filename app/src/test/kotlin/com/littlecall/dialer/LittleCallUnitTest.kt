package com.littlecall.dialer

import com.littlecall.dialer.data.DEFAULT_CONTACT_LIMIT
import com.littlecall.dialer.data.LittleCallSettings
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.ui.MathChallenge
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LittleCallUnitTest {

    @Test
    fun mathChallenge_validatesCorrectAndIncorrectAnswers() {
        val challenge = MathChallenge(left = 7, right = 5)
        assertEquals("7 + 5 = ?", challenge.questionText)
        assertEquals(12, challenge.expectedAnswer)
        assertTrue(challenge.isCorrect("12"))
        assertTrue(challenge.isCorrect(" 12 "))
        assertFalse(challenge.isCorrect("11"))
        assertFalse(challenge.isCorrect(""))
        assertFalse(challenge.isCorrect("abc"))
    }

    @Test
    fun mathChallenge_generatedValuesStayWithinExpectedBounds() {
        val rng = Random(42)
        repeat(50) {
            val challenge = MathChallenge.generate(rng)
            assertTrue(challenge.left in 3..12)
            assertTrue(challenge.right in 3..12)
        }
    }

    @Test
    fun safeContact_formatsKidAndParentLabelsAndMigratesLegacyJson() {
        val contact = SafeContact(
            id = "1",
            kidCallName = "Amma",
            realContactName = "Priya Nair",
            phoneNumber = "+919876543210",
        )
        assertEquals("Amma", contact.displayKidName)
        assertEquals("Amma (Priya Nair)", contact.parentDisplayLabel)

        val sameName = SafeContact(
            id = "2",
            kidCallName = "Dad",
            realContactName = "Dad",
            phoneNumber = "+919876543211",
        )
        assertEquals("Dad", sameName.parentDisplayLabel)

        val legacyJson = """[{"id":"3","name":"Mom","phoneNumber":"+15551234567"}]"""
        val decoded = Json { ignoreUnknownKeys = true }.decodeFromString<List<SafeContact>>(legacyJson)
        assertEquals("Mom", decoded.first().displayKidName)
    }

    @Test
    fun voiceLanguage_formatsIndianAnnouncements() {
        assertEquals("Calling Amma", VoiceLanguage.ENGLISH_INDIA.formatAnnouncement("Amma"))
        assertEquals("Amma നെ വിളിക്കുന്നു", VoiceLanguage.MALAYALAM.formatAnnouncement("Amma"))
        assertEquals("Amma को कॉल कर रहे हैं", VoiceLanguage.HINDI.formatAnnouncement("Amma"))
        assertEquals(VoiceLanguage.MALAYALAM, VoiceLanguage.fromCode("ml-IN"))
        assertEquals(VoiceLanguage.ENGLISH_INDIA, VoiceLanguage.fromCode("unknown"))

        val json = Json { ignoreUnknownKeys = true }
        val settings = LittleCallSettings(voiceLanguageCode = VoiceLanguage.HINDI.code)
        val roundTrip = json.decodeFromString<LittleCallSettings>(json.encodeToString(settings))
        assertEquals(DEFAULT_CONTACT_LIMIT, roundTrip.maxContacts)
        assertEquals(VoiceLanguage.HINDI, roundTrip.voiceLanguage)
    }
}

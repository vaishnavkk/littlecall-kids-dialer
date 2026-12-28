package com.littlecall.dialer

import com.littlecall.dialer.data.DEFAULT_OPTIONAL_CONTACT_LIMIT
import com.littlecall.dialer.data.LittleCallSettings
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.ui.LittleCallUiState
import com.littlecall.dialer.ui.MathChallenge
import com.littlecall.dialer.ui.components.LottieCharacters
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LittleCallUnitTest {

    private val json = Json { ignoreUnknownKeys = true }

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
            avatarId = "lottie/amma-bloom",
        )
        assertEquals("Amma", contact.displayKidName)
        assertEquals("Amma (Priya Nair)", contact.parentDisplayLabel)
        val encoded = json.encodeToString(contact)
        assertEquals("lottie/amma-bloom", json.decodeFromString<SafeContact>(encoded).avatarId)

        val sameName = SafeContact(
            id = "2",
            kidCallName = "Dad",
            realContactName = "Dad",
            phoneNumber = "+919876543211",
        )
        assertEquals("Dad", sameName.parentDisplayLabel)

        val legacyJson = """[{"id":"3","name":"Mom","phoneNumber":"+15551234567"}]"""
        val decoded = json.decodeFromString<List<SafeContact>>(legacyJson)
        assertEquals("Mom", decoded.first().displayKidName)
    }

    @Test
    fun unlimitedByDefaultAndOptionalLimitWorks() {
        val manyContacts = (1..8).map { idx ->
            SafeContact(id = "$idx", kidCallName = "Friend $idx", phoneNumber = "+91000000000$idx")
        }
        val unlimitedState = LittleCallUiState(
            contacts = manyContacts,
            settings = LittleCallSettings(),
        )
        assertFalse(unlimitedState.settings.isContactLimitEnabled)
        assertNull(unlimitedState.settings.effectiveMaxContacts)
        assertTrue(unlimitedState.canAddMoreContacts)
        assertEquals("8 Safe", unlimitedState.countBadgeText)

        val limitedState = LittleCallUiState(
            contacts = manyContacts,
            settings = LittleCallSettings(isContactLimitEnabled = true, maxContacts = 8),
        )
        assertEquals(8, limitedState.settings.effectiveMaxContacts)
        assertFalse(limitedState.canAddMoreContacts)
        assertEquals("8 / 8 Safe", limitedState.countBadgeText)
    }

    @Test
    fun lottieCharacters_resolveIndianDefaultsAndMigrateLegacyIds() {
        assertEquals("lottie/amma-bloom", LottieCharacters.resolve("Amma").id)
        assertEquals("lottie/achan-classic", LottieCharacters.resolve("Achan").id)
        assertEquals("lottie/ammamma-silver", LottieCharacters.resolve("Ammamma").id)
        assertEquals("lottie/appooppan-warm", LottieCharacters.resolve("Appooppan").id)
        assertEquals("lottie/mummy-glasses", LottieCharacters.resolve("Mummy").id)
        assertEquals("lottie/buddy-puppy", LottieCharacters.resolve("Any", "profiles/floppy-dog").id)
        assertEquals("lottie/amma-bloom", LottieCharacters.resolve("Any", "profiles/flower-bob").id)
    }

    @Test
    fun voiceLanguage_formatsIndianAnnouncements() {
        assertEquals("Calling Amma", VoiceLanguage.ENGLISH_INDIA.formatAnnouncement("Amma"))
        assertEquals("Amma നെ വിളിക്കുന്നു", VoiceLanguage.MALAYALAM.formatAnnouncement("Amma"))
        assertEquals("Amma को कॉल कर रहे हैं", VoiceLanguage.HINDI.formatAnnouncement("Amma"))
        assertEquals(VoiceLanguage.MALAYALAM, VoiceLanguage.fromCode("ml-IN"))
        assertEquals(VoiceLanguage.ENGLISH_INDIA, VoiceLanguage.fromCode("unknown"))

        val settings = LittleCallSettings(voiceLanguageCode = VoiceLanguage.HINDI.code)
        val roundTrip = json.decodeFromString<LittleCallSettings>(json.encodeToString(settings))
        assertEquals(DEFAULT_OPTIONAL_CONTACT_LIMIT, roundTrip.maxContacts)
        assertFalse(roundTrip.isContactLimitEnabled)
        assertEquals(VoiceLanguage.HINDI, roundTrip.voiceLanguage)
    }
}

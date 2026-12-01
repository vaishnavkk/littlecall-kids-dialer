package com.littlecall.dialer

import com.littlecall.dialer.data.DEFAULT_CONTACT_LIMIT
import com.littlecall.dialer.data.LittleCallSettings
import com.littlecall.dialer.data.SafeContact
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
    fun safeContactAndSettings_serializeRoundTrip() {
        val json = Json { ignoreUnknownKeys = true }
        val contacts = listOf(
            SafeContact(id = "1", name = "Mom", phoneNumber = "+15551234567", photoUri = null),
            SafeContact(id = "2", name = "Dad", phoneNumber = "+15557654321", photoUri = "file:///photo.jpg"),
        )
        val encoded = json.encodeToString(contacts)
        val decoded = json.decodeFromString<List<SafeContact>>(encoded)
        assertEquals(contacts, decoded)

        val settings = LittleCallSettings()
        assertEquals(DEFAULT_CONTACT_LIMIT, settings.maxContacts)
        assertTrue(settings.voiceReadoutEnabled)
    }
}

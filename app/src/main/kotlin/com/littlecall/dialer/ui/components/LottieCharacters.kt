package com.littlecall.dialer.ui.components

import androidx.annotation.RawRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.littlecall.dialer.R
import kotlin.math.absoluteValue

@Immutable
data class LottieCharacterAvatar(
    val id: String,
    val label: String,
    @param:RawRes val rawRes: Int,
    val backdropColor: Color,
    val skinColor: Color? = null,
    val hairColor: Color? = null,
    val shirtColor: Color? = null,
    val accentColor: Color? = null,
    val glassesColor: Color? = null,
)

/**
 * 12 cohesive, offline animated characters powered by 5 lightweight Bodymovin
 * Lottie rigs (res/raw/lottie_char_*.json) plus runtime LottieDynamicProperties.
 * Every rig contains two frame segments:
 *   - 0..119   : seamless idle loop (breathe, tilt, blink)
 *   - 120..169 : joyful delight / calling reaction (happy eyes, bounce, heart)
 */
object LottieCharacters {
    const val IDLE_START_FRAME = 0
    const val IDLE_END_FRAME = 119
    const val DELIGHT_START_FRAME = 120
    const val DELIGHT_END_FRAME = 169

    val all: List<LottieCharacterAvatar> = listOf(
        LottieCharacterAvatar(
            id = "lottie/amma-bloom",
            label = "Amma Bloom",
            rawRes = R.raw.lottie_char_woman,
            backdropColor = Color(0xFFFFEBEB),
            skinColor = Color(0xFFF3B892),
            hairColor = Color(0xFF261714),
            shirtColor = Color(0xFFEC4899),
            accentColor = Color(0xFFFF5C8A),
        ),
        LottieCharacterAvatar(
            id = "lottie/achan-classic",
            label = "Achan Classic",
            rawRes = R.raw.lottie_char_man,
            backdropColor = Color(0xFFE3F2FD),
            skinColor = Color(0xFFEDAF88),
            hairColor = Color(0xFF1F2937),
            shirtColor = Color(0xFF2563EB),
        ),
        LottieCharacterAvatar(
            id = "lottie/ammamma-silver",
            label = "Ammamma",
            rawRes = R.raw.lottie_char_elder,
            backdropColor = Color(0xFFF3E5F5),
            skinColor = Color(0xFFF2BE9C),
            hairColor = Color(0xFFCBD5E1),
            shirtColor = Color(0xFF8B5CF6),
            glassesColor = Color(0xFF475569),
        ),
        LottieCharacterAvatar(
            id = "lottie/appooppan-warm",
            label = "Appooppan",
            rawRes = R.raw.lottie_char_man,
            backdropColor = Color(0xFFE0F2F1),
            skinColor = Color(0xFFE8B08A),
            hairColor = Color(0xFF94A3B8),
            shirtColor = Color(0xFF0D9488),
        ),
        LottieCharacterAvatar(
            id = "lottie/mummy-glasses",
            label = "Mummy",
            rawRes = R.raw.lottie_char_elder,
            backdropColor = Color(0xFFFCE4EC),
            skinColor = Color(0xFFF5C3A2),
            hairColor = Color(0xFF3E2723),
            shirtColor = Color(0xFFF43F5E),
            glassesColor = Color(0xFF1E293B),
        ),
        LottieCharacterAvatar(
            id = "lottie/papa-bold",
            label = "Papa",
            rawRes = R.raw.lottie_char_man,
            backdropColor = Color(0xFFE8F5E9),
            skinColor = Color(0xFFF1B892),
            hairColor = Color(0xFF3B241A),
            shirtColor = Color(0xFF16A34A),
        ),
        LottieCharacterAvatar(
            id = "lottie/dadi-cozy",
            label = "Dadi",
            rawRes = R.raw.lottie_char_elder,
            backdropColor = Color(0xFFFFF8E1),
            skinColor = Color(0xFFF0BC98),
            hairColor = Color(0xFFE2E8F0),
            shirtColor = Color(0xFFD97706),
            glassesColor = Color(0xFF78350F),
        ),
        LottieCharacterAvatar(
            id = "lottie/nana-kind",
            label = "Nana",
            rawRes = R.raw.lottie_char_man,
            backdropColor = Color(0xFFEDE9FE),
            skinColor = Color(0xFFEAB28D),
            hairColor = Color(0xFFCBD5E1),
            shirtColor = Color(0xFF6366F1),
        ),
        LottieCharacterAvatar(
            id = "lottie/sunny-sister",
            label = "Sunny",
            rawRes = R.raw.lottie_char_woman,
            backdropColor = Color(0xFFFFFDE7),
            skinColor = Color(0xFFF7CAA8),
            hairColor = Color(0xFF7C3AED),
            shirtColor = Color(0xFFF59E0B),
            accentColor = Color(0xFFFFC107),
        ),
        LottieCharacterAvatar(
            id = "lottie/sky-pal",
            label = "Sky Pal",
            rawRes = R.raw.lottie_char_woman,
            backdropColor = Color(0xFFE0F7FA),
            skinColor = Color(0xFFF6C59D),
            hairColor = Color(0xFF4B2E22),
            shirtColor = Color(0xFF0EA5E9),
            accentColor = Color(0xFF38BDF8),
        ),
        LottieCharacterAvatar(
            id = "lottie/buddy-puppy",
            label = "Buddy Pup",
            rawRes = R.raw.lottie_char_puppy,
            backdropColor = Color(0xFFFFF3E0),
            skinColor = Color(0xFFD9A066),
            hairColor = Color(0xFF7C4A2D),
            shirtColor = Color(0xFF0EA5E9),
        ),
        LottieCharacterAvatar(
            id = "lottie/whiskers-kitten",
            label = "Mimi Cat",
            rawRes = R.raw.lottie_char_kitten,
            backdropColor = Color(0xFFFDF2F8),
            skinColor = Color(0xFFF3A66B),
            shirtColor = Color(0xFFA855F7),
        ),
    )

    // Backwards-compatibility mapping from legacy Winkfold IDs -> new Lottie IDs
    private val legacyProfileMigration = mapOf(
        "profiles/flower-bob" to "lottie/amma-bloom",
        "profiles/hero-side-part" to "lottie/achan-classic",
        "profiles/silver-bun" to "lottie/ammamma-silver",
        "profiles/bald-moustache" to "lottie/appooppan-warm",
        "profiles/swept-bun" to "lottie/mummy-glasses",
        "profiles/charcoal-fade" to "lottie/papa-bold",
        "profiles/round-frames" to "lottie/dadi-cozy",
        "profiles/flat-top" to "lottie/nana-kind",
        "profiles/scalloped-bob" to "lottie/sunny-sister",
        "profiles/yellow-bow" to "lottie/sky-pal",
        "profiles/floppy-dog" to "lottie/buddy-puppy",
        "profiles/tabby-cat" to "lottie/whiskers-kitten",
    )

    private val friendlyDefaults = mapOf(
        "amma" to "lottie/amma-bloom",
        "mom" to "lottie/amma-bloom",
        "mummy" to "lottie/mummy-glasses",
        "achan" to "lottie/achan-classic",
        "dad" to "lottie/papa-bold",
        "papa" to "lottie/papa-bold",
        "ammamma" to "lottie/ammamma-silver",
        "grandma" to "lottie/ammamma-silver",
        "dadi" to "lottie/dadi-cozy",
        "appooppan" to "lottie/appooppan-warm",
        "grandpa" to "lottie/appooppan-warm",
        "nana" to "lottie/nana-kind",
        "buddy" to "lottie/buddy-puppy",
        "dog" to "lottie/buddy-puppy",
        "cat" to "lottie/whiskers-kitten",
        "kitty" to "lottie/whiskers-kitten",
    )

    fun resolve(nameSeed: String, pinnedAvatarId: String? = null): LottieCharacterAvatar {
        if (!pinnedAvatarId.isNullOrBlank()) {
            val mappedId = legacyProfileMigration[pinnedAvatarId] ?: pinnedAvatarId
            all.firstOrNull { it.id == mappedId }?.let { return it }
        }
        val normalized = nameSeed.trim().lowercase()
        friendlyDefaults[normalized]?.let { defaultId ->
            all.firstOrNull { it.id == defaultId }?.let { return it }
        }
        val idx = (normalized.hashCode().absoluteValue) % all.size
        return all[idx]
    }
}

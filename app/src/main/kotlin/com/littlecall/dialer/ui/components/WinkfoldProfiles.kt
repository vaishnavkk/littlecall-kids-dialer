package com.littlecall.dialer.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.littlecall.dialer.R
import kotlin.math.absoluteValue

@Immutable
data class WinkfoldProfileAvatar(
    val id: String,
    val label: String,
    @param:DrawableRes val drawableRes: Int,
    val backdropColor: Color,
)

/**
 * Curated offline subset of the MIT-licensed Winkfold Profiles pack
 * (https://winkfold.dev/library/profiles) converted to native Android VectorDrawables.
 * Zero runtime network fetches, ~25 KB raw XML total.
 */
object WinkfoldProfiles {
    val all: List<WinkfoldProfileAvatar> = listOf(
        WinkfoldProfileAvatar("profiles/flower-bob", "Flower Bob", R.drawable.wf_profile_flower_bob, Color(0xFFFFF4D6)),
        WinkfoldProfileAvatar("profiles/hero-side-part", "Side Part", R.drawable.wf_profile_hero_side_part, Color(0xFFE3F2FD)),
        WinkfoldProfileAvatar("profiles/silver-bun", "Silver Bun", R.drawable.wf_profile_silver_bun, Color(0xFFF3E5F5)),
        WinkfoldProfileAvatar("profiles/bald-moustache", "Moustache", R.drawable.wf_profile_bald_moustache, Color(0xFFFFF3E0)),
        WinkfoldProfileAvatar("profiles/swept-bun", "Swept Bun", R.drawable.wf_profile_swept_bun, Color(0xFFFCE4EC)),
        WinkfoldProfileAvatar("profiles/charcoal-fade", "Charcoal Fade", R.drawable.wf_profile_charcoal_fade, Color(0xFFE0F2F1)),
        WinkfoldProfileAvatar("profiles/round-frames", "Round Frames", R.drawable.wf_profile_round_frames, Color(0xFFFBE9E7)),
        WinkfoldProfileAvatar("profiles/flat-top", "Flat Top", R.drawable.wf_profile_flat_top, Color(0xFFE8F5E9)),
        WinkfoldProfileAvatar("profiles/scalloped-bob", "Auburn Bob", R.drawable.wf_profile_scalloped_bob, Color(0xFFFFEBEE)),
        WinkfoldProfileAvatar("profiles/yellow-bow", "Yellow Bow", R.drawable.wf_profile_yellow_bow, Color(0xFFFFFDE7)),
        WinkfoldProfileAvatar("profiles/floppy-dog", "Floppy Dog", R.drawable.wf_profile_floppy_dog, Color(0xFFF3E5D8)),
        WinkfoldProfileAvatar("profiles/tabby-cat", "Tabby Cat", R.drawable.wf_profile_tabby_cat, Color(0xFFECEFF1)),
    )

    private val friendlyDefaults = mapOf(
        "amma" to "profiles/flower-bob",
        "mummy" to "profiles/swept-bun",
        "mom" to "profiles/flower-bob",
        "achan" to "profiles/hero-side-part",
        "papa" to "profiles/flat-top",
        "dad" to "profiles/charcoal-fade",
        "ammamma" to "profiles/silver-bun",
        "dadi" to "profiles/round-frames",
        "grandma" to "profiles/silver-bun",
        "appooppan" to "profiles/bald-moustache",
        "nana" to "profiles/bald-moustache",
        "grandpa" to "profiles/bald-moustache",
    )

    fun resolve(nameSeed: String, pinnedAvatarId: String? = null): WinkfoldProfileAvatar {
        if (!pinnedAvatarId.isNullOrBlank()) {
            all.firstOrNull { it.id == pinnedAvatarId }?.let { return it }
        }
        val normalized = nameSeed.trim().lowercase()
        friendlyDefaults[normalized]?.let { defaultId ->
            all.firstOrNull { it.id == defaultId }?.let { return it }
        }
        val idx = (normalized.hashCode().absoluteValue) % all.size
        return all[idx]
    }
}

package com.littlecall.dialer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Displays a contact's real photo when available, or falls back deterministically
 * to a cached offline animated Lottie character rig with dynamic color overrides.
 */
@Composable
fun ContactAvatar(
    name: String,
    photoUri: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    avatarId: String? = null,
    reactionTrigger: Int = 0,
    playDelightLoop: Boolean = false,
    enableTapReaction: Boolean = false,
    staggerIndex: Int = 0,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.dp,
) {
    val character = LottieCharacters.resolve(nameSeed = name, pinnedAvatarId = avatarId)
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    var localTapCount by remember(character.id) { mutableIntStateOf(0) }
    val combinedTrigger = reactionTrigger + localTapCount

    val tapModifier = if (enableTapReaction && photoUri.isNullOrBlank()) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { localTapCount += 1 },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(character.backdropColor)
            .border(borderWidth, borderColor, CircleShape)
            .then(tapModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LottieCharacterAvatar(
                character = character,
                fallbackInitial = initial,
                reactionTrigger = combinedTrigger,
                playDelightLoop = playDelightLoop,
                staggerIndex = staggerIndex,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(borderWidth * 0.25f),
            )
        }
    }
}

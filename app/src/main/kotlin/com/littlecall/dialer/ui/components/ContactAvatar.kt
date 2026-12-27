package com.littlecall.dialer.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Displays a contact's real photo when available, or falls back deterministically
 * to a curated offline portrait from the MIT-licensed Winkfold Profiles pack.
 */
@Composable
fun ContactAvatar(
    name: String,
    photoUri: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    avatarId: String? = null,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.dp,
) {
    val profile = WinkfoldProfiles.resolve(nameSeed = name, pinnedAvatarId = avatarId)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(profile.backdropColor)
            .border(borderWidth, borderColor, CircleShape),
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
            Image(
                painter = painterResource(id = profile.drawableRes),
                contentDescription = "$name avatar (${profile.label})",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(borderWidth * 0.4f),
            )
        }
    }
}

package com.littlecall.dialer.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.ui.theme.LittleCallColors
import com.littlecall.dialer.ui.theme.LittleCallDimens
import com.littlecall.dialer.ui.theme.LittleCallTextStyles

@Composable
fun KidHomeScreen(
    contacts: List<SafeContact>,
    countBadgeText: String,
    mascotMood: MascotMood,
    onContactClick: (SafeContact) -> Unit,
    onOpenParentMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeMood = if (contacts.isEmpty()) MascotMood.EMPTY else mascotMood

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LittleCallColors.CreamBackground)
            .navigationBarsPadding(),
    ) {
        CompactKidTopBar(
            countBadgeText = countBadgeText,
            onMenuClick = onOpenParentMenu,
        )

        if (contacts.isEmpty()) {
            EmptyKidState(
                onOpenParentMenu = onOpenParentMenu,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = LittleCallDimens.ScreenHorizontalPadding,
                    end = LittleCallDimens.ScreenHorizontalPadding,
                    top = 12.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "pip_companion_banner") {
                    PipCompanionBanner(mood = activeMood)
                }

                itemsIndexed(
                    items = contacts,
                    key = { _, contact -> contact.id },
                ) { index, contact ->
                    val palette = LittleCallColors.CardPalettes[
                        index % LittleCallColors.CardPalettes.size
                    ]
                    TactileContactCard(
                        index = index,
                        contact = contact,
                        palette = palette,
                        onClick = { onContactClick(contact) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactKidTopBar(
    countBadgeText: String,
    onMenuClick: () -> Unit,
) {
    Surface(
        color = LittleCallColors.SurfaceWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = LittleCallColors.CreamBackground,
                    border = BorderStroke(1.5.dp, LittleCallColors.SubtleBorder),
                    modifier = Modifier.size(44.dp),
                ) {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Parent Menu",
                            tint = LittleCallColors.DeepInk,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Tap to Call",
                    style = LittleCallTextStyles.KidAppTitle,
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    color = LittleCallColors.CallGreenSoftBg,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, LittleCallColors.CallGreenSoftBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = LittleCallColors.CallGreenDarkText,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = countBadgeText,
                            style = LittleCallTextStyles.KidBadge,
                            color = LittleCallColors.CallGreenDarkText,
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(LittleCallColors.WarmDivider),
            )
        }
    }
}

@Composable
private fun PipCompanionBanner(
    mood: MascotMood,
) {
    val (headline, subtitle) = when (mood) {
        MascotMood.CANCELED -> "All good! No call made." to "Tap a friend anytime you're ready."
        else -> "Hi! Who should we call?" to "Tap any smiling face to say hello!"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = LittleCallColors.SurfaceWhite,
        border = BorderStroke(2.dp, LittleCallColors.SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LittleCallMascot(
                mood = mood,
                size = 62.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))

            AnimatedContent(
                targetState = headline to subtitle,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "pip_banner_text",
                modifier = Modifier.weight(1f),
            ) { (title, sub) ->
                Column {
                    Text(
                        text = title,
                        style = LittleCallTextStyles.MascotCaption,
                        color = LittleCallColors.DeepInk,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sub,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = LittleCallColors.MutedSlate,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyKidState(
    onOpenParentMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = LittleCallColors.SurfaceWhite,
            border = BorderStroke(2.dp, LittleCallColors.SubtleBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LittleCallMascot(
                    mood = MascotMood.EMPTY,
                    size = 112.dp,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Meet Pip!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = LittleCallColors.DeepInk,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Parents: Tap the ⋮ menu in the top-left corner to add trusted family contacts with photos.",
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = LittleCallColors.MutedSlate,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onOpenParentMenu,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LittleCallColors.ParentBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    Text(
                        text = "Open Parent Setup",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                    )
                }
            }
        }
    }
}

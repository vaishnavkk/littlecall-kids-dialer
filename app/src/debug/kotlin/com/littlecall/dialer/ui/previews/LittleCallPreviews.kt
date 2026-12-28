package com.littlecall.dialer.ui.previews

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.ui.components.CallingCountdownContent
import com.littlecall.dialer.ui.components.KidHomeScreen
import com.littlecall.dialer.ui.components.LottieCharacterAvatar
import com.littlecall.dialer.ui.components.LottieCharacters
import com.littlecall.dialer.ui.components.MascotMood
import com.littlecall.dialer.ui.components.ParentMathLockDialog
import com.littlecall.dialer.ui.theme.LittleCallColors
import com.littlecall.dialer.ui.theme.LittleCallTheme

private val SampleContacts = listOf(
    SafeContact(id = "1", kidCallName = "Amma", realContactName = "Priya Nair", phoneNumber = "+919876543210"),
    SafeContact(id = "2", kidCallName = "Achan", realContactName = "Arjun Nair", phoneNumber = "+919876543211"),
    SafeContact(id = "3", kidCallName = "Ammamma", realContactName = "Lakshmi Amma", phoneNumber = "+919876543212"),
    SafeContact(id = "4", kidCallName = "Appooppan", realContactName = "Mohan Nair", phoneNumber = "+919876543213"),
    SafeContact(id = "5", kidCallName = "Buddy", phoneNumber = "+919876543214", avatarId = "lottie/buddy-puppy"),
    SafeContact(id = "6", kidCallName = "Mimi", phoneNumber = "+919876543215", avatarId = "lottie/whiskers-kitten"),
)

@Preview(name = "Kid Home Screen", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun KidHomeScreenPreview() {
    LittleCallTheme {
        KidHomeScreen(
            contacts = SampleContacts,
            mascotMood = MascotMood.IDLE,
            onContactClick = {},
            onOpenParentMenu = {},
        )
    }
}

@Preview(name = "Lottie Character Cast", showBackground = true, widthDp = 420, heightDp = 640)
@Composable
fun LottieCharacterGalleryPreview() {
    LittleCallTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LittleCallColors.CreamBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = "Animated Lottie Characters",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = LittleCallColors.DeepInk,
                )
                Text(
                    text = "12 characters powered by 5 custom offline Lottie rigs",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = LittleCallColors.MutedSlate,
                )
            }

            LottieCharacters.all.chunked(3).forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEachIndexed { colIdx, item ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = LittleCallColors.SurfaceWhite,
                            border = BorderStroke(1.5.dp, LittleCallColors.SubtleBorder),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(74.dp)
                                        .clip(CircleShape)
                                        .background(item.backdropColor)
                                        .border(2.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    LottieCharacterAvatar(
                                        character = item,
                                        fallbackInitial = item.label.first().toString(),
                                        staggerIndex = rowIdx * 3 + colIdx,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LittleCallColors.DeepInk,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Countdown Screen", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CallingCountdownPreview() {
    LittleCallTheme {
        CallingCountdownContent(
            contact = SampleContacts.first(),
            secondsLeft = 2,
            isPlacingCall = false,
            countdownSweep = 240f,
            onCancel = {},
        )
    }
}

@Preview(name = "Calling Connected", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CallingConnectedPreview() {
    LittleCallTheme {
        CallingCountdownContent(
            contact = SampleContacts[4],
            secondsLeft = 0,
            isPlacingCall = true,
            countdownSweep = 0f,
            onCancel = {},
        )
    }
}

@Preview(name = "Parent Math Lock", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ParentMathLockPreview() {
    LittleCallTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LittleCallColors.CreamBackground),
            contentAlignment = Alignment.Center,
        ) {
            ParentMathLockDialog(
                onDismiss = {},
                onUnlocked = {},
            )
        }
    }
}

package com.littlecall.dialer.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.util.CallHelper
import com.littlecall.dialer.util.TtsHelper
import kotlinx.coroutines.delay

private val AmberBackground = Color(0xFFF59E0B)
private val GreenBackground = Color(0xFF16A34A)
private val RedCancelButton = Color(0xFFDC2626)

@Composable
fun CallingCountdownOverlay(
    contact: SafeContact,
    voiceReadoutEnabled: Boolean,
    ttsHelper: TtsHelper,
    onCancel: () -> Unit,
    onCallFinished: () -> Unit,
) {
    val context = LocalContext.current
    var secondsLeft by remember(contact.id) { mutableIntStateOf(3) }
    var isPlacingCall by remember(contact.id) { mutableStateOf(false) }

    val backgroundColor by animateColorAsState(
        targetValue = if (isPlacingCall) GreenBackground else AmberBackground,
        label = "calling_bg",
    )

    BackHandler {
        if (!isPlacingCall) {
            ttsHelper.stop()
            onCancel()
        }
    }

    LaunchedEffect(contact.id) {
        if (voiceReadoutEnabled) {
            ttsHelper.speak("Calling ${contact.name}")
        }
        for (tick in 3 downTo 1) {
            secondsLeft = tick
            delay(1_000L)
        }
        isPlacingCall = true
        CallHelper.placeCall(context, contact.phoneNumber)
        delay(1_500L)
        onCallFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .safeDrawingPadding()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (isPlacingCall) {
                    "Calling ${contact.name}..."
                } else {
                    "Calling in $secondsLeft..."
                },
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(32.dp))

            ContactAvatar(
                name = contact.name,
                photoUri = contact.photoUri,
                size = 176.dp,
                borderColor = Color.White,
                borderWidth = 5.dp,
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = contact.name,
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
            )
        }

        if (isPlacingCall) {
            Button(
                onClick = {},
                enabled = false,
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color.White.copy(alpha = 0.25f),
                    disabledContentColor = Color.White,
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Connecting...",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Button(
                onClick = {
                    ttsHelper.stop()
                    onCancel()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RedCancelButton,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancel call",
                    modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "CANCEL",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

package com.littlecall.dialer.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.util.CallHelper
import com.littlecall.dialer.util.TtsHelper
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val AmberTop = Color(0xFFF59E0B)
private val AmberBottom = Color(0xFFEA580C)
private val GreenTop = Color(0xFF22C55E)
private val GreenBottom = Color(0xFF0D9488)
private val RedCancelButton = Color(0xFFDC2626)

@Composable
fun CallingCountdownOverlay(
    contact: SafeContact,
    voiceReadoutEnabled: Boolean,
    voiceLanguage: VoiceLanguage,
    ttsHelper: TtsHelper,
    onCancel: () -> Unit,
    onCallFinished: () -> Unit,
) {
    val context = LocalContext.current
    val kidName = contact.displayKidName
    var secondsLeft by remember(contact.id) { mutableIntStateOf(3) }
    var isPlacingCall by remember(contact.id) { mutableStateOf(false) }

    val topColor by animateColorAsState(
        targetValue = if (isPlacingCall) GreenTop else AmberTop,
        label = "calling_top_bg",
    )
    val bottomColor by animateColorAsState(
        targetValue = if (isPlacingCall) GreenBottom else AmberBottom,
        label = "calling_bottom_bg",
    )

    val countdownSweep = remember(contact.id) { Animatable(360f) }

    val infiniteTransition = rememberInfiniteTransition(label = "caller_id_animations")

    // Multi-layered sonar pulse rings (3 staggered phases)
    val ring1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_ring_1",
    )
    val ring2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, delayMillis = 600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_ring_2",
    )
    val ring3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, delayMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_ring_3",
    )

    // Gently bouncing caller photo
    val photoBounceY by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "photo_bounce",
    )

    // Pulsing Caller ID name banner
    val bannerPulse by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "banner_pulse",
    )

    // Floating background bubbles & sparkles
    val floatProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubbles_float",
    )

    // Energetic ringing phone wiggle when countdown hits 0
    val ringingWiggle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 650
                0f at 0 using LinearEasing
                -18f at 100 using LinearEasing
                18f at 200 using LinearEasing
                -16f at 300 using LinearEasing
                16f at 400 using LinearEasing
                -8f at 500 using LinearEasing
                0f at 650 using LinearEasing
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringing_phone_wiggle",
    )

    BackHandler {
        if (!isPlacingCall) {
            ttsHelper.stop()
            onCancel()
        }
    }

    LaunchedEffect(contact.id) {
        countdownSweep.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 3_000, easing = LinearEasing),
        )
    }

    LaunchedEffect(contact.id) {
        if (voiceReadoutEnabled) {
            ttsHelper.speakAnnouncement(kidName, voiceLanguage)
        }
        for (tick in 3 downTo 1) {
            secondsLeft = tick
            delay(1_000L)
        }
        isPlacingCall = true
        CallHelper.placeCall(context, contact.phoneNumber)
        delay(1_600L)
        onCallFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor),
                ),
            ),
    ) {
        FloatingBubblesAndSparkles(
            progress = floatProgress,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (isPlacingCall) {
                        "Ringing $kidName..."
                    } else {
                        "Calling in $secondsLeft..."
                    },
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Multi-layered sonar pulse rings + countdown progress arc + bouncing caller photo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(256.dp),
                ) {
                    SonarPulseRing(progress = ring1)
                    SonarPulseRing(progress = ring2)
                    SonarPulseRing(progress = ring3)

                    if (!isPlacingCall) {
                        Canvas(
                            modifier = Modifier
                                .size(188.dp)
                                .graphicsLayer { translationY = photoBounceY },
                        ) {
                            drawArc(
                                color = Color.White.copy(alpha = 0.25f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = -90f,
                                sweepAngle = countdownSweep.value,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }

                    ContactAvatar(
                        name = kidName,
                        photoUri = contact.photoUri,
                        size = 166.dp,
                        borderColor = Color.White,
                        borderWidth = 5.dp,
                        modifier = Modifier
                            .graphicsLayer { translationY = photoBounceY }
                            .shadow(10.dp, CircleShape),
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Pulsing animated Caller ID name banner
                Surface(
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.75f)),
                    modifier = Modifier.graphicsLayer {
                        scaleX = bannerPulse
                        scaleY = bannerPulse
                    },
                ) {
                    Text(
                        text = kidName,
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp),
                    )
                }
            }

            if (isPlacingCall) {
                Surface(
                    color = Color.White.copy(alpha = 0.26f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = "Ringing",
                            tint = Color.White,
                            modifier = Modifier
                                .size(38.dp)
                                .graphicsLayer { rotationZ = ringingWiggle },
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Connecting...",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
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
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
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
}

@Composable
private fun SonarPulseRing(progress: Float) {
    val scale = 0.72f + progress * 0.85f
    val alpha = (1f - progress) * 0.42f
    Box(
        modifier = Modifier
            .size(168.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .background(Color.White, CircleShape),
    )
}

@Composable
private fun FloatingBubblesAndSparkles(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val phase = progress * 2f * PI.toFloat()

        val bubbles = listOf(
            Triple(0.15f, 0.25f, 26f),
            Triple(0.84f, 0.18f, 20f),
            Triple(0.12f, 0.72f, 34f),
            Triple(0.88f, 0.65f, 28f),
            Triple(0.45f, 0.12f, 16f),
            Triple(0.68f, 0.82f, 22f),
        )

        bubbles.forEachIndexed { idx, (xFrac, yFrac, radius) ->
            val driftY = sin(phase + idx * 1.1f) * 24f
            val driftX = cos(phase + idx * 0.9f) * 14f
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = radius,
                center = Offset(w * xFrac + driftX, h * yFrac + driftY),
            )
        }

        val sparkles = listOf(
            Pair(0.24f, 0.36f),
            Pair(0.78f, 0.32f),
            Pair(0.22f, 0.58f),
            Pair(0.80f, 0.54f),
        )

        sparkles.forEachIndexed { idx, (xFrac, yFrac) ->
            val twinkle = 0.5f + 0.5f * sin(phase * 2f + idx * 1.6f)
            val cx = w * xFrac
            val cy = h * yFrac + cos(phase + idx) * 10f
            val r = 10f + twinkle * 8f
            val path = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.28f, cy - r * 0.28f)
                lineTo(cx + r, cy)
                lineTo(cx + r * 0.28f, cy + r * 0.28f)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.28f, cy + r * 0.28f)
                lineTo(cx - r, cy)
                lineTo(cx - r * 0.28f, cy - r * 0.28f)
                close()
            }
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.22f + twinkle * 0.25f),
            )
        }
    }
}

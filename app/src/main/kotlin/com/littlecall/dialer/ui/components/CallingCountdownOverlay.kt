package com.littlecall.dialer.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.ui.theme.LittleCallColors
import com.littlecall.dialer.util.CallHelper
import com.littlecall.dialer.util.TtsHelper
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val kidName = contact.displayKidName
    var secondsLeft by remember(contact.id) { mutableIntStateOf(3) }
    var isPlacingCall by remember(contact.id) { mutableStateOf(false) }

    val topColor by animateColorAsState(
        targetValue = if (isPlacingCall) LittleCallColors.CallingTop else LittleCallColors.AmberTop,
        label = "calling_top_bg",
    )
    val bottomColor by animateColorAsState(
        targetValue = if (isPlacingCall) LittleCallColors.CallingBottom else LittleCallColors.AmberBottom,
        label = "calling_bottom_bg",
    )

    val countdownSweep = remember(contact.id) { Animatable(360f) }
    val infiniteTransition = rememberInfiniteTransition(label = "caller_id_animations")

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

    val photoBounceY by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "photo_bounce",
    )

    val bannerPulse by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "banner_pulse",
    )

    val floatProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubbles_float",
    )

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

    CallingCountdownContent(
        contact = contact,
        secondsLeft = secondsLeft,
        isPlacingCall = isPlacingCall,
        countdownSweep = countdownSweep.value,
        onCancel = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ttsHelper.stop()
            onCancel()
        },
    )
}

@Composable
internal fun CallingCountdownContent(
    contact: SafeContact,
    secondsLeft: Int,
    isPlacingCall: Boolean,
    countdownSweep: Float,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val kidName = contact.displayKidName

    val topColor by animateColorAsState(
        targetValue = if (isPlacingCall) LittleCallColors.CallingTop else LittleCallColors.AmberTop,
        label = "calling_top_bg",
    )
    val bottomColor by animateColorAsState(
        targetValue = if (isPlacingCall) LittleCallColors.CallingBottom else LittleCallColors.AmberBottom,
        label = "calling_bottom_bg",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "caller_id_animations")

    // Remembered State objects read strictly inside graphicsLayer {} / Canvas {} (0 recompositions/frame)
    val ring1State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_ring_1",
    )
    val ring2State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, delayMillis = 600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_ring_2",
    )
    val ring3State = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, delayMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sonar_ring_3",
    )

    val photoBounceState = infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "photo_bounce",
    )

    val bannerPulseState = infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "banner_pulse",
    )

    val floatProgressState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubbles_float",
    )

    val ringingWiggleState = infiniteTransition.animateFloat(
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor),
                ),
            ),
    ) {
        FloatingBubblesAndSparkles(
            progressState = floatProgressState,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Full-width Spider-Hero swinging & shooting web splashes right above Caller ID
                SpiderHeroMascot(
                    mood = if (isPlacingCall) MascotMood.CALLING else MascotMood.EXCITED_COUNTDOWN,
                    darkBackdrop = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isPlacingCall) {
                        "Ringing $kidName..."
                    } else {
                        "Calling in $secondsLeft..."
                    },
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(236.dp),
                ) {
                    SonarPulseRing(progressState = ring1State)
                    SonarPulseRing(progressState = ring2State)
                    SonarPulseRing(progressState = ring3State)

                    if (!isPlacingCall) {
                        Canvas(
                            modifier = Modifier
                                .size(176.dp)
                                .graphicsLayer { translationY = photoBounceState.value },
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
                                sweepAngle = countdownSweep,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }

                    ContactAvatar(
                        name = kidName,
                        photoUri = contact.photoUri,
                        avatarId = contact.avatarId,
                        playDelightLoop = true,
                        enableTapReaction = true,
                        size = 154.dp,
                        borderColor = Color.White,
                        borderWidth = 5.dp,
                        modifier = Modifier
                            .graphicsLayer { translationY = photoBounceState.value }
                            .shadow(10.dp, CircleShape),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = Color.White.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.8f)),
                    modifier = Modifier.graphicsLayer {
                        val s = bannerPulseState.value
                        scaleX = s
                        scaleY = s
                    },
                ) {
                    Text(
                        text = kidName,
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp),
                    )
                }
            }

            if (isPlacingCall) {
                Surface(
                    color = Color.White.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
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
                                .graphicsLayer { rotationZ = ringingWiggleState.value },
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Connecting...",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            } else {
                val cancelInteraction = remember { MutableInteractionSource() }
                val isCancelPressed by cancelInteraction.collectIsPressedAsState()
                val lipPx = with(density) { 6.dp.toPx() }
                val pressOffsetState = animateFloatAsState(
                    targetValue = if (isCancelPressed) lipPx * 0.9f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessHigh,
                    ),
                    label = "cancel_press",
                )
                val cancelShape = RoundedCornerShape(26.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .graphicsLayer { translationY = lipPx }
                            .clip(cancelShape)
                            .background(LittleCallColors.CancelRedLip),
                    )
                    Surface(
                        color = LittleCallColors.CancelRed,
                        shape = cancelShape,
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .graphicsLayer { translationY = pressOffsetState.value }
                            .clip(cancelShape)
                            .clickable(
                                interactionSource = cancelInteraction,
                                indication = null,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCancel()
                                },
                            ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel call",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "CANCEL",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SonarPulseRing(progressState: State<Float>) {
    Box(
        modifier = Modifier
            .size(156.dp)
            .graphicsLayer {
                val p = progressState.value
                val scale = 0.72f + p * 0.85f
                scaleX = scale
                scaleY = scale
                alpha = (1f - p) * 0.42f
            }
            .background(Color.White, CircleShape),
    )
}

@Composable
private fun FloatingBubblesAndSparkles(
    progressState: State<Float>,
    modifier: Modifier = Modifier,
) {
    val sparklePath = remember { Path() }
    val bubbles = remember {
        listOf(
            Triple(0.15f, 0.25f, 26f),
            Triple(0.84f, 0.18f, 20f),
            Triple(0.12f, 0.72f, 34f),
            Triple(0.88f, 0.65f, 28f),
            Triple(0.45f, 0.12f, 16f),
            Triple(0.68f, 0.82f, 22f),
        )
    }
    val sparkles = remember {
        listOf(
            Pair(0.24f, 0.36f),
            Pair(0.78f, 0.32f),
            Pair(0.22f, 0.58f),
            Pair(0.80f, 0.54f),
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val phase = progressState.value * 2f * PI.toFloat()

        bubbles.forEachIndexed { idx, (xFrac, yFrac, radius) ->
            val driftY = sin(phase + idx * 1.1f) * 24f
            val driftX = cos(phase + idx * 0.9f) * 14f
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = radius,
                center = Offset(w * xFrac + driftX, h * yFrac + driftY),
            )
        }

        sparkles.forEachIndexed { idx, (xFrac, yFrac) ->
            val twinkle = 0.5f + 0.5f * sin(phase * 2f + idx * 1.6f)
            val cx = w * xFrac
            val cy = h * yFrac + cos(phase + idx) * 10f
            val r = 10f + twinkle * 8f
            sparklePath.reset()
            sparklePath.apply {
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
                path = sparklePath,
                color = Color.White.copy(alpha = 0.22f + twinkle * 0.25f),
            )
        }
    }
}

package com.littlecall.dialer.ui.components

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlecall.dialer.ui.theme.LittleCallColors

enum class MascotMood {
    IDLE,
    EXCITED_COUNTDOWN,
    CALLING,
    CANCELED,
    PARENT_LOCK,
    EMPTY,
}

/**
 * "Pip" — LittleCall's Duolingo-style animated vector bird mascot,
 * drawn purely with Jetpack Compose Canvas (0 KB asset bloat).
 * All motion is GPU-accelerated through graphicsLayer {}.
 */
@Composable
fun LittleCallMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val infinite = rememberInfiniteTransition(label = "pip_infinite")

    // Gentle breathing / bouncing cycle
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pip_breath",
    )

    // Hop cycle for EXCITED_COUNTDOWN and CALLING
    val hop by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 680
                0f at 0 using FastOutSlowInEasing
                1f at 300 using FastOutSlowInEasing
                0f at 600 using FastOutSlowInEasing
                0f at 680
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "pip_hop",
    )

    // Natural eye blink every ~3.6 seconds
    val blink by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                0f at 0
                0f at 3150
                1f at 3260
                1f at 3340
                0f at 3460
                0f at 3600
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "pip_blink",
    )

    // Periodic friendly wing wave
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0f at 0
                0f at 1600
                1f at 1820
                0.2f at 2020
                1f at 2220
                0f at 2520
                0f at 3200
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "pip_wave",
    )

    // Fast continuous wiggle for sound waves / ringing phone
    val wiggle by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 220, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pip_wiggle",
    )

    // Spring-smoothed mood transitions on container graphicsLayer
    val targetTilt by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.PARENT_LOCK -> -8f
            MascotMood.EMPTY -> -6f
            MascotMood.CANCELED -> 4f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "pip_tilt",
    )

    val targetScale by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.EXCITED_COUNTDOWN, MascotMood.CALLING -> 1.06f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pip_scale",
    )

    val verticalOffsetPx = when (mood) {
        MascotMood.EXCITED_COUNTDOWN -> -hop * 16f
        MascotMood.CALLING -> -hop * 12f
        MascotMood.IDLE -> -breath * 4f
        MascotMood.CANCELED -> -breath * 2.5f
        MascotMood.PARENT_LOCK -> -breath * 3f
        MascotMood.EMPTY -> -breath * 5f
    }

    val dynamicScaleX = when (mood) {
        MascotMood.EXCITED_COUNTDOWN, MascotMood.CALLING -> 1f + (1f - hop) * 0.05f - hop * 0.03f
        else -> 1f + breath * 0.02f
    }

    val dynamicScaleY = when (mood) {
        MascotMood.EXCITED_COUNTDOWN, MascotMood.CALLING -> 1f - (1f - hop) * 0.04f + hop * 0.05f
        else -> 1f - breath * 0.02f
    }

    val dynamicTilt = targetTilt + when (mood) {
        MascotMood.CALLING -> wiggle * 3.5f
        MascotMood.CANCELED -> (breath - 0.5f) * 4f
        MascotMood.EMPTY -> (wave - 0.3f) * 5f
        else -> 0f
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = verticalOffsetPx
                scaleX = targetScale * dynamicScaleX
                scaleY = targetScale * dynamicScaleY
                rotationZ = dynamicTilt
            },
    ) {
        val u = this.size.minDimension / 100f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f

        // Ground shadow oval (subtle)
        val shadowScale = when (mood) {
            MascotMood.EXCITED_COUNTDOWN, MascotMood.CALLING -> 1f - hop * 0.25f
            else -> 1f - breath * 0.06f
        }
        drawOval(
            color = Color(0x1F1E293B),
            topLeft = Offset(cx - 24f * u * shadowScale, 87f * u),
            size = Size(48f * u * shadowScale, 8f * u * shadowScale),
        )

        // Calling mood: radiating joyful sound wave arcs & tiny sparkles
        if (mood == MascotMood.CALLING) {
            val waveAlpha = 0.55f + 0.35f * (0.5f + 0.5f * wiggle)
            drawArc(
                color = Color.White.copy(alpha = waveAlpha),
                startAngle = -50f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(cx + 22f * u, cy - 30f * u),
                size = Size(20f * u, 20f * u),
                style = Stroke(width = 3.2f * u, cap = StrokeCap.Round),
            )
            drawArc(
                color = Color.White.copy(alpha = waveAlpha * 0.8f),
                startAngle = -55f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(cx + 26f * u, cy - 37f * u),
                size = Size(28f * u, 28f * u),
                style = Stroke(width = 2.8f * u, cap = StrokeCap.Round),
            )
            drawArc(
                color = Color.White.copy(alpha = waveAlpha),
                startAngle = 175f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(cx - 42f * u, cy - 30f * u),
                size = Size(20f * u, 20f * u),
                style = Stroke(width = 3.2f * u, cap = StrokeCap.Round),
            )
        }

        // Cute orange feet
        val footLift = if (mood == MascotMood.EXCITED_COUNTDOWN || mood == MascotMood.CALLING) hop * 3f else 0f
        drawRoundRect(
            color = LittleCallColors.PipFeet,
            topLeft = Offset(cx - 18f * u, (78f - footLift) * u),
            size = Size(13f * u, 8f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u),
        )
        drawRoundRect(
            color = LittleCallColors.PipFeet,
            topLeft = Offset(cx + 5f * u, (78f - footLift) * u),
            size = Size(13f * u, 8f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u),
        )

        // Left wing (waves gently in IDLE / CANCELED, points toward top-left ⋮ menu in EMPTY)
        val leftWingAngle = when (mood) {
            MascotMood.EMPTY -> 52f + wave * 18f
            MascotMood.IDLE -> 8f + wave * 34f
            MascotMood.CANCELED -> 18f + wave * 28f
            MascotMood.CALLING -> 28f + wiggle * 16f
            MascotMood.EXCITED_COUNTDOWN -> 32f + wiggle * 14f
            MascotMood.PARENT_LOCK -> 6f
        }
        withTransform({
            rotate(degrees = leftWingAngle, pivot = Offset(cx - 26f * u, 50f * u))
        }) {
            drawOval(
                color = LittleCallColors.PipWing,
                topLeft = Offset(cx - 41f * u, 45f * u),
                size = Size(19f * u, 28f * u),
            )
            drawOval(
                color = LittleCallColors.PipBodyShade,
                topLeft = Offset(cx - 41f * u, 45f * u),
                size = Size(19f * u, 28f * u),
                style = Stroke(width = 2.2f * u),
            )
        }

        // Right wing (holds ringing phone in EXCITED_COUNTDOWN)
        val rightWingAngle = when (mood) {
            MascotMood.EXCITED_COUNTDOWN -> -38f + wiggle * 12f
            MascotMood.CALLING -> -28f - wiggle * 16f
            MascotMood.IDLE -> -8f
            MascotMood.PARENT_LOCK -> -14f
            MascotMood.CANCELED -> -10f
            MascotMood.EMPTY -> -10f
        }
        withTransform({
            rotate(degrees = rightWingAngle, pivot = Offset(cx + 26f * u, 50f * u))
        }) {
            drawOval(
                color = LittleCallColors.PipWing,
                topLeft = Offset(cx + 22f * u, 45f * u),
                size = Size(19f * u, 28f * u),
            )
            drawOval(
                color = LittleCallColors.PipBodyShade,
                topLeft = Offset(cx + 22f * u, 45f * u),
                size = Size(19f * u, 28f * u),
                style = Stroke(width = 2.2f * u),
            )

            // Tiny ringing phone prop during 3-second countdown
            if (mood == MascotMood.EXCITED_COUNTDOWN) {
                rotate(degrees = wiggle * 10f, pivot = Offset(cx + 38f * u, 52f * u)) {
                    drawRoundRect(
                        color = LittleCallColors.CallGreen,
                        topLeft = Offset(cx + 32f * u, 39f * u),
                        size = Size(14f * u, 22f * u),
                        cornerRadius = CornerRadius(4f * u, 4f * u),
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(cx + 34.2f * u, 42f * u),
                        size = Size(9.6f * u, 13f * u),
                        cornerRadius = CornerRadius(2f * u, 2f * u),
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 1.4f * u,
                        center = Offset(cx + 39f * u, 58f * u),
                    )
                }
            }
        }

        // Cute 2-feather head tuft
        val tuftPath = Path().apply {
            moveTo(cx - 4f * u, 20f * u)
            quadraticTo(cx - 10f * u, 6f * u, cx - 1f * u, 11f * u)
            quadraticTo(cx + 5f * u, 4f * u, cx + 6f * u, 19f * u)
            close()
        }
        drawPath(path = tuftPath, color = LittleCallColors.PipBody)
        drawPath(
            path = tuftPath,
            color = LittleCallColors.PipBodyShade,
            style = Stroke(width = 2f * u, join = StrokeJoin.Round),
        )

        // Plump round body
        drawOval(
            color = LittleCallColors.PipBody,
            topLeft = Offset(cx - 32f * u, 18f * u),
            size = Size(64f * u, 64f * u),
        )
        // Lower belly warm shading arc
        drawOval(
            color = LittleCallColors.PipBelly,
            topLeft = Offset(cx - 21f * u, 48f * u),
            size = Size(42f * u, 29f * u),
        )
        // Crisp warm cartoon outline
        drawOval(
            color = LittleCallColors.PipBodyShade,
            topLeft = Offset(cx - 32f * u, 18f * u),
            size = Size(64f * u, 64f * u),
            style = Stroke(width = 2.6f * u),
        )

        // Soft forehead highlight
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - 16f * u, 22f * u),
            size = Size(18f * u, 7f * u),
        )

        // Rosy cheeks
        drawOval(
            color = LittleCallColors.PipCheek.copy(alpha = 0.65f),
            topLeft = Offset(cx - 24f * u, 46f * u),
            size = Size(10f * u, 6.5f * u),
        )
        drawOval(
            color = LittleCallColors.PipCheek.copy(alpha = 0.65f),
            topLeft = Offset(cx + 14f * u, 46f * u),
            size = Size(10f * u, 6.5f * u),
        )

        // Eyes
        val leftEyeCenter = Offset(cx - 12f * u, 40f * u)
        val rightEyeCenter = Offset(cx + 12f * u, 40f * u)
        drawMascotEyes(
            mood = mood,
            blink = blink,
            leftCenter = leftEyeCenter,
            rightCenter = rightEyeCenter,
            u = u,
        )

        // Tiny round glasses for PARENT_LOCK mood
        if (mood == MascotMood.PARENT_LOCK) {
            val glassColor = LittleCallColors.DeepInk
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = 9.5f * u,
                center = leftEyeCenter,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = 9.5f * u,
                center = rightEyeCenter,
            )
            drawCircle(
                color = glassColor,
                radius = 9.5f * u,
                center = leftEyeCenter,
                style = Stroke(width = 2.2f * u),
            )
            drawCircle(
                color = glassColor,
                radius = 9.5f * u,
                center = rightEyeCenter,
                style = Stroke(width = 2.2f * u),
            )
            drawLine(
                color = glassColor,
                start = Offset(cx - 2.5f * u, 40f * u),
                end = Offset(cx + 2.5f * u, 40f * u),
                strokeWidth = 2.2f * u,
                cap = StrokeCap.Round,
            )
        }

        // Cute rounded triangular beak
        val beakOpen = if (mood == MascotMood.CALLING || mood == MascotMood.EXCITED_COUNTDOWN) 2.6f * u else 0f
        val topBeak = Path().apply {
            moveTo(cx - 7.5f * u, 46.5f * u)
            quadraticTo(cx, 43.2f * u, cx + 7.5f * u, 46.5f * u)
            quadraticTo(cx, 53.5f * u + beakOpen * 0.2f, cx - 7.5f * u, 46.5f * u)
            close()
        }
        drawPath(path = topBeak, color = LittleCallColors.PipBeak)
        drawPath(
            path = topBeak,
            color = LittleCallColors.PipBeakShade,
            style = Stroke(width = 1.6f * u, join = StrokeJoin.Round),
        )
        if (beakOpen > 0f) {
            drawOval(
                color = Color(0xFFB43318),
                topLeft = Offset(cx - 4.2f * u, 49f * u),
                size = Size(8.4f * u, beakOpen + 2f * u),
            )
        }

        // Tiny floating comforting heart in CANCELED mood
        if (mood == MascotMood.CANCELED) {
            val hy = (18f - breath * 5f) * u
            val hx = cx + 28f * u
            val heart = Path().apply {
                moveTo(hx, hy + 5f * u)
                cubicTo(hx - 8f * u, hy, hx - 7f * u, hy - 8f * u, hx, hy - 3.5f * u)
                cubicTo(hx + 7f * u, hy - 8f * u, hx + 8f * u, hy, hx, hy + 5f * u)
                close()
            }
            drawPath(path = heart, color = Color(0xFFFF6B81).copy(alpha = 0.9f))
        }

        // Subtle curved pointer arrow toward top-left ⋮ menu in EMPTY mood
        if (mood == MascotMood.EMPTY) {
            drawArc(
                color = LittleCallColors.ParentBlue.copy(alpha = 0.85f),
                startAngle = 165f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(cx - 52f * u, 14f * u),
                size = Size(24f * u, 28f * u),
                style = Stroke(width = 2.8f * u, cap = StrokeCap.Round),
            )
            val tipX = cx - 49f * u
            val tipY = 17f * u
            val arrowHead = Path().apply {
                moveTo(tipX, tipY)
                lineTo(tipX - 3.5f * u, tipY + 6f * u)
                moveTo(tipX, tipY)
                lineTo(tipX + 5.5f * u, tipY + 2.5f * u)
            }
            drawPath(
                path = arrowHead,
                color = LittleCallColors.ParentBlue,
                style = Stroke(width = 2.8f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

private fun DrawScope.drawMascotEyes(
    mood: MascotMood,
    blink: Float,
    leftCenter: Offset,
    rightCenter: Offset,
    u: Float,
) {
    when (mood) {
        MascotMood.CALLING -> {
            // Joyful happy curved ^ ^ eyes
            listOf(leftCenter, rightCenter).forEach { center ->
                drawArc(
                    color = LittleCallColors.DeepInk,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(center.x - 6.5f * u, center.y - 4f * u),
                    size = Size(13f * u, 11f * u),
                    style = Stroke(width = 3.2f * u, cap = StrokeCap.Round),
                )
            }
        }
        MascotMood.CANCELED -> {
            // Gentle comforting smiling arc eyes
            listOf(leftCenter, rightCenter).forEach { center ->
                drawArc(
                    color = LittleCallColors.DeepInk,
                    startAngle = 205f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(center.x - 6f * u, center.y - 3f * u),
                    size = Size(12f * u, 9f * u),
                    style = Stroke(width = 2.8f * u, cap = StrokeCap.Round),
                )
            }
        }
        else -> {
            val isWide = mood == MascotMood.EXCITED_COUNTDOWN
            val eyeRadius = if (isWide) 8f * u else 7.2f * u
            val pupilRadius = if (isWide) 4.4f * u else 4f * u
            val blinkScale = (1f - blink).coerceIn(0.08f, 1f)

            listOf(leftCenter, rightCenter).forEach { center ->
                if (blinkScale < 0.25f) {
                    drawLine(
                        color = LittleCallColors.DeepInk,
                        start = Offset(center.x - 6f * u, center.y),
                        end = Offset(center.x + 6f * u, center.y),
                        strokeWidth = 2.8f * u,
                        cap = StrokeCap.Round,
                    )
                } else {
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(center.x - eyeRadius, center.y - eyeRadius * blinkScale),
                        size = Size(eyeRadius * 2f, eyeRadius * 2f * blinkScale),
                    )
                    drawOval(
                        color = LittleCallColors.DeepInk,
                        topLeft = Offset(
                            center.x - pupilRadius,
                            center.y - pupilRadius * blinkScale,
                        ),
                        size = Size(pupilRadius * 2f, pupilRadius * 2f * blinkScale),
                    )
                    // Catchlight sparkle dots
                    drawCircle(
                        color = Color.White,
                        radius = (if (isWide) 2.2f else 1.8f) * u,
                        center = Offset(center.x - 1.6f * u, center.y - 1.8f * u),
                    )
                    if (isWide) {
                        drawCircle(
                            color = Color.White,
                            radius = 1.1f * u,
                            center = Offset(center.x + 2f * u, center.y + 1.5f * u),
                        )
                    }
                }
            }
        }
    }
}

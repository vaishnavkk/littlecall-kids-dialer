package com.littlecall.dialer.ui.components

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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.ui.theme.LittleCallColors
import com.littlecall.dialer.ui.theme.LittleCallDimens
import com.littlecall.dialer.ui.theme.LittleCallTextStyles
import com.littlecall.dialer.ui.theme.TactileCardPalette
import kotlinx.coroutines.delay

/**
 * Duolingo-style tactile 3D press-down contact card.
 * All animated properties are read strictly inside graphicsLayer {} lambdas
 * for zero recompositions per frame at 60/120fps.
 */
@Composable
fun TactileContactCard(
    index: Int,
    contact: SafeContact,
    palette: TactileCardPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val kidName = contact.displayKidName
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val lipHeightDp = LittleCallDimens.CardLipHeight
    val lipPx = with(density) { lipHeightDp.toPx() }
    val pillLipPx = with(density) { 4.dp.toPx() }
    val cornerShape = remember { RoundedCornerShape(LittleCallDimens.CardCornerRadius) }
    val cardGradient = remember(palette) {
        Brush.verticalGradient(colors = listOf(palette.surfaceHighlight, palette.surface))
    }
    val callPillGradient = remember {
        Brush.verticalGradient(colors = listOf(LittleCallColors.CallGreenTop, LittleCallColors.CallGreen))
    }

    // Staggered spring entrance (read in layer phase only)
    val slideOffsetX = remember(contact.id) { Animatable(180f) }
    val enterAlpha = remember(contact.id) { Animatable(0f) }

    LaunchedEffect(contact.id) {
        delay((index.coerceAtMost(5)) * 55L)
        slideOffsetX.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    LaunchedEffect(contact.id) {
        delay((index.coerceAtMost(5)) * 55L)
        enterAlpha.animateTo(1f, animationSpec = tween(durationMillis = 220))
    }

    // Physical 3D press-down offset (State read only inside graphicsLayer)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var tapReactionCount by remember(contact.id) { mutableIntStateOf(0) }
    val pressOffsetState = animateFloatAsState(
        targetValue = if (isPressed) lipPx * 0.92f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "tactile_press_y",
    )
    val pressScaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tactile_press_scale",
    )

    // Gentle avatar bob + subtle periodic phone wiggle (States read only inside graphicsLayer)
    val infinite = rememberInfiniteTransition(label = "card_idle_$index")
    val avatarBobState = infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1750 + (index % 4) * 200,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "card_avatar_bob",
    )

    val phoneWiggleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2600
                0f at 0 using LinearEasing
                -12f at 120 using LinearEasing
                12f at 240 using LinearEasing
                -9f at 350 using LinearEasing
                9f at 460 using LinearEasing
                0f at 600 using LinearEasing
                0f at 2600 using LinearEasing
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "card_phone_wiggle",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = slideOffsetX.value
                alpha = enterAlpha.value
                scaleX = pressScaleState.value
                scaleY = pressScaleState.value
            }
            .padding(bottom = lipHeightDp),
    ) {
        // Chunky 3D bottom lip anchored beneath the card face
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = lipPx }
                .clip(cornerShape)
                .background(palette.lip),
        )

        // Tactile face that physically presses down into the lip
        Surface(
            shape = cornerShape,
            color = Color.Transparent,
            border = BorderStroke(2.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = LittleCallDimens.CardMinHeight)
                .graphicsLayer { translationY = pressOffsetState.value }
                .clip(cornerShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        tapReactionCount += 1
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onClick()
                    },
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardGradient)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ContactAvatar(
                    name = kidName,
                    photoUri = contact.photoUri,
                    avatarId = contact.avatarId,
                    reactionTrigger = tapReactionCount,
                    staggerIndex = index,
                    size = LittleCallDimens.AvatarSize,
                    borderColor = Color.White,
                    borderWidth = 4.dp,
                    modifier = Modifier.graphicsLayer {
                        translationY = avatarBobState.value
                    },
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kidName,
                        style = LittleCallTextStyles.KidContactName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap to call",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.secondaryText.copy(alpha = 0.85f),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier.padding(bottom = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .graphicsLayer { translationY = pillLipPx }
                            .clip(CircleShape)
                            .background(LittleCallColors.CallGreenLip),
                    )
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .graphicsLayer {
                                translationY = pressOffsetState.value * 0.35f
                                rotationZ = phoneWiggleState.value
                            }
                            .clip(CircleShape)
                            .background(callPillGradient)
                            .border(2.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call $kidName",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }
        }
    }
}

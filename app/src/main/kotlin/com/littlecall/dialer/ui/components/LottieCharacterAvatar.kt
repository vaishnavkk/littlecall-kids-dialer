package com.littlecall.dialer.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.RenderMode
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.LottieDynamicProperty
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import kotlinx.coroutines.delay

private val IdleClip = LottieClipSpec.Frame(
    min = LottieCharacters.IDLE_START_FRAME,
    max = LottieCharacters.IDLE_END_FRAME,
)

private val DelightClip = LottieClipSpec.Frame(
    min = LottieCharacters.DELIGHT_START_FRAME,
    max = LottieCharacters.DELIGHT_END_FRAME,
)

/**
 * Renders a cached offline Lottie character rig with dynamic color overrides
 * and zero-recomposition progress lambdas (progress = { progress }).
 */
@Composable
fun LottieCharacterAvatar(
    character: LottieCharacterAvatar,
    fallbackInitial: String,
    reactionTrigger: Int = 0,
    playDelightLoop: Boolean = false,
    staggerIndex: Int = 0,
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(character.rawRes),
    )

    var burstActive by remember(character.id) { mutableStateOf(false) }

    LaunchedEffect(reactionTrigger) {
        if (reactionTrigger > 0) {
            burstActive = true
            delay(1_650L)
            burstActive = false
        }
    }

    val isDelight = playDelightLoop || burstActive

    key(character.id) {
        val dynamicPropertyList = buildList<LottieDynamicProperty<*>> {
            character.skinColor?.let { c ->
                add(
                    rememberLottieDynamicProperty(
                        property = LottieProperty.COLOR,
                        value = c.toArgb(),
                        keyPath = arrayOf("skin", "**"),
                    ),
                )
                for (hand in listOf("arm_left" to "hand_left", "arm_right" to "hand_right")) {
                    add(
                        rememberLottieDynamicProperty(
                            property = LottieProperty.COLOR,
                            value = c.toArgb(),
                            keyPath = arrayOf(hand.first, hand.second, "**"),
                        ),
                    )
                }
            }
            character.hairColor?.let { c ->
                add(
                    rememberLottieDynamicProperty(
                        property = LottieProperty.COLOR,
                        value = c.toArgb(),
                        keyPath = arrayOf("hair", "**"),
                    ),
                )
                add(
                    rememberLottieDynamicProperty(
                        property = LottieProperty.STROKE_COLOR,
                        value = c.toArgb(),
                        keyPath = arrayOf("hair", "**"),
                    ),
                )
            }
            character.shirtColor?.let { c ->
                add(
                    rememberLottieDynamicProperty(
                        property = LottieProperty.COLOR,
                        value = c.toArgb(),
                        keyPath = arrayOf("shirt", "shoulders_g", "**"),
                    ),
                )
                for (sleeve in listOf("arm_left" to "sleeve_left", "arm_right" to "sleeve_right")) {
                    add(
                        rememberLottieDynamicProperty(
                            property = LottieProperty.COLOR,
                            value = c.toArgb(),
                            keyPath = arrayOf(sleeve.first, sleeve.second, "**"),
                        ),
                    )
                }
            }
            character.glassesColor?.let { c ->
                add(
                    rememberLottieDynamicProperty(
                        property = LottieProperty.STROKE_COLOR,
                        value = c.toArgb(),
                        keyPath = arrayOf("glasses", "**"),
                    ),
                )
            }
            character.accentColor?.let { c ->
                for (petal in listOf("p1", "p2", "p3", "p4", "p5")) {
                    add(
                        rememberLottieDynamicProperty(
                            property = LottieProperty.COLOR,
                            value = c.toArgb(),
                            keyPath = arrayOf("accent", petal, "**"),
                        ),
                    )
                }
            }
        }
        val dynamicProps = rememberLottieDynamicProperties(
            *dynamicPropertyList.toTypedArray(),
        )

        // Subtle speed offset per card so siblings don't blink in robotic unison
        val idleSpeed = remember(staggerIndex) { 0.92f + (staggerIndex % 4) * 0.06f }

        val progress by animateLottieCompositionAsState(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            clipSpec = if (isDelight) DelightClip else IdleClip,
            speed = if (isDelight) 1.0f else idleSpeed,
            restartOnPlay = isDelight,
        )

        if (composition == null) {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = fallbackInitial,
                    color = Color(0xFF1E293B),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        } else {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                dynamicProperties = dynamicProps,
                renderMode = RenderMode.AUTOMATIC,
                enableMergePaths = false,
                contentScale = ContentScale.Crop,
                modifier = modifier.fillMaxSize(),
            )
        }
    }
}

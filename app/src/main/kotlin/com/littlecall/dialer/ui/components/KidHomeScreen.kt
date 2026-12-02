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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.data.SafeContact
import kotlinx.coroutines.delay

private val RowBackgrounds = listOf(
    Color(0xFFF0F9FF),
    Color(0xFFF0FDF4),
    Color(0xFFFFFBEB),
    Color(0xFFFDF2F8),
    Color(0xFFF5F3FF),
    Color(0xFFECFEFF),
)

@Composable
fun KidHomeScreen(
    contacts: List<SafeContact>,
    maxContacts: Int,
    onContactClick: (SafeContact) -> Unit,
    onOpenParentMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .navigationBarsPadding(),
    ) {
        CompactKidTopBar(
            savedCount = contacts.size,
            maxContacts = maxContacts,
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
            ) {
                itemsIndexed(
                    items = contacts,
                    key = { _, contact -> contact.id },
                ) { index, contact ->
                    KidContactRow(
                        index = index,
                        contact = contact,
                        backgroundColor = RowBackgrounds[index % RowBackgrounds.size],
                        onClick = { onContactClick(contact) },
                    )
                    if (index < contacts.lastIndex) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = Color(0xFFE2E8F0),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactKidTopBar(
    savedCount: Int,
    maxContacts: Int,
    onMenuClick: () -> Unit,
) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Parent Menu",
                    tint = Color(0xFF334155),
                    modifier = Modifier.size(28.dp),
                )
            }

            Text(
                text = "Tap to Call",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f),
            )

            Surface(
                color = Color(0xFFDCFCE7),
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$savedCount / $maxContacts Safe",
                        color = Color(0xFF15803D),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun KidContactRow(
    index: Int,
    contact: SafeContact,
    backgroundColor: Color,
    onClick: () -> Unit,
) {
    val kidName = contact.displayKidName

    // Staggered slide-in animation on appearance
    val slideOffsetX = remember(contact.id) { Animatable(240f) }
    val enterAlpha = remember(contact.id) { Animatable(0f) }

    LaunchedEffect(contact.id) {
        delay(index * 70L)
        slideOffsetX.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    LaunchedEffect(contact.id) {
        delay(index * 70L)
        enterAlpha.animateTo(1f, animationSpec = tween(durationMillis = 260))
    }

    // Bouncy spring press feedback
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "row_press_scale",
    )

    // Continuous playful avatar bobbing + ringing-phone wiggle
    val infiniteTransition = rememberInfiniteTransition(label = "kid_row_idle_$index")
    val bobOffsetY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1600 + (index % 3) * 220,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "avatar_bob",
    )

    val phoneWiggle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2200
                0f at 0 using LinearEasing
                -14f at 120 using LinearEasing
                14f at 240 using LinearEasing
                -12f at 360 using LinearEasing
                12f at 480 using LinearEasing
                -6f at 580 using LinearEasing
                0f at 700 using LinearEasing
                0f at 2200 using LinearEasing
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "phone_wiggle",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = slideOffsetX.value
                alpha = enterAlpha.value
                scaleX = pressScale
                scaleY = pressScale
            }
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContactAvatar(
            name = kidName,
            photoUri = contact.photoUri,
            size = 78.dp,
            borderColor = Color.White,
            borderWidth = 3.dp,
            modifier = Modifier.graphicsLayer {
                translationY = bobOffsetY
            },
        )

        Spacer(modifier = Modifier.width(18.dp))

        Text(
            text = kidName,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Box(
            modifier = Modifier
                .size(62.dp)
                .graphicsLayer {
                    rotationZ = phoneWiggle
                }
                .clip(CircleShape)
                .background(Color(0xFF16A34A)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Call $kidName",
                tint = Color.White,
                modifier = Modifier.size(34.dp),
            )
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
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color(0xFFDBEAFE)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = null,
                tint = Color(0xFF2563EB),
                modifier = Modifier.size(48.dp),
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "No Safe Contacts Yet",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Parents: Tap the ⋮ menu in the top-left corner to add trusted family contacts.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF475569),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            color = Color(0xFF2563EB),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.clickable(onClick = onOpenParentMenu),
        ) {
            Text(
                text = "Open Parent Setup",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            )
        }
    }
}

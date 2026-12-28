package com.littlecall.dialer.ui.components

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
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
    mascotMood: MascotMood,
    onContactClick: (SafeContact) -> Unit,
    onOpenParentMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeMood = if (contacts.isEmpty()) MascotMood.EMPTY else mascotMood
    val heroController = rememberAntiGravityHeroController()
    val cardAnchors = remember { mutableStateMapOf<String, Offset>() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LittleCallColors.CreamBackground)
            .navigationBarsPadding()
            .onGloballyPositioned { coords ->
                heroController.setRootBounds(
                    width = coords.size.width.toFloat(),
                    height = coords.size.height.toFloat(),
                    originInRoot = coords.positionInRoot(),
                )
            },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CompactKidTopBar(
                onMenuClick = onOpenParentMenu,
                onBottomPositioned = { bottomYInRoot ->
                    heroController.setCeilingYInRoot(bottomYInRoot)
                },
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
                        top = 16.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(
                        items = contacts,
                        key = { _, contact -> contact.id },
                        contentType = { _, _ -> "contact_card" },
                    ) { index, contact ->
                        val palette = LittleCallColors.CardPalettes[
                            index % LittleCallColors.CardPalettes.size
                        ]
                        TactileContactCard(
                            index = index,
                            contact = contact,
                            palette = palette,
                            onClick = {
                                cardAnchors[contact.id]?.let {
                                    heroController.shootWebToInRoot(it)
                                }
                                onContactClick(contact)
                            },
                            modifier = Modifier.onGloballyPositioned { coords ->
                                val p = coords.positionInRoot()
                                cardAnchors[contact.id] = Offset(
                                    p.x + coords.size.width / 2f,
                                    p.y + coords.size.height / 2f,
                                )
                            },
                        )
                    }
                }
            }
        }

        // Root-level unclipped anti-gravity Spider-Hero overlay
        if (contacts.isNotEmpty()) {
            SpiderHeroOverlay(
                controller = heroController,
                mood = if (activeMood == MascotMood.CANCELED) MascotMood.CANCELED else MascotMood.IDLE,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun CompactKidTopBar(
    onMenuClick: () -> Unit,
    onBottomPositioned: (Float) -> Unit,
) {
    Surface(
        color = LittleCallColors.SurfaceWhite,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                onBottomPositioned(coords.positionInRoot().y + coords.size.height.toFloat())
            },
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SpiderHeroMascot(
                    mood = MascotMood.EMPTY,
                    darkBackdrop = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Ready to Swing!",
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

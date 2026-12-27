package com.littlecall.dialer.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.ui.components.CallingCountdownOverlay
import com.littlecall.dialer.ui.components.KidHomeScreen
import com.littlecall.dialer.ui.components.MascotMood
import com.littlecall.dialer.ui.components.ParentMathLockDialog
import com.littlecall.dialer.ui.components.ParentMenuScreen
import com.littlecall.dialer.util.CallHelper
import com.littlecall.dialer.util.TtsHelper
import kotlinx.coroutines.delay

@Composable
fun LittleCallApp(
    viewModel: LittleCallViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var callingContact by remember { mutableStateOf<SafeContact?>(null) }
    var showMathLock by remember { mutableStateOf(false) }
    var showParentMenu by remember { mutableStateOf(false) }
    var showCanceledMood by remember { mutableStateOf(false) }

    val ttsHelper = remember { TtsHelper(context) }
    DisposableEffect(Unit) {
        onDispose { ttsHelper.shutdown() }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (!CallHelper.hasCallPermission(context)) {
            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    LaunchedEffect(showCanceledMood) {
        if (showCanceledMood) {
            delay(2_800L)
            showCanceledMood = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = showParentMenu,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it / 3 } + fadeOut())
                }
            },
            label = "kid_parent_switch",
        ) { inParentMenu ->
            if (inParentMenu) {
                ParentMenuScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    ttsHelper = ttsHelper,
                    onClose = { showParentMenu = false },
                )
            } else {
                KidHomeScreen(
                    contacts = uiState.contacts,
                    countBadgeText = uiState.countBadgeText,
                    mascotMood = if (showCanceledMood) MascotMood.CANCELED else MascotMood.IDLE,
                    onContactClick = { contact ->
                        showCanceledMood = false
                        callingContact = contact
                    },
                    onOpenParentMenu = { showMathLock = true },
                )
            }
        }

        callingContact?.let { contact ->
            CallingCountdownOverlay(
                contact = contact,
                voiceReadoutEnabled = uiState.settings.voiceReadoutEnabled,
                voiceLanguage = uiState.settings.voiceLanguage,
                ttsHelper = ttsHelper,
                onCancel = {
                    callingContact = null
                    showCanceledMood = true
                },
                onCallFinished = { callingContact = null },
            )
        }

        if (showMathLock) {
            ParentMathLockDialog(
                onDismiss = { showMathLock = false },
                onUnlocked = {
                    showMathLock = false
                    showParentMenu = true
                },
            )
        }
    }
}

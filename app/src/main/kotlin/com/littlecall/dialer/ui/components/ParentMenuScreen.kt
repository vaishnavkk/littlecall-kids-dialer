package com.littlecall.dialer.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.littlecall.dialer.data.MAX_OPTIONAL_CONTACT_LIMIT
import com.littlecall.dialer.data.MIN_OPTIONAL_CONTACT_LIMIT
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.ui.LittleCallUiState
import com.littlecall.dialer.ui.LittleCallViewModel
import com.littlecall.dialer.ui.theme.LittleCallColors
import com.littlecall.dialer.ui.theme.LittleCallDimens
import com.littlecall.dialer.ui.theme.LittleCallTextStyles
import com.littlecall.dialer.util.CallHelper
import com.littlecall.dialer.util.PickedContactInfo
import com.littlecall.dialer.util.TtsHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ParentMenuScreen(
    uiState: LittleCallUiState,
    viewModel: LittleCallViewModel,
    ttsHelper: TtsHelper,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddManualDialog by remember { mutableStateOf(false) }
    var importedContactDraft by remember { mutableStateOf<PickedContactInfo?>(null) }
    var editingContact by remember { mutableStateOf<SafeContact?>(null) }
    var confirmResetStep by remember { mutableStateOf(false) }
    var hasCallPermission by remember { mutableStateOf(CallHelper.hasCallPermission(context)) }

    BackHandler(onBack = onClose)

    val addressBookLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        viewModel.readAddressBookContact(uri) { picked ->
            if (picked == null || picked.phoneNumber.isBlank()) {
                scope.launch {
                    snackbarHostState.showSnackbar("Selected contact does not have a phone number.")
                }
            } else {
                importedContactDraft = picked
            }
        }
    }

    fun launchAddressBookPicker() {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
        addressBookLauncher.launch(intent)
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchAddressBookPicker()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Contacts permission is needed to pick from your address book.")
            }
        }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCallPermission = granted
    }

    Scaffold(
        containerColor = LittleCallColors.ParentSurface,
        topBar = {
            Surface(shadowElevation = 1.dp, color = LittleCallColors.SurfaceWhite) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = LittleCallColors.SurfaceWhite,
                        titleContentColor = LittleCallColors.DeepInk,
                    ),
                    title = {
                        Column {
                            Text(
                                text = "Parent Settings",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = uiState.countBadgeText + if (!uiState.settings.isContactLimitEnabled) " • Unlimited" else "",
                                fontSize = 12.sp,
                                color = LittleCallColors.MutedSlate,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Kid Screen",
                                tint = LittleCallColors.DeepInk,
                            )
                        }
                    },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Section 1: Add Safe Contacts
            item(key = "add_contacts_card") {
                SectionLabel("ADD TRUSTED CONTACTS")
                Spacer(modifier = Modifier.height(8.dp))
                GroupedParentCard {
                    Text(
                        text = if (uiState.settings.isContactLimitEnabled) {
                            "${uiState.contacts.size} of ${uiState.settings.maxContacts} contacts added"
                        } else {
                            "${uiState.contacts.size} contacts added (Unlimited)"
                        },
                        style = LittleCallTextStyles.ParentCardTitle,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (uiState.canAddMoreContacts) {
                            "Import from your address book or add a family member manually with a Kid's Call Name."
                        } else {
                            "Your custom contact limit (${uiState.settings.maxContacts}) is reached. Turn off or increase the limit below to add more."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = LittleCallColors.MutedSlate,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.READ_CONTACTS,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    launchAddressBookPicker()
                                } else {
                                    contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                }
                            },
                            enabled = uiState.canAddMoreContacts,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LittleCallColors.ParentBlue,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Contacts,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Phone Book", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showAddManualDialog = true },
                            enabled = uiState.canAddMoreContacts,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, LittleCallColors.ParentBlueBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (uiState.canAddMoreContacts) LittleCallColors.ParentBlue else LittleCallColors.MutedSlate,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Manual",
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.canAddMoreContacts) LittleCallColors.ParentBlue else LittleCallColors.MutedSlate,
                            )
                        }
                    }
                }
            }

            // Section 2: Saved Contacts List
            if (uiState.contacts.isNotEmpty()) {
                item(key = "saved_contacts_header") {
                    SectionLabel("SAVED CONTACTS (${uiState.contacts.size}) • TOP TO BOTTOM")
                }

                itemsIndexed(
                    items = uiState.contacts,
                    key = { _, contact -> contact.id },
                ) { index, contact ->
                    ParentContactCard(
                        contact = contact,
                        canMoveUp = index > 0,
                        canMoveDown = index < uiState.contacts.lastIndex,
                        onMoveUp = { viewModel.moveContactUp(contact.id) },
                        onMoveDown = { viewModel.moveContactDown(contact.id) },
                        onEdit = { editingContact = contact },
                        onDelete = { viewModel.removeContact(contact) },
                    )
                }
            }

            // Section 3: Preferences (Optional Contact Limit + Voice)
            item(key = "preferences_card") {
                SectionLabel("SAFETY & VOICE PREFERENCES")
                Spacer(modifier = Modifier.height(8.dp))
                GroupedParentCard {
                    // Optional Contact Limit toggle (OFF = Unlimited by default)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Limit Contacts",
                                style = LittleCallTextStyles.ParentCardTitle,
                            )
                            Text(
                                text = if (uiState.settings.isContactLimitEnabled) {
                                    "Custom cap active: max ${uiState.settings.maxContacts} contacts"
                                } else {
                                    "OFF — Unlimited trusted contacts"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LittleCallColors.MutedSlate,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = uiState.settings.isContactLimitEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.setContactLimitEnabled(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = LittleCallColors.ParentBlue,
                            ),
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.settings.isContactLimitEnabled,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = LittleCallColors.ParentBlueSoft,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, LittleCallColors.ParentBlueBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Maximum Contacts",
                                        fontWeight = FontWeight.SemiBold,
                                        color = LittleCallColors.DeepInk,
                                        fontSize = 14.sp,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = LittleCallColors.SurfaceWhite,
                                            border = BorderStroke(1.dp, LittleCallColors.ParentBlueBorder),
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    viewModel.setMaxContacts(uiState.settings.maxContacts - 1)
                                                },
                                                enabled = uiState.settings.maxContacts > MIN_OPTIONAL_CONTACT_LIMIT,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Remove,
                                                    contentDescription = "Decrease limit",
                                                    tint = LittleCallColors.ParentBlue,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${uiState.settings.maxContacts}",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LittleCallColors.ParentBlue,
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = LittleCallColors.SurfaceWhite,
                                            border = BorderStroke(1.dp, LittleCallColors.ParentBlueBorder),
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    viewModel.setMaxContacts(uiState.settings.maxContacts + 1)
                                                },
                                                enabled = uiState.settings.maxContacts < MAX_OPTIONAL_CONTACT_LIMIT,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Increase limit",
                                                    tint = LittleCallColors.ParentBlue,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp),
                        color = LittleCallColors.WarmDivider,
                    )

                    // Voice Readout Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Voice Readout",
                                style = LittleCallTextStyles.ParentCardTitle,
                            )
                            Text(
                                text = "Speak announcement during 3-second countdown",
                                style = MaterialTheme.typography.bodySmall,
                                color = LittleCallColors.MutedSlate,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = uiState.settings.voiceReadoutEnabled,
                            onCheckedChange = { viewModel.setVoiceReadoutEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = LittleCallColors.ParentBlue,
                            ),
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp),
                        color = LittleCallColors.WarmDivider,
                    )

                    // Indian Voice Language Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Indian Voice Language",
                            style = LittleCallTextStyles.ParentCardTitle,
                        )
                        OutlinedButton(
                            onClick = {
                                ttsHelper.speakTestVoice(uiState.settings.voiceLanguage)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LittleCallColors.ParentBlueBorder),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = LittleCallColors.ParentBlue,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Test Voice",
                                fontWeight = FontWeight.Bold,
                                color = LittleCallColors.ParentBlue,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VoiceLanguage.entries.forEach { language ->
                            val selected = uiState.settings.voiceLanguage == language
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setVoiceLanguage(language) },
                                label = {
                                    Text(
                                        language.displayName,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LittleCallColors.ParentBlueSoft,
                                    selectedLabelColor = LittleCallColors.ParentBlue,
                                ),
                            )
                        }
                    }

                    if (!hasCallPermission) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = LittleCallColors.WarmDivider,
                        )
                        OutlinedButton(
                            onClick = {
                                callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Allow Direct Calling (Optional)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Section 4: Danger Zone / Two-step Reset
            item(key = "reset_card") {
                SectionLabel("RESET")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFFFF5F5),
                    shape = RoundedCornerShape(LittleCallDimens.ParentCardRadius),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        if (!confirmResetStep) {
                            OutlinedButton(
                                onClick = { confirmResetStep = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = LittleCallColors.CancelRedLip,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reset All Contacts & Settings", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "Are you sure? This will remove all saved contacts and restore default settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LittleCallColors.CancelRedLip,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                TextButton(
                                    onClick = { confirmResetStep = false },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Cancel", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        viewModel.resetAll()
                                        confirmResetStep = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("All contacts and settings reset.")
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LittleCallColors.CancelRed,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Confirm Reset", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showAddManualDialog) {
        ContactEditorDialog(
            existingContact = null,
            onDismiss = { showAddManualDialog = false },
            onSave = { kidName, realName, number, photoUri, avatarId, _ ->
                viewModel.addContact(
                    kidCallName = kidName,
                    realContactName = realName,
                    phoneNumber = number,
                    pickedPhotoUri = photoUri,
                    avatarId = avatarId,
                ) { added ->
                    if (!added) {
                        scope.launch { snackbarHostState.showSnackbar("Contact limit reached.") }
                    }
                }
                showAddManualDialog = false
            },
        )
    }

    importedContactDraft?.let { draft ->
        ContactEditorDialog(
            existingContact = null,
            importedContact = draft,
            onDismiss = {
                viewModel.discardUnusedPhoto(draft.photoUri)
                importedContactDraft = null
            },
            onSave = { kidName, realName, number, photoUri, avatarId, removePhoto ->
                val preStored = if (removePhoto || photoUri != null) {
                    viewModel.discardUnusedPhoto(draft.photoUri)
                    null
                } else {
                    draft.photoUri
                }
                viewModel.addContact(
                    kidCallName = kidName,
                    realContactName = realName,
                    phoneNumber = number,
                    pickedPhotoUri = photoUri,
                    avatarId = avatarId,
                    preStoredPhotoUri = preStored,
                ) { added ->
                    if (!added) {
                        scope.launch { snackbarHostState.showSnackbar("Contact limit reached.") }
                    }
                }
                importedContactDraft = null
            },
        )
    }

    editingContact?.let { contact ->
        ContactEditorDialog(
            existingContact = contact,
            onDismiss = { editingContact = null },
            onSave = { kidName, realName, number, photoUri, avatarId, removePhoto ->
                viewModel.updateContact(
                    existing = contact,
                    newKidCallName = kidName,
                    newRealContactName = realName,
                    newPhoneNumber = number,
                    newPickedPhotoUri = photoUri,
                    newAvatarId = avatarId,
                    removePhoto = removePhoto,
                )
                editingContact = null
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = LittleCallTextStyles.ParentSectionTitle,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun GroupedParentCard(
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(LittleCallDimens.ParentCardRadius),
        color = LittleCallColors.SurfaceWhite,
        border = BorderStroke(1.dp, LittleCallColors.SubtleBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}

@Composable
private fun ParentContactCard(
    contact: SafeContact,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = LittleCallColors.SurfaceWhite,
        border = BorderStroke(1.dp, LittleCallColors.SubtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ContactAvatar(
                name = contact.displayKidName,
                photoUri = contact.photoUri,
                avatarId = contact.avatarId,
                size = 48.dp,
                borderColor = LittleCallColors.WarmDivider,
                borderWidth = 1.5.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.parentDisplayLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = LittleCallColors.DeepInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = LittleCallColors.MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = "Move Up",
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.ArrowDownward,
                    contentDescription = "Move Down",
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit Contact",
                    tint = LittleCallColors.ParentBlue,
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove Contact",
                    tint = LittleCallColors.CancelRed,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

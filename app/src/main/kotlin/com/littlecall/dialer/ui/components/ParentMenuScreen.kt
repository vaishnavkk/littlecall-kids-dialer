package com.littlecall.dialer.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.core.content.ContextCompat
import com.littlecall.dialer.data.MAX_CONTACT_LIMIT
import com.littlecall.dialer.data.MIN_CONTACT_LIMIT
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.ui.LittleCallUiState
import com.littlecall.dialer.ui.LittleCallViewModel
import com.littlecall.dialer.util.CallHelper
import com.littlecall.dialer.util.PickedContactInfo
import com.littlecall.dialer.util.TtsHelper
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Parent Settings",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Kid Screen",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Add Safe Contacts (${uiState.contacts.size} / ${uiState.settings.maxContacts})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (uiState.canAddMoreContacts) {
                                "Choose a contact from your phone or add one manually with a Kid's Call Name."
                            } else {
                                "Contact limit reached (${uiState.settings.maxContacts}). Increase the limit below or remove a contact."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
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
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Contacts,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Phone Book")
                            }

                            OutlinedButton(
                                onClick = { showAddManualDialog = true },
                                enabled = uiState.canAddMoreContacts,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Manual")
                            }
                        }
                    }
                }
            }

            if (uiState.contacts.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Contacts (Top to Bottom Order)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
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

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Safety & Preferences",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Contact Limit",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${uiState.settings.maxContacts} Contacts",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Slider(
                            value = uiState.settings.maxContacts.toFloat(),
                            onValueChange = { value ->
                                viewModel.setMaxContacts(value.roundToInt())
                            },
                            valueRange = MIN_CONTACT_LIMIT.toFloat()..MAX_CONTACT_LIMIT.toFloat(),
                            steps = (MAX_CONTACT_LIMIT - MIN_CONTACT_LIMIT) - 1,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Voice Readout",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Speak announcement during countdown",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = uiState.settings.voiceReadoutEnabled,
                                onCheckedChange = { viewModel.setVoiceReadoutEnabled(it) },
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Indian Voice Language",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            OutlinedButton(
                                onClick = {
                                    ttsHelper.speakTestVoice(uiState.settings.voiceLanguage)
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Test Voice")
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            VoiceLanguage.entries.forEach { language ->
                                FilterChip(
                                    selected = uiState.settings.voiceLanguage == language,
                                    onClick = { viewModel.setVoiceLanguage(language) },
                                    label = { Text(language.displayName) },
                                )
                            }
                        }

                        if (!hasCallPermission) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Allow Direct Calling (Optional)")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (!confirmResetStep) {
                            OutlinedButton(
                                onClick = { confirmResetStep = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reset All Contacts & Settings")
                            }
                        } else {
                            Text(
                                text = "Are you sure? This will remove all saved contacts and restore default settings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                TextButton(
                                    onClick = { confirmResetStep = false },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        viewModel.resetAll()
                                        confirmResetStep = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("All contacts and settings reset.")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFDC2626),
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Confirm Reset")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showAddManualDialog) {
        ContactEditorDialog(
            existingContact = null,
            onDismiss = { showAddManualDialog = false },
            onSave = { kidName, realName, number, photoUri, _ ->
                viewModel.addContact(
                    kidCallName = kidName,
                    realContactName = realName,
                    phoneNumber = number,
                    pickedPhotoUri = photoUri,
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
            onSave = { kidName, realName, number, photoUri, removePhoto ->
                val preStored = if (removePhoto) {
                    viewModel.discardUnusedPhoto(draft.photoUri)
                    null
                } else if (photoUri != null) {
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
            onSave = { kidName, realName, number, photoUri, removePhoto ->
                viewModel.updateContact(
                    existing = contact,
                    newKidCallName = kidName,
                    newRealContactName = realName,
                    newPhoneNumber = number,
                    newPickedPhotoUri = photoUri,
                    removePhoto = removePhoto,
                )
                editingContact = null
            },
        )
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
    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ContactAvatar(
                name = contact.displayKidName,
                photoUri = contact.photoUri,
                size = 48.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.parentDisplayLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up")
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down")
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Contact")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove Contact",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

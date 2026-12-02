package com.littlecall.dialer.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.littlecall.dialer.data.KID_NAME_SUGGESTIONS
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.util.PickedContactInfo

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactEditorDialog(
    existingContact: SafeContact?,
    importedContact: PickedContactInfo? = null,
    onDismiss: () -> Unit,
    onSave: (
        kidCallName: String,
        realContactName: String?,
        phoneNumber: String,
        pickedPhotoUri: Uri?,
        removePhoto: Boolean,
    ) -> Unit,
) {
    val initialKidName = existingContact?.displayKidName
        ?: importedContact?.name.orEmpty()
    val initialRealName = existingContact?.realContactName
        ?: importedContact?.name.orEmpty()
    val initialPhone = existingContact?.phoneNumber
        ?: importedContact?.phoneNumber.orEmpty()
    val initialStoredPhoto = existingContact?.photoUri
        ?: importedContact?.photoUri

    var kidCallName by remember(existingContact, importedContact) { mutableStateOf(initialKidName) }
    var realContactName by remember(existingContact, importedContact) { mutableStateOf(initialRealName) }
    var phoneNumber by remember(existingContact, importedContact) { mutableStateOf(initialPhone) }
    var pickedPhotoUri by remember(existingContact, importedContact) { mutableStateOf<Uri?>(null) }
    var removePhoto by remember(existingContact, importedContact) { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
            removePhoto = false
        }
    }

    val previewPhotoUri = when {
        removePhoto -> null
        pickedPhotoUri != null -> pickedPhotoUri.toString()
        else -> initialStoredPhoto
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    existingContact != null -> "Edit Safe Contact"
                    importedContact != null -> "Customize Imported Contact"
                    else -> "Add Safe Contact"
                },
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ContactAvatar(
                    name = kidCallName.ifBlank { realContactName.ifBlank { "?" } },
                    photoUri = previewPhotoUri,
                    size = 84.dp,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    borderWidth = 2.dp,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (previewPhotoUri == null) "Add Photo" else "Change Photo")
                    }

                    if (previewPhotoUri != null) {
                        TextButton(
                            onClick = {
                                pickedPhotoUri = null
                                removePhoto = true
                            },
                        ) {
                            Text("Remove")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = kidCallName,
                    onValueChange = { kidCallName = it },
                    label = { Text("Kid's Call Name (shown & spoken)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Quick suggestions:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start),
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    KID_NAME_SUGGESTIONS.forEach { suggestion ->
                        FilterChip(
                            selected = kidCallName.trim().equals(suggestion, ignoreCase = true),
                            onClick = { kidCallName = suggestion },
                            label = { Text(suggestion) },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = realContactName,
                    onValueChange = { realContactName = it },
                    label = { Text("Real Contact Name (optional, for parents)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        kidCallName.trim(),
                        realContactName.trim().takeIf { it.isNotBlank() },
                        phoneNumber.trim(),
                        pickedPhotoUri,
                        removePhoto,
                    )
                },
                enabled = kidCallName.isNotBlank() && phoneNumber.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

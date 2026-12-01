package com.littlecall.dialer.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.littlecall.dialer.data.LittleCallRepository
import com.littlecall.dialer.data.LittleCallSettings
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.util.ContactPickerHelper
import com.littlecall.dialer.util.PhotoStorageHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class LittleCallUiState(
    val contacts: List<SafeContact> = emptyList(),
    val settings: LittleCallSettings = LittleCallSettings(),
) {
    val canAddMoreContacts: Boolean
        get() = contacts.size < settings.maxContacts
}

class LittleCallViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LittleCallRepository(application.applicationContext)

    val uiState: StateFlow<LittleCallUiState> = combine(
        repository.contactsFlow,
        repository.settingsFlow,
    ) { contacts, settings ->
        LittleCallUiState(contacts = contacts, settings = settings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LittleCallUiState(),
    )

    fun addManualContact(
        name: String,
        phoneNumber: String,
        pickedPhotoUri: Uri?,
        onResult: (Boolean) -> Unit = {},
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val storedPhoto = pickedPhotoUri?.let {
                PhotoStorageHelper.copyUriToInternalStorage(context, it)
            }
            val contact = SafeContact(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                phoneNumber = phoneNumber.trim(),
                photoUri = storedPhoto,
            )
            val added = repository.addContact(contact)
            if (!added && storedPhoto != null) {
                PhotoStorageHelper.deletePhotoIfInternal(context, storedPhoto)
            }
            onResult(added)
        }
    }

    fun addContactFromAddressBook(
        contactUri: Uri,
        onResult: (Boolean, String?) -> Unit = { _, _ -> },
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val picked = ContactPickerHelper.readPhoneContact(context, contactUri)
            if (picked == null || picked.phoneNumber.isBlank()) {
                onResult(false, "Selected contact does not have a phone number.")
                return@launch
            }
            val contact = SafeContact(
                id = UUID.randomUUID().toString(),
                name = picked.name,
                phoneNumber = picked.phoneNumber,
                photoUri = picked.photoUri,
            )
            val added = repository.addContact(contact)
            if (!added && picked.photoUri != null) {
                PhotoStorageHelper.deletePhotoIfInternal(context, picked.photoUri)
            }
            onResult(added, if (added) null else "Contact limit reached.")
        }
    }

    fun updateContact(
        existing: SafeContact,
        newName: String,
        newPhoneNumber: String,
        newPickedPhotoUri: Uri?,
        removePhoto: Boolean,
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val finalPhotoUri = when {
                removePhoto -> {
                    PhotoStorageHelper.deletePhotoIfInternal(context, existing.photoUri)
                    null
                }
                newPickedPhotoUri != null -> {
                    val copied = PhotoStorageHelper.copyUriToInternalStorage(context, newPickedPhotoUri)
                    if (copied != null) {
                        PhotoStorageHelper.deletePhotoIfInternal(context, existing.photoUri)
                    }
                    copied ?: existing.photoUri
                }
                else -> existing.photoUri
            }
            repository.updateContact(
                existing.copy(
                    name = newName.trim(),
                    phoneNumber = newPhoneNumber.trim(),
                    photoUri = finalPhotoUri,
                ),
            )
        }
    }

    fun removeContact(contact: SafeContact) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            repository.removeContact(contact.id)
            PhotoStorageHelper.deletePhotoIfInternal(context, contact.photoUri)
        }
    }

    fun moveContactUp(contactId: String) {
        viewModelScope.launch {
            repository.moveContactUp(contactId)
        }
    }

    fun moveContactDown(contactId: String) {
        viewModelScope.launch {
            repository.moveContactDown(contactId)
        }
    }

    fun setMaxContacts(limit: Int) {
        viewModelScope.launch {
            repository.setMaxContacts(limit)
        }
    }

    fun setVoiceReadoutEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVoiceReadoutEnabled(enabled)
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            repository.resetAll()
            PhotoStorageHelper.clearAllInternalPhotos(context)
        }
    }
}

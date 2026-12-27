package com.littlecall.dialer.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.Immutable
import com.littlecall.dialer.data.LittleCallRepository
import com.littlecall.dialer.data.LittleCallSettings
import com.littlecall.dialer.data.SafeContact
import com.littlecall.dialer.data.VoiceLanguage
import com.littlecall.dialer.util.ContactPickerHelper
import com.littlecall.dialer.util.PhotoStorageHelper
import com.littlecall.dialer.util.PickedContactInfo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
data class LittleCallUiState(
    val contacts: List<SafeContact> = emptyList(),
    val settings: LittleCallSettings = LittleCallSettings(),
) {
    val canAddMoreContacts: Boolean
        get() = !settings.isContactLimitEnabled || contacts.size < settings.maxContacts

    val countBadgeText: String
        get() = if (settings.isContactLimitEnabled) {
            "${contacts.size} / ${settings.maxContacts} Safe"
        } else {
            "${contacts.size} Safe"
        }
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

    fun addContact(
        kidCallName: String,
        realContactName: String?,
        phoneNumber: String,
        pickedPhotoUri: Uri?,
        avatarId: String? = null,
        preStoredPhotoUri: String? = null,
        onResult: (Boolean) -> Unit = {},
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val storedPhoto = when {
                pickedPhotoUri != null -> PhotoStorageHelper.copyUriToInternalStorage(context, pickedPhotoUri)
                !preStoredPhotoUri.isNullOrBlank() -> preStoredPhotoUri
                else -> null
            }
            val cleanKidName = kidCallName.trim()
            val cleanRealName = realContactName?.trim()?.takeIf { it.isNotBlank() }
            val contact = SafeContact(
                id = UUID.randomUUID().toString(),
                kidCallName = cleanKidName,
                realContactName = cleanRealName,
                phoneNumber = phoneNumber.trim(),
                photoUri = storedPhoto,
                avatarId = avatarId,
            )
            val added = repository.addContact(contact)
            if (!added && storedPhoto != null) {
                PhotoStorageHelper.deletePhotoIfInternal(context, storedPhoto)
            }
            onResult(added)
        }
    }

    fun readAddressBookContact(
        contactUri: Uri,
        onLoaded: (PickedContactInfo?) -> Unit,
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val picked = ContactPickerHelper.readPhoneContact(context, contactUri)
            onLoaded(picked)
        }
    }

    fun discardUnusedPhoto(photoUri: String?) {
        if (photoUri.isNullOrBlank()) return
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            PhotoStorageHelper.deletePhotoIfInternal(context, photoUri)
        }
    }

    fun updateContact(
        existing: SafeContact,
        newKidCallName: String,
        newRealContactName: String?,
        newPhoneNumber: String,
        newPickedPhotoUri: Uri?,
        newAvatarId: String?,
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
                    kidCallName = newKidCallName.trim(),
                    realContactName = newRealContactName?.trim()?.takeIf { it.isNotBlank() },
                    phoneNumber = newPhoneNumber.trim(),
                    photoUri = finalPhotoUri,
                    avatarId = newAvatarId,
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

    fun setContactLimitEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setContactLimitEnabled(enabled)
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

    fun setVoiceLanguage(language: VoiceLanguage) {
        viewModelScope.launch {
            repository.setVoiceLanguage(language)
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

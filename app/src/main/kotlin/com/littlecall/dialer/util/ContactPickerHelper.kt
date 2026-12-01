package com.littlecall.dialer.util

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PickedContactInfo(
    val name: String,
    val phoneNumber: String,
    val photoUri: String?,
)

object ContactPickerHelper {

    /**
     * Reads name, phone number, and photo from a ContactsContract.CommonDataKinds.Phone URI
     * returned by Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI).
     */
    suspend fun readPhoneContact(context: Context, contactUri: Uri): PickedContactInfo? =
        withContext(Dispatchers.IO) {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI,
            )
            context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@withContext null
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)

                val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty().trim() else ""
                val number = if (numberIdx >= 0) cursor.getString(numberIdx).orEmpty().trim() else ""
                val rawPhotoUri = if (photoIdx >= 0) cursor.getString(photoIdx) else null

                if (name.isBlank() && number.isBlank()) return@withContext null

                val savedPhotoUri = rawPhotoUri?.let { uriStr ->
                    PhotoStorageHelper.copyUriToInternalStorage(context, Uri.parse(uriStr))
                }

                PickedContactInfo(
                    name = name.ifBlank { number },
                    phoneNumber = number,
                    photoUri = savedPhotoUri,
                )
            }
        }
}

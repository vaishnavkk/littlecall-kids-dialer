package com.littlecall.dialer.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object PhotoStorageHelper {

    private const val PHOTOS_DIR = "contact_photos"

    suspend fun copyUriToInternalStorage(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
                val targetFile = File(dir, "${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                    Uri.fromFile(targetFile).toString()
                }
            }.getOrNull()
        }

    suspend fun deletePhotoIfInternal(context: Context, photoUri: String?) =
        withContext(Dispatchers.IO) {
            if (photoUri.isNullOrBlank()) return@withContext
            runCatching {
                val uri = Uri.parse(photoUri)
                if (uri.scheme == "file") {
                    val file = File(uri.path ?: return@runCatching)
                    val photosDir = File(context.filesDir, PHOTOS_DIR)
                    if (file.parentFile?.canonicalPath == photosDir.canonicalPath && file.exists()) {
                        file.delete()
                    }
                }
            }
        }

    suspend fun clearAllInternalPhotos(context: Context) =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, PHOTOS_DIR)
                if (dir.exists()) {
                    dir.deleteRecursively()
                }
            }
        }
}

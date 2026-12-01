package com.littlecall.dialer.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat

object CallHelper {

    fun hasCallPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE,
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * Places a call using ACTION_CALL when CALL_PHONE permission is granted,
     * falling back to ACTION_DIAL if permission is denied.
     */
    fun placeCall(context: Context, phoneNumber: String): Boolean {
        val sanitized = phoneNumber.trim()
        if (sanitized.isBlank()) return false

        val action = if (hasCallPermission(context)) {
            Intent.ACTION_CALL
        } else {
            Intent.ACTION_DIAL
        }
        val intent = Intent(action, Uri.parse("tel:${Uri.encode(sanitized)}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}

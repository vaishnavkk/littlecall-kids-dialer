package com.littlecall.dialer.data

import kotlinx.serialization.Serializable

const val MIN_CONTACT_LIMIT = 2
const val MAX_CONTACT_LIMIT = 6
const val DEFAULT_CONTACT_LIMIT = 6

@Serializable
data class SafeContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val photoUri: String? = null,
)

@Serializable
data class LittleCallSettings(
    val maxContacts: Int = DEFAULT_CONTACT_LIMIT,
    val voiceReadoutEnabled: Boolean = true,
)

package com.littlecall.dialer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "littlecall_prefs")

class LittleCallRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val CONTACTS_JSON = stringPreferencesKey("contacts_json")
        val CONTACT_LIMIT_ENABLED = booleanPreferencesKey("contact_limit_enabled")
        val MAX_CONTACTS = intPreferencesKey("max_contacts")
        val VOICE_READOUT_ENABLED = booleanPreferencesKey("voice_readout_enabled")
        val VOICE_LANGUAGE_CODE = stringPreferencesKey("voice_language_code")
    }

    val contactsFlow: Flow<List<SafeContact>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CONTACTS_JSON] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<SafeContact>>(raw) }.getOrDefault(emptyList())
    }

    val settingsFlow: Flow<LittleCallSettings> = context.dataStore.data.map { prefs ->
        LittleCallSettings(
            isContactLimitEnabled = prefs[Keys.CONTACT_LIMIT_ENABLED] ?: false,
            maxContacts = (prefs[Keys.MAX_CONTACTS] ?: DEFAULT_OPTIONAL_CONTACT_LIMIT)
                .coerceAtLeast(MIN_OPTIONAL_CONTACT_LIMIT),
            voiceReadoutEnabled = prefs[Keys.VOICE_READOUT_ENABLED] ?: true,
            voiceLanguageCode = prefs[Keys.VOICE_LANGUAGE_CODE] ?: VoiceLanguage.ENGLISH_INDIA.code,
        )
    }

    suspend fun addContact(contact: SafeContact): Boolean {
        val currentSettings = settingsFlow.first()
        var added = false
        context.dataStore.edit { prefs ->
            val current = decodeContacts(prefs[Keys.CONTACTS_JSON])
            val withinLimit = !currentSettings.isContactLimitEnabled ||
                current.size < currentSettings.maxContacts
            if (withinLimit) {
                prefs[Keys.CONTACTS_JSON] = json.encodeToString(current + contact)
                added = true
            }
        }
        return added
    }

    suspend fun updateContact(contact: SafeContact) {
        context.dataStore.edit { prefs ->
            val current = decodeContacts(prefs[Keys.CONTACTS_JSON])
            val updated = current.map { if (it.id == contact.id) contact else it }
            prefs[Keys.CONTACTS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun removeContact(contactId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeContacts(prefs[Keys.CONTACTS_JSON])
            val updated = current.filterNot { it.id == contactId }
            prefs[Keys.CONTACTS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun moveContactUp(contactId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeContacts(prefs[Keys.CONTACTS_JSON]).toMutableList()
            val index = current.indexOfFirst { it.id == contactId }
            if (index > 0) {
                val item = current.removeAt(index)
                current.add(index - 1, item)
                prefs[Keys.CONTACTS_JSON] = json.encodeToString(current)
            }
        }
    }

    suspend fun moveContactDown(contactId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeContacts(prefs[Keys.CONTACTS_JSON]).toMutableList()
            val index = current.indexOfFirst { it.id == contactId }
            if (index in 0 until current.lastIndex) {
                val item = current.removeAt(index)
                current.add(index + 1, item)
                prefs[Keys.CONTACTS_JSON] = json.encodeToString(current)
            }
        }
    }

    suspend fun setContactLimitEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CONTACT_LIMIT_ENABLED] = enabled
        }
    }

    suspend fun setMaxContacts(limit: Int) {
        val clamped = limit.coerceIn(MIN_OPTIONAL_CONTACT_LIMIT, MAX_OPTIONAL_CONTACT_LIMIT)
        context.dataStore.edit { prefs ->
            prefs[Keys.MAX_CONTACTS] = clamped
        }
    }

    suspend fun setVoiceReadoutEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOICE_READOUT_ENABLED] = enabled
        }
    }

    suspend fun setVoiceLanguage(language: VoiceLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOICE_LANGUAGE_CODE] = language.code
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun decodeContacts(raw: String?): List<SafeContact> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<SafeContact>>(raw) }.getOrDefault(emptyList())
    }
}

package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.dataStore by preferencesDataStore(name = "abotalal_ui_prefs")

@Serializable
data class LocalCredentialRecord(
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val country: String,
    val city: String,
    val gender: String,
    val saltBase64: String,
    val passwordHashBase64: String,
    val linkedUid: String = ""
)

@Serializable
data class PendingRegistrationDraft(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val username: String = "",
    val country: String = "",
    val city: String = "",
    val gender: String = "male"
)

class PreferencesRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CREDENTIAL_VAULT = stringPreferencesKey("credential_vault_json")
        val PENDING_DRAFT = stringPreferencesKey("pending_registration_draft")
    }

    val nightMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NIGHT_MODE] ?: false
    }

    // Arabic is the default language as requested
    val language: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE] ?: "ar"
    }

    val customFontPath: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_FONT_PATH] ?: ""
    }

    val pendingDraft: Flow<PendingRegistrationDraft?> = context.dataStore.data.map { prefs ->
        prefs[Keys.PENDING_DRAFT]?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { json.decodeFromString<PendingRegistrationDraft>(raw) }.getOrNull()
        }
    }

    suspend fun setNightMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NIGHT_MODE] = enabled
        }
    }

    suspend fun setLanguage(langCode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = langCode
        }
    }

    suspend fun setCustomFontPath(path: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_FONT_PATH] = path
        }
    }

    suspend fun savePendingDraft(draft: PendingRegistrationDraft?) {
        context.dataStore.edit { prefs ->
            if (draft == null) {
                prefs.remove(Keys.PENDING_DRAFT)
            } else {
                prefs[Keys.PENDING_DRAFT] = json.encodeToString(draft)
            }
        }
    }

    suspend fun getPendingDraftOnce(): PendingRegistrationDraft? = pendingDraft.first()

    suspend fun registerLocalAccount(
        firstName: String,
        lastName: String,
        email: String,
        username: String,
        password: String,
        country: String,
        city: String,
        gender: String
    ): Result<PendingRegistrationDraft> {
        val cleanEmail = email.trim().lowercase()
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
        if (cleanUsername.length < 3) {
            return Result.failure(IllegalArgumentException("INVALID_USERNAME"))
        }
        val current = getVaultList().toMutableList()
        if (current.any { it.username.equals(cleanUsername, ignoreCase = true) || it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(IllegalStateException("ACCOUNT_EXISTS"))
        }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.getEncoder().encodeToString(salt)
        val hashB64 = hashPassword(password, salt)
        val record = LocalCredentialRecord(
            username = cleanUsername,
            email = cleanEmail,
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            country = country.trim(),
            city = city.trim(),
            gender = gender.trim().ifBlank { "male" },
            saltBase64 = saltB64,
            passwordHashBase64 = hashB64
        )
        current.add(record)
        saveVaultList(current)
        val draft = PendingRegistrationDraft(
            firstName = record.firstName,
            lastName = record.lastName,
            email = record.email,
            username = record.username,
            country = record.country,
            city = record.city,
            gender = record.gender
        )
        savePendingDraft(draft)
        return Result.success(draft)
    }

    suspend fun verifyLocalLogin(usernameOrEmail: String, password: String): Result<LocalCredentialRecord> {
        val query = usernameOrEmail.trim().lowercase()
        val record = getVaultList().firstOrNull {
            it.username.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true)
        } ?: return Result.failure(IllegalStateException("ACCOUNT_NOT_FOUND"))

        val salt = Base64.getDecoder().decode(record.saltBase64)
        val computed = hashPassword(password, salt)
        if (computed != record.passwordHashBase64) {
            return Result.failure(IllegalArgumentException("WRONG_PASSWORD"))
        }
        val draft = PendingRegistrationDraft(
            firstName = record.firstName,
            lastName = record.lastName,
            email = record.email,
            username = record.username,
            country = record.country,
            city = record.city,
            gender = record.gender
        )
        savePendingDraft(draft)
        return Result.success(record)
    }

    suspend fun updateLocalPasswordByEmailOrUsername(usernameOrEmail: String, newPassword: String): Boolean {
        val query = usernameOrEmail.trim().lowercase()
        val list = getVaultList().toMutableList()
        val idx = list.indexOfFirst {
            it.username.equals(query, ignoreCase = true) || it.email.equals(query, ignoreCase = true)
        }
        if (idx < 0) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val updated = list[idx].copy(
            saltBase64 = Base64.getEncoder().encodeToString(salt),
            passwordHashBase64 = hashPassword(newPassword, salt)
        )
        list[idx] = updated
        saveVaultList(list)
        return true
    }

    private suspend fun getVaultList(): List<LocalCredentialRecord> {
        val raw = context.dataStore.data.map { it[Keys.CREDENTIAL_VAULT] ?: "" }.first()
        if (raw.isBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<LocalCredentialRecord>>(raw) }.getOrDefault(emptyList())
    }

    private suspend fun saveVaultList(list: List<LocalCredentialRecord>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CREDENTIAL_VAULT] = json.encodeToString(list)
        }
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(digest)
    }
}

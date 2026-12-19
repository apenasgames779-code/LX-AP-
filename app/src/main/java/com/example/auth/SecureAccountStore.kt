package com.example.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.secureAccountDataStore by preferencesDataStore(name = "gamer_news_secure_accounts")

/**
 * Stores minimal authorized account metadata (never passwords, 2FA codes, cookies, or raw tokens)
 * encrypted at rest using an Android Keystore AES-256-GCM key excluded from cloud backups.
 */
class SecureAccountStore(private val context: Context) {

    private object Keys {
        val GOOGLE_PROFILE_ENC = stringPreferencesKey("google_profile_enc")
        val STEAM_PROFILE_ENC = stringPreferencesKey("steam_profile_enc")
        val PRIVACY_CONSENT_ENC = stringPreferencesKey("privacy_consent_enc")
    }

    val state: Flow<LinkedAccountsState> = context.secureAccountDataStore.data
        .catch { err ->
            if (err is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw err
        }
        .map { prefs ->
            val google = prefs[Keys.GOOGLE_PROFILE_ENC]?.let(::decrypt)?.let(::decodeGoogle)
            val steam = prefs[Keys.STEAM_PROFILE_ENC]?.let(::decrypt)?.let(::decodeSteam)
            val consent = prefs[Keys.PRIVACY_CONSENT_ENC]?.let(::decrypt)?.let(::decodeConsent)
                ?: PrivacyConsentState()
            LinkedAccountsState(
                googleAccount = google,
                steamAccount = steam,
                consent = consent
            )
        }

    suspend fun saveGoogleAccount(profile: GoogleAccountProfile) {
        val json = JSONObject().apply {
            put("subjectId", profile.subjectId)
            put("displayName", profile.displayName)
            put("email", profile.email)
            put("emailVerified", profile.emailVerified)
            if (!profile.photoUrl.isNullOrBlank()) put("photoUrl", profile.photoUrl)
            put("grantedScopes", JSONArray(profile.grantedScopes))
            put("connectedAtMillis", profile.connectedAtMillis)
        }.toString()
        val encrypted = encrypt(json)
        context.secureAccountDataStore.edit { it[Keys.GOOGLE_PROFILE_ENC] = encrypted }
    }

    suspend fun disconnectGoogle() {
        context.secureAccountDataStore.edit { it.remove(Keys.GOOGLE_PROFILE_ENC) }
    }

    suspend fun saveSteamAccount(profile: SteamAccountProfile) {
        val json = JSONObject().apply {
            put("steamId64", profile.steamId64)
            put("personaName", profile.personaName)
            if (!profile.avatarUrl.isNullOrBlank()) put("avatarUrl", profile.avatarUrl)
            put("profileUrl", profile.profileUrl)
            put("privacyState", profile.privacyState.key)
            put("verificationMethod", profile.verificationMethod.key)
            put("connectedAtMillis", profile.connectedAtMillis)
        }.toString()
        val encrypted = encrypt(json)
        context.secureAccountDataStore.edit { it[Keys.STEAM_PROFILE_ENC] = encrypted }
    }

    suspend fun disconnectSteam() {
        context.secureAccountDataStore.edit { it.remove(Keys.STEAM_PROFILE_ENC) }
    }

    suspend fun acceptPrivacyConsent() {
        val json = JSONObject().apply {
            put("accepted", true)
            put("acceptedAtMillis", System.currentTimeMillis())
            put("policyVersion", PrivacyConsentState.CURRENT_POLICY_VERSION)
        }.toString()
        val encrypted = encrypt(json)
        context.secureAccountDataStore.edit { it[Keys.PRIVACY_CONSENT_ENC] = encrypted }
    }

    suspend fun revokeAllAndClear() {
        context.secureAccountDataStore.edit { it.clear() }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        return "$ivB64:$dataB64"
    }

    private fun decrypt(payload: String): String? {
        return try {
            val parts = payload.split(":")
            if (parts.size != 2) return null
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_BITS, iv)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), spec)
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to decrypt stored account metadata; ignoring corrupted entry.")
            null
        }
    }

    private fun decodeGoogle(raw: String): GoogleAccountProfile? = runCatching {
        val obj = JSONObject(raw)
        val scopesJson = obj.optJSONArray("grantedScopes")
        val scopes = buildList {
            if (scopesJson != null) {
                for (i in 0 until scopesJson.length()) {
                    scopesJson.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        }.ifEmpty { listOf("openid", "profile", "email") }

        GoogleAccountProfile(
            subjectId = obj.getString("subjectId"),
            displayName = obj.optString("displayName"),
            email = obj.optString("email"),
            emailVerified = obj.optBoolean("emailVerified", false),
            photoUrl = obj.optString("photoUrl").takeIf { it.isNotBlank() },
            grantedScopes = scopes,
            connectedAtMillis = obj.optLong("connectedAtMillis", 0L)
        )
    }.getOrNull()

    private fun decodeSteam(raw: String): SteamAccountProfile? = runCatching {
        val obj = JSONObject(raw)
        SteamAccountProfile(
            steamId64 = obj.getString("steamId64"),
            personaName = obj.optString("personaName"),
            avatarUrl = obj.optString("avatarUrl").takeIf { it.isNotBlank() },
            profileUrl = obj.getString("profileUrl"),
            privacyState = SteamPrivacyState.fromRaw(obj.optString("privacyState")),
            verificationMethod = SteamVerificationMethod.fromKey(obj.optString("verificationMethod")),
            connectedAtMillis = obj.optLong("connectedAtMillis", 0L)
        )
    }.getOrNull()

    private fun decodeConsent(raw: String): PrivacyConsentState? = runCatching {
        val obj = JSONObject(raw)
        PrivacyConsentState(
            accepted = obj.optBoolean("accepted", false),
            acceptedAtMillis = obj.optLong("acceptedAtMillis", 0L),
            policyVersion = obj.optInt("policyVersion", 0)
        )
    }.getOrNull()

    private companion object {
        const val TAG = "SecureAccountStore"
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val KEY_ALIAS = "gamer_news_account_aes_gcm_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
    }
}

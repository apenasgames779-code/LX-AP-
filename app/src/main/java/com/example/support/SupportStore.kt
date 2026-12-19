package com.example.support

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

private val Context.supportConfigDataStore by preferencesDataStore(name = "gamer_news_support_config")

/**
 * Persists dynamic support plans, thank-you copy, explicitly authorized public
 * supporter aliases (with optional amount visibility opt-in), notified server-confirmed
 * payment IDs, and a salted PBKDF2 admin passcode hash.
 *
 * Security invariants:
 * - Encrypted at rest with an Android Keystore AES-256-GCM key excluded from cloud backups.
 * - Never stores LivePix passwords, OAuth secrets, bank data, emails, or client-faked approvals.
 * - Never stores a plaintext admin passcode or ships a hardcoded backdoor PIN.
 */
class SupportStore(private val context: Context) {

    private object Keys {
        val SUPPORT_STATE_ENC = stringPreferencesKey("support_state_enc")
        val ADMIN_PIN_HASH_ENC = stringPreferencesKey("admin_pin_hash_enc")
    }

    val state: Flow<SupportConfigState> = context.supportConfigDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences())
            else throw err
        }
        .map { prefs ->
            val rawState = prefs[Keys.SUPPORT_STATE_ENC]?.let(::decrypt)?.let(::decodeState)
                ?: SupportConfigState()
            val hasPin = !prefs[Keys.ADMIN_PIN_HASH_ENC].isNullOrBlank()
            rawState.copy(adminPinConfigured = hasPin)
        }

    suspend fun getSnapshot(): SupportConfigState = state.first()

    suspend fun savePlan(updated: SupportPlanConfig) {
        val sanitized = sanitizePlan(updated)
        mutateState { current ->
            val idx = current.plans.indexOfFirst { it.id == sanitized.id }
            val nextPlans = if (idx >= 0) {
                current.plans.toMutableList().apply { set(idx, sanitized) }
            } else {
                (current.plans + sanitized).take(LivePixConstants.MAX_PLANS)
            }
            current.copy(
                plans = nextPlans,
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun togglePlanActive(planId: String, active: Boolean) {
        mutateState { current ->
            val nextPlans = current.plans.map { plan ->
                if (plan.id == planId) plan.copy(isActive = active) else plan
            }
            current.copy(
                plans = nextPlans,
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun deletePlan(planId: String): Boolean {
        if (planId == SupportConfigState.ID_BRONZE ||
            planId == SupportConfigState.ID_SILVER ||
            planId == SupportConfigState.ID_GOLD
        ) {
            // Core tiers can be deactivated instead of deleted
            return false
        }
        mutateState { current ->
            current.copy(
                plans = current.plans.filterNot { it.id == planId },
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
        return true
    }

    suspend fun saveThankYouMessage(message: String) {
        val sanitized = message.trim().take(LivePixConstants.MAX_THANK_YOU_LENGTH)
        mutateState { current ->
            current.copy(
                customThankYouMessage = sanitized,
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
    }

    /**
     * Adds an authorized supporter alias ONLY if explicit public consent is granted.
     * Amount is stored/displayed ONLY if showAmountPublicly is also explicitly true.
     */
    suspend fun addAuthorizedSupporter(
        displayName: String,
        tier: SupporterTier,
        publicNote: String,
        publicConsentGranted: Boolean,
        showAmountPublicly: Boolean = false,
        publicAmountLabel: String = ""
    ): Boolean {
        val cleanName = displayName.trim().take(LivePixConstants.MAX_DISPLAY_NAME_LENGTH)
        if (!publicConsentGranted || cleanName.length < 2) return false

        val cleanAmount = if (showAmountPublicly) {
            publicAmountLabel.trim().take(LivePixConstants.MAX_AMOUNT_LENGTH)
        } else ""

        val entry = AuthorizedSupporter(
            id = UUID.randomUUID().toString(),
            displayName = cleanName,
            tier = tier,
            publicNote = publicNote.trim().take(LivePixConstants.MAX_PUBLIC_NOTE_LENGTH),
            publicConsentGranted = true,
            showAmountPublicly = showAmountPublicly && cleanAmount.isNotEmpty(),
            publicAmountLabel = cleanAmount,
            addedAtMillis = System.currentTimeMillis()
        )
        mutateState { current ->
            current.copy(
                supporters = listOf(entry) + current.supporters,
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
        return true
    }

    suspend fun removeSupporter(supporterId: String) {
        mutateState { current ->
            current.copy(
                supporters = current.supporters.filterNot { it.id == supporterId },
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun markPaymentsNotified(ids: Collection<String>) {
        if (ids.isEmpty()) return
        mutateState { current ->
            current.copy(notifiedPaymentIds = (current.notifiedPaymentIds + ids).toList().takeLast(120).toSet())
        }
    }

    suspend fun resetPlansAndMessage() {
        mutateState { current ->
            current.copy(
                plans = SupportConfigState.defaultPlans(),
                customThankYouMessage = "",
                lastUpdatedAtMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun setupAdminPasscode(passcode: String): Boolean {
        val clean = passcode.trim()
        if (clean.length < LivePixConstants.MIN_ADMIN_PIN_LENGTH ||
            clean.length > LivePixConstants.MAX_ADMIN_PIN_LENGTH
        ) return false

        val existing = context.supportConfigDataStore.data.first()[Keys.ADMIN_PIN_HASH_ENC]
        if (!existing.isNullOrBlank()) return false

        val encrypted = encrypt(hashPasscode(clean))
        context.supportConfigDataStore.edit { it[Keys.ADMIN_PIN_HASH_ENC] = encrypted }
        return true
    }

    suspend fun verifyAdminPasscode(passcode: String): Boolean {
        val encrypted = context.supportConfigDataStore.data.first()[Keys.ADMIN_PIN_HASH_ENC] ?: return false
        val stored = decrypt(encrypted) ?: return false
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = runCatching { Base64.decode(parts[0], Base64.NO_WRAP) }.getOrNull() ?: return false
        val expectedHash = runCatching { Base64.decode(parts[1], Base64.NO_WRAP) }.getOrNull() ?: return false
        val actualHash = deriveKey(passcode.trim(), salt)
        return MessageDigest.isEqual(expectedHash, actualHash)
    }

    private fun sanitizePlan(plan: SupportPlanConfig): SupportPlanConfig = plan.copy(
        id = plan.id.trim().ifBlank { UUID.randomUUID().toString() },
        customName = plan.customName.trim().take(LivePixConstants.MAX_PLAN_NAME_LENGTH),
        amountLabel = plan.amountLabel.trim().take(LivePixConstants.MAX_AMOUNT_LENGTH),
        tagline = plan.tagline.trim().take(LivePixConstants.MAX_TAGLINE_LENGTH),
        benefits = plan.benefits
            .map { it.trim().take(LivePixConstants.MAX_BENEFIT_LENGTH) }
            .filter { it.isNotEmpty() }
            .take(LivePixConstants.MAX_BENEFITS_PER_PLAN),
        durationDays = when (plan.supportType) {
            SupportType.ONE_TIME -> 0
            SupportType.TIMED, SupportType.RECURRING -> plan.durationDays.coerceIn(1, LivePixConstants.MAX_DURATION_DAYS)
        },
        livePixPlanId = plan.livePixPlanId.trim().take(LivePixConstants.MAX_PLAN_ID_LENGTH)
    )

    private suspend fun mutateState(transform: (SupportConfigState) -> SupportConfigState) {
        context.supportConfigDataStore.edit { prefs ->
            val current = prefs[Keys.SUPPORT_STATE_ENC]?.let(::decrypt)?.let(::decodeState)
                ?: SupportConfigState()
            val next = transform(current)
            prefs[Keys.SUPPORT_STATE_ENC] = encrypt(encodeState(next))
        }
    }

    private fun hashPasscode(passcode: String): String {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val derived = deriveKey(passcode, salt)
        return "${Base64.encodeToString(salt, Base64.NO_WRAP)}:${Base64.encodeToString(derived, Base64.NO_WRAP)}"
    }

    private fun deriveKey(passcode: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passcode.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encodeState(state: SupportConfigState): String = JSONObject().apply {
        val plansArr = JSONArray()
        state.plans.forEach { plan ->
            plansArr.put(JSONObject().apply {
                put("id", plan.id)
                put("customName", plan.customName)
                put("tier", plan.tier.key)
                put("amountLabel", plan.amountLabel)
                put("tagline", plan.tagline)
                put("benefits", JSONArray(plan.benefits))
                put("supportType", plan.supportType.key)
                put("durationDays", plan.durationDays)
                put("isActive", plan.isActive)
                put("livePixPlanId", plan.livePixPlanId)
            })
        }
        put("plans", plansArr)
        put("customThankYouMessage", state.customThankYouMessage)
        put("lastUpdatedAtMillis", state.lastUpdatedAtMillis)
        put("notifiedPaymentIds", JSONArray(state.notifiedPaymentIds.toList()))

        val supportersArr = JSONArray()
        state.supporters.filter { it.publicConsentGranted }.forEach { s ->
            supportersArr.put(JSONObject().apply {
                put("id", s.id)
                put("displayName", s.displayName)
                put("tier", s.tier.key)
                put("publicNote", s.publicNote)
                put("publicConsentGranted", true)
                put("showAmountPublicly", s.showAmountPublicly)
                if (s.showAmountPublicly) {
                    put("publicAmountLabel", s.publicAmountLabel)
                }
                put("addedAtMillis", s.addedAtMillis)
            })
        }
        put("supporters", supportersArr)
    }.toString()

    private fun decodeState(raw: String): SupportConfigState? = runCatching {
        val obj = JSONObject(raw)
        val defaults = SupportConfigState.defaultPlans()
        val defaultByTier = defaults.associateBy { it.tier }
        val loadedPlans = mutableListOf<SupportPlanConfig>()
        val plansArr = obj.optJSONArray("plans")
        if (plansArr != null) {
            for (i in 0 until plansArr.length()) {
                val p = plansArr.optJSONObject(i) ?: continue
                val tier = SupporterTier.fromKey(p.optString("tier"))
                val fallbackId = when (tier) {
                    SupporterTier.BRONZE -> SupportConfigState.ID_BRONZE
                    SupporterTier.SILVER -> SupportConfigState.ID_SILVER
                    SupporterTier.GOLD -> SupportConfigState.ID_GOLD
                }
                val id = p.optString("id").trim().ifBlank { fallbackId }
                val benArr = p.optJSONArray("benefits")
                val benefits = buildList {
                    if (benArr != null) {
                        for (j in 0 until benArr.length()) {
                            benArr.optString(j).takeIf { it.isNotBlank() }?.let(::add)
                        }
                    }
                }
                val supportType = SupportType.fromKey(p.optString("supportType"))
                loadedPlans.add(
                    SupportPlanConfig(
                        id = id,
                        customName = p.optString("customName"),
                        tier = tier,
                        amountLabel = p.optString("amountLabel").ifBlank { defaultByTier[tier]!!.amountLabel },
                        tagline = p.optString("tagline"),
                        benefits = benefits,
                        supportType = supportType,
                        durationDays = p.optInt("durationDays", if (supportType == SupportType.ONE_TIME) 0 else 30),
                        isActive = p.optBoolean("isActive", true),
                        livePixPlanId = p.optString("livePixPlanId")
                    )
                )
            }
        }
        val finalPlans = if (loadedPlans.isEmpty()) defaults else loadedPlans

        val supporters = buildList {
            val sArr = obj.optJSONArray("supporters")
            if (sArr != null) {
                for (i in 0 until sArr.length()) {
                    val s = sArr.optJSONObject(i) ?: continue
                    if (!s.optBoolean("publicConsentGranted", false)) continue
                    val name = s.optString("displayName").trim()
                    if (name.length < 2) continue
                    val showAmt = s.optBoolean("showAmountPublicly", false)
                    add(
                        AuthorizedSupporter(
                            id = s.optString("id").ifBlank { UUID.randomUUID().toString() },
                            displayName = name,
                            tier = SupporterTier.fromKey(s.optString("tier")),
                            publicNote = s.optString("publicNote"),
                            publicConsentGranted = true,
                            showAmountPublicly = showAmt,
                            publicAmountLabel = if (showAmt) s.optString("publicAmountLabel") else "",
                            addedAtMillis = s.optLong("addedAtMillis", 0L)
                        )
                    )
                }
            }
        }

        val notifiedIds = buildSet {
            val nArr = obj.optJSONArray("notifiedPaymentIds")
            if (nArr != null) {
                for (i in 0 until nArr.length()) {
                    nArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        }

        SupportConfigState(
            plans = finalPlans,
            customThankYouMessage = obj.optString("customThankYouMessage"),
            supporters = supporters,
            notifiedPaymentIds = notifiedIds,
            lastUpdatedAtMillis = obj.optLong("lastUpdatedAtMillis", 0L)
        )
    }.getOrNull()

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
        val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val dataB64 = Base64.encodeToString(cipher.doFinal(plainText.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        return "$ivB64:$dataB64"
    }

    private fun decrypt(payload: String): String? = try {
        val parts = payload.split(":")
        if (parts.size != 2) null
        else {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }
    } catch (_: Exception) {
        Log.w(TAG, "Unable to decrypt stored support config; falling back to defaults.")
        null
    }

    private companion object {
        const val TAG = "SupportStore"
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val KEY_ALIAS = "gamer_news_support_aes_gcm_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
        const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        const val PBKDF2_ITERATIONS = 120_000
        const val SALT_BYTES = 16
        const val HASH_BITS = 256
    }
}

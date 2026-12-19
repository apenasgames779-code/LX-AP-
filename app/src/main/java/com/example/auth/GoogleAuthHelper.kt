package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.BuildConfig
import com.example.util.UrlUtils
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.security.SecureRandom

sealed interface GoogleSignInResult {
    data class Success(val profile: GoogleAccountProfile) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data object NotConfigured : GoogleSignInResult
    data class Failure(val reason: String) : GoogleSignInResult
}

/**
 * Direct Google OAuth 2.0 / OpenID Connect sign-in via Jetpack Credential Manager.
 * Requests only minimal profile/email identity claims, validates issuer/audience/expiry/nonce,
 * and discards the raw ID token immediately after extracting authorized profile fields.
 */
object GoogleAuthHelper {

    private const val TAG = "GoogleAuthHelper"
    private val VALID_ISSUERS = setOf("https://accounts.google.com", "accounts.google.com")
    private const val CLOCK_SKEW_SECONDS = 60L

    private tailrec fun Context?.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    fun resolveWebClientId(context: Context): String {
        val defaultResId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (defaultResId != 0) {
            val resValue = context.getString(defaultResId).trim()
            if (resValue.isNotEmpty()) return resValue
        }
        return BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
    }

    fun isConfigured(context: Context): Boolean = resolveWebClientId(context).isNotBlank()

    suspend fun signInWithGoogle(context: Context): GoogleSignInResult {
        val clientId = resolveWebClientId(context)
        if (clientId.isBlank()) {
            return GoogleSignInResult.NotConfigured
        }
        val activity = context.findActivity()
            ?: return GoogleSignInResult.Failure("missing_activity_context")

        val credentialManager = CredentialManager.create(context)
        val requestNonce = generateNonce()
        val option = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
            .setNonce(requestNonce)
            .build()
        // Single credential option per request for reliable Android API 36 bottom-sheet behavior
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val profile = parseAndVerifyIdTokenClaims(
                    idToken = googleCred.idToken,
                    expectedAudience = clientId,
                    expectedNonce = requestNonce,
                    fallbackDisplayName = googleCred.displayName,
                    fallbackPhotoUrl = googleCred.profilePictureUri?.toString()
                )
                if (profile != null) {
                    GoogleSignInResult.Success(profile)
                } else {
                    GoogleSignInResult.Failure("invalid_id_token_claims")
                }
            } else {
                GoogleSignInResult.Failure("unexpected_credential_type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}")
            GoogleSignInResult.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Google Sign-In failed: ${e.javaClass.simpleName}")
            GoogleSignInResult.Failure(e.localizedMessage ?: "google_signin_failed")
        }
    }

    suspend fun clearGoogleCredentialState(context: Context) {
        withContext(NonCancellable) {
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear Credential Manager state: ${e.javaClass.simpleName}")
            }
        }
    }

    private fun parseAndVerifyIdTokenClaims(
        idToken: String,
        expectedAudience: String,
        expectedNonce: String,
        fallbackDisplayName: String?,
        fallbackPhotoUrl: String?
    ): GoogleAccountProfile? {
        return try {
            val parts = idToken.split(".")
            if (parts.size != 3) return null
            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val claims = JSONObject(String(payloadBytes, Charsets.UTF_8))

            val issuer = claims.optString("iss")
            if (issuer !in VALID_ISSUERS) return null

            val audience = claims.optString("aud")
            if (audience != expectedAudience) return null

            val nowSeconds = System.currentTimeMillis() / 1000L
            val expSeconds = claims.optLong("exp", 0L)
            if (expSeconds <= nowSeconds - CLOCK_SKEW_SECONDS) return null

            val tokenNonce = claims.optString("nonce")
            if (tokenNonce.isNotEmpty() && tokenNonce != expectedNonce) return null

            val subjectId = claims.optString("sub").takeIf { it.isNotBlank() } ?: return null
            val email = claims.optString("email")
            val emailVerified = claims.optBoolean("email_verified", false)
            val name = claims.optString("name")
                .ifBlank { claims.optString("given_name") }
                .ifBlank { fallbackDisplayName.orEmpty() }
                .ifBlank { email.substringBefore("@") }
            val safePhoto = UrlUtils.sanitizeHttpsUrl(
                claims.optString("picture").ifBlank { fallbackPhotoUrl }
            )

            GoogleAccountProfile(
                subjectId = subjectId,
                displayName = name,
                email = email,
                emailVerified = emailVerified,
                photoUrl = safePhoto,
                grantedScopes = listOf("openid", "profile", "email"),
                connectedAtMillis = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            Log.w(TAG, "Unable to parse Google OIDC ID token claims: ${e.javaClass.simpleName}")
            null
        }
    }

    private fun generateNonce(): String {
        val bytes = ByteArray(24)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }
}

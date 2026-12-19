package com.example.auth

enum class SteamVerificationMethod(val key: String) {
    OPENID_VERIFIED("OPENID_VERIFIED"),
    PUBLIC_LOOKUP("PUBLIC_LOOKUP");

    companion object {
        fun fromKey(key: String?): SteamVerificationMethod =
            entries.firstOrNull { it.key == key } ?: PUBLIC_LOOKUP
    }
}

enum class SteamPrivacyState(val key: String) {
    PUBLIC("public"),
    FRIENDS_ONLY("friendsonly"),
    PRIVATE("private"),
    UNKNOWN("unknown");

    companion object {
        fun fromRaw(raw: String?): SteamPrivacyState = when (raw?.trim()?.lowercase()) {
            "public" -> PUBLIC
            "friendsonly" -> FRIENDS_ONLY
            "private" -> PRIVATE
            else -> UNKNOWN
        }
    }
}

data class GoogleAccountProfile(
    val subjectId: String,
    val displayName: String,
    val email: String,
    val emailVerified: Boolean,
    val photoUrl: String?,
    val grantedScopes: List<String> = listOf("openid", "profile", "email"),
    val connectedAtMillis: Long
)

data class SteamAccountProfile(
    val steamId64: String,
    val personaName: String,
    val avatarUrl: String?,
    val profileUrl: String,
    val privacyState: SteamPrivacyState,
    val verificationMethod: SteamVerificationMethod,
    val connectedAtMillis: Long
)

data class PrivacyConsentState(
    val accepted: Boolean = false,
    val acceptedAtMillis: Long = 0L,
    val policyVersion: Int = CURRENT_POLICY_VERSION
) {
    companion object {
        const val CURRENT_POLICY_VERSION = 1
    }
}

data class LinkedAccountsState(
    val googleAccount: GoogleAccountProfile? = null,
    val steamAccount: SteamAccountProfile? = null,
    val consent: PrivacyConsentState = PrivacyConsentState()
)

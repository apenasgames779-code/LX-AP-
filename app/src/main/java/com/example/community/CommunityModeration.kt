package com.example.community

import androidx.annotation.StringRes
import com.example.R

enum class ModerationSeverity {
    ALLOWED,
    WARNING,
    BLOCKED
}

data class ModerationResult(
    val severity: ModerationSeverity,
    @StringRes val reasonResList: List<Int> = emptyList()
)

/**
 * Real client-side safety validator for community messages, room descriptions, and game invites.
 * Protects players against spam flooding, phishing/scam links, and accidental PII exposure.
 */
object CommunityModeration {

    const val MAX_MESSAGE_LENGTH = 500
    const val MAX_ROOM_NAME_LENGTH = 48
    const val MAX_DESCRIPTION_LENGTH = 300

    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val CPF_REGEX = Regex("\\b\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}\\b")
    private val PHONE_REGEX = Regex("(?:\\+?\\d{1,3}[\\s.-]?)?(?:\\(?\\d{2,3}\\)?[\\s.-]?)\\d{4,5}[\\s.-]?\\d{4}\\b")
    private val CARD_REGEX = Regex("\\b(?:\\d[ -]*?){13,16}\\b")
    private val REPEATED_CHAR_REGEX = Regex("(.)\\1{7,}")
    private val URL_REGEX = Regex("https?://[^\\s]+", RegexOption.IGNORE_CASE)

    private val SCAM_PHRASES = listOf(
        "free robux", "robux gratis", "free nitro", "nitro gratis",
        "free vbucks", "vbucks gratis", "steam gift free", "claim free skin",
        "double your money", "pix duplicado", "send password", "manda a senha",
        "passe sua senha", "codigo de verificacao", "verification code", "2fa code",
        "airdrop crypto", "login here to claim"
    )

    private val SHORTENER_HOSTS = listOf(
        "bit.ly/", "tinyurl.com/", "t.co/", "goo.gl/", "cutt.ly/", "rb.gy/", "is.gd/"
    )

    private val PASSWORD_SHARE_REGEX = Regex(
        "\\b(?:senha|password|pass|pin|cvv|cpf)\\s*[:=]\\s*\\S+",
        RegexOption.IGNORE_CASE
    )

    fun inspect(
        text: String,
        maxLength: Int = MAX_MESSAGE_LENGTH,
        lastSentText: String? = null
    ): ModerationResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return ModerationResult(ModerationSeverity.ALLOWED)
        }

        val blockedReasons = mutableListOf<Int>()
        val warningReasons = mutableListOf<Int>()

        if (trimmed.length > maxLength) {
            blockedReasons += R.string.community_mod_too_long
        }

        val lower = trimmed.lowercase()

        // Scam / phishing checks
        if (SCAM_PHRASES.any { it in lower } || PASSWORD_SHARE_REGEX.containsMatchIn(trimmed)) {
            blockedReasons += R.string.community_mod_scam
        }

        // PII protection
        if (CPF_REGEX.containsMatchIn(trimmed) ||
            CARD_REGEX.containsMatchIn(trimmed)
        ) {
            blockedReasons += R.string.community_mod_pii_sensitive
        } else if (EMAIL_REGEX.containsMatchIn(trimmed) || PHONE_REGEX.containsMatchIn(trimmed)) {
            warningReasons += R.string.community_mod_pii_contact
        }

        // Spam checks
        if (REPEATED_CHAR_REGEX.containsMatchIn(trimmed)) {
            warningReasons += R.string.community_mod_spam_chars
        }
        val letters = trimmed.filter { it.isLetter() }
        if (letters.length >= 16) {
            val upperRatio = letters.count { it.isUpperCase() }.toFloat() / letters.length.toFloat()
            if (upperRatio >= 0.85f) {
                warningReasons += R.string.community_mod_spam_caps
            }
        }
        if (lastSentText != null && lastSentText.trim().equals(trimmed, ignoreCase = true)) {
            blockedReasons += R.string.community_mod_duplicate
        }

        // Suspicious links check
        val urls = URL_REGEX.findAll(trimmed).map { it.value.lowercase() }.toList()
        if (urls.any { url -> url.startsWith("http://") }) {
            warningReasons += R.string.community_mod_http_link
        }
        if (urls.any { url -> SHORTENER_HOSTS.any { host -> host in url } }) {
            warningReasons += R.string.community_mod_shortened_link
        }

        return when {
            blockedReasons.isNotEmpty() -> ModerationResult(
                ModerationSeverity.BLOCKED,
                blockedReasons.distinct()
            )
            warningReasons.isNotEmpty() -> ModerationResult(
                ModerationSeverity.WARNING,
                warningReasons.distinct()
            )
            else -> ModerationResult(ModerationSeverity.ALLOWED)
        }
    }
}

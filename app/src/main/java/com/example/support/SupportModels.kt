package com.example.support

import com.example.R
import java.util.UUID

/**
 * Official LivePix constants and validation limits.
 * Payment confirmation is NEVER performed or simulated client-side.
 */
object LivePixConstants {
    const val OFFICIAL_SUPPORT_URL = "https://livepix.gg/legends789"
    const val OFFICIAL_API_DOCS_URL = "https://docs.livepix.gg"
    const val OFFICIAL_REFUND_HELP_URL = "https://livepix.gg/legends789"
    const val MAX_PLANS = 12
    const val MAX_BENEFITS_PER_PLAN = 8
    const val MAX_BENEFIT_LENGTH = 90
    const val MAX_PLAN_NAME_LENGTH = 32
    const val MAX_AMOUNT_LENGTH = 28
    const val MAX_TAGLINE_LENGTH = 100
    const val MAX_THANK_YOU_LENGTH = 360
    const val MAX_DISPLAY_NAME_LENGTH = 40
    const val MAX_PUBLIC_NOTE_LENGTH = 120
    const val MAX_PLAN_ID_LENGTH = 64
    const val MAX_DURATION_DAYS = 3650
    const val MIN_ADMIN_PIN_LENGTH = 6
    const val MAX_ADMIN_PIN_LENGTH = 32
}

enum class SupporterTier(val key: String) {
    BRONZE("BRONZE"),
    SILVER("SILVER"),
    GOLD("GOLD");

    val labelRes: Int
        get() = when (this) {
            BRONZE -> R.string.support_tier_bronze
            SILVER -> R.string.support_tier_silver
            GOLD -> R.string.support_tier_gold
        }

    val badgeRes: Int
        get() = when (this) {
            BRONZE -> R.string.support_badge_bronze
            SILVER -> R.string.support_badge_silver
            GOLD -> R.string.support_badge_gold
        }

    companion object {
        fun fromKey(key: String?): SupporterTier =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: BRONZE
    }
}

/**
 * Explicitly distinguishes one-time voluntary tips from fixed-duration plans
 * and recurring subscriptions (which require backend LivePix API v2 support).
 */
enum class SupportType(val key: String) {
    ONE_TIME("ONE_TIME"),
    TIMED("TIMED"),
    RECURRING("RECURRING");

    val labelRes: Int
        get() = when (this) {
            ONE_TIME -> R.string.support_type_one_time
            TIMED -> R.string.support_type_timed
            RECURRING -> R.string.support_type_recurring
        }

    companion object {
        fun fromKey(key: String?): SupportType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: ONE_TIME
    }
}

enum class PaymentStatus(val key: String) {
    PENDING("PENDING"),
    CONFIRMED("CONFIRMED"),
    EXPIRED("EXPIRED"),
    CANCELLED("CANCELLED");

    val labelRes: Int
        get() = when (this) {
            PENDING -> R.string.support_pay_status_pending
            CONFIRMED -> R.string.support_pay_status_confirmed
            EXPIRED -> R.string.support_pay_status_expired
            CANCELLED -> R.string.support_pay_status_cancelled
        }

    companion object {
        fun fromKey(key: String?): PaymentStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PENDING
    }
}

data class SupportPlanConfig(
    val id: String = UUID.randomUUID().toString(),
    val customName: String = "",
    val tier: SupporterTier,
    val amountLabel: String,
    val tagline: String,
    val benefits: List<String>,
    val supportType: SupportType = SupportType.ONE_TIME,
    val durationDays: Int = 0,
    val isActive: Boolean = true,
    val livePixPlanId: String = ""
)

/**
 * Represents a supporter who EXPLICITLY authorized public display of their alias & badge.
 * Individual contribution value is hidden unless showAmountPublicly is also explicitly true.
 * Never stores emails, Google/Steam IDs, LivePix credentials, bank details, or payment tokens.
 */
data class AuthorizedSupporter(
    val id: String,
    val displayName: String,
    val tier: SupporterTier,
    val publicNote: String = "",
    val publicConsentGranted: Boolean = false,
    val showAmountPublicly: Boolean = false,
    val publicAmountLabel: String = "",
    val addedAtMillis: Long = 0L
)

/**
 * Represents a server-validated contribution returned exclusively by the creator's
 * HTTPS backend connected to official LivePix API v2.0.0 webhooks.
 */
data class ConfirmedContribution(
    val id: String,
    val planName: String,
    val tier: SupporterTier,
    val supportType: SupportType,
    val status: PaymentStatus,
    val confirmedAtMillis: Long,
    val expiresAtMillis: Long? = null,
    val amountLabelIfAuthorized: String? = null,
    val subscriptionId: String? = null,
    val canCancelRecurring: Boolean = false,
    val canRenew: Boolean = false,
    val supporterAlias: String = ""
)

/**
 * Active dynamic PIX charge issued by the creator's HTTPS backend via LivePix API v2.0.0.
 * Never fabricated locally.
 */
data class ActivePixCharge(
    val chargeId: String,
    val planId: String,
    val planName: String,
    val status: PaymentStatus,
    val pixCopyPaste: String,
    val checkoutUrl: String,
    val expiresAtMillis: Long? = null
)

data class BackendCapabilities(
    val configured: Boolean = false,
    val reachable: Boolean = false,
    val supportsDynamicPix: Boolean = false,
    val supportsRecurring: Boolean = false,
    val checkedAtMillis: Long = 0L
)

data class SupportConfigState(
    val plans: List<SupportPlanConfig> = defaultPlans(),
    val customThankYouMessage: String = "",
    val supporters: List<AuthorizedSupporter> = emptyList(),
    val notifiedPaymentIds: Set<String> = emptySet(),
    val adminPinConfigured: Boolean = false,
    val lastUpdatedAtMillis: Long = 0L
) {
    fun planFor(tier: SupporterTier): SupportPlanConfig =
        plans.firstOrNull { it.tier == tier } ?: defaultPlans().first { it.tier == tier }

    fun activePlans(): List<SupportPlanConfig> = plans.filter { it.isActive }

    companion object {
        const val ID_BRONZE = "bronze"
        const val ID_SILVER = "silver"
        const val ID_GOLD = "gold"

        fun defaultPlans(): List<SupportPlanConfig> = listOf(
            SupportPlanConfig(
                id = ID_BRONZE,
                customName = "",
                tier = SupporterTier.BRONZE,
                amountLabel = "R$ 10,00",
                tagline = "",
                benefits = emptyList(),
                supportType = SupportType.ONE_TIME,
                durationDays = 0,
                isActive = true
            ),
            SupportPlanConfig(
                id = ID_SILVER,
                customName = "",
                tier = SupporterTier.SILVER,
                amountLabel = "R$ 25,00",
                tagline = "",
                benefits = emptyList(),
                supportType = SupportType.TIMED,
                durationDays = 30,
                isActive = true
            ),
            SupportPlanConfig(
                id = ID_GOLD,
                customName = "",
                tier = SupporterTier.GOLD,
                amountLabel = "R$ 50,00",
                tagline = "",
                benefits = emptyList(),
                supportType = SupportType.TIMED,
                durationDays = 30,
                isActive = true
            )
        )
    }
}

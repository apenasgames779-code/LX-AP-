package com.example.support

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Client for an optional, creator-hosted HTTPS backend implementing official
 * LivePix API v2.0.0 OAuth2 & webhook verification.
 *
 * Security invariants:
 * - Zero LivePix client_id / client_secret / webhook tokens ever live in the APK.
 * - Rejects non-HTTPS backend URLs.
 * - Never marks a payment CONFIRMED locally; only reflects server-validated status.
 * - Parses only sanitized display fields (never banking details, CPFs, or passwords).
 */
class LivePixBackendClient(
    private val rawBaseUrl: String = BuildConfig.LIVEPIX_BACKEND_BASE_URL
) {

    private val baseUrl: String? = sanitizeHttpsBaseUrl(rawBaseUrl)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    val isConfigured: Boolean
        get() = baseUrl != null

    suspend fun fetchCapabilities(): BackendCapabilities = withContext(Dispatchers.IO) {
        val url = baseUrl ?: return@withContext BackendCapabilities(configured = false)
        try {
            val req = Request.Builder()
                .url("$url/v1/support/status")
                .header("Accept", "application/json")
                .get()
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    return@withContext BackendCapabilities(
                        configured = true,
                        reachable = false,
                        checkedAtMillis = System.currentTimeMillis()
                    )
                }
                val json = JSONObject(res.body?.string().orEmpty())
                BackendCapabilities(
                    configured = true,
                    reachable = true,
                    supportsDynamicPix = json.optBoolean("supportsDynamicPix", false),
                    supportsRecurring = json.optBoolean("supportsRecurring", false),
                    checkedAtMillis = System.currentTimeMillis()
                )
            }
        } catch (_: Exception) {
            BackendCapabilities(
                configured = true,
                reachable = false,
                checkedAtMillis = System.currentTimeMillis()
            )
        }
    }

    /**
     * Requests a real dynamic PIX charge from the backend (which invokes LivePix POST /v2/payments).
     * Never fabricates a charge or EMV payload locally.
     */
    suspend fun createPixCharge(plan: SupportPlanConfig): Result<ActivePixCharge> =
        withContext(Dispatchers.IO) {
            val url = baseUrl ?: return@withContext Result.failure(
                IllegalStateException("LivePix backend not configured")
            )
            runCatching {
                val payload = JSONObject().apply {
                    put("planId", plan.id)
                    put("tier", plan.tier.key)
                    put("amountLabel", plan.amountLabel)
                    put("supportType", plan.supportType.key)
                    put("durationDays", plan.durationDays)
                    if (plan.livePixPlanId.isNotBlank()) {
                        put("livePixPlanId", plan.livePixPlanId)
                    }
                }
                val req = Request.Builder()
                    .url("$url/v1/payments/pix")
                    .header("Accept", "application/json")
                    .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        error("Charge creation failed (HTTP ${res.code})")
                    }
                    val obj = JSONObject(res.body?.string().orEmpty())
                    val chargeId = obj.optString("chargeId").trim()
                    require(chargeId.isNotEmpty()) { "Missing chargeId" }
                    val checkoutUrl = obj.optString("checkoutUrl").trim()
                        .takeIf { it.startsWith("https://") }
                        ?: LivePixConstants.OFFICIAL_SUPPORT_URL
                    ActivePixCharge(
                        chargeId = chargeId,
                        planId = plan.id,
                        planName = plan.customName.ifBlank { plan.tier.key },
                        status = PaymentStatus.fromKey(obj.optString("status")),
                        pixCopyPaste = obj.optString("pixCopyPaste").trim(),
                        checkoutUrl = checkoutUrl,
                        expiresAtMillis = obj.optLong("expiresAtMillis", 0L).takeIf { it > 0L }
                    )
                }
            }
        }

    /**
     * Checks server-validated webhook status for a specific charge ID.
     */
    suspend fun checkChargeStatus(chargeId: String): Result<PaymentStatus> =
        withContext(Dispatchers.IO) {
            val url = baseUrl ?: return@withContext Result.failure(
                IllegalStateException("LivePix backend not configured")
            )
            val safeId = URLEncoder.encode(chargeId.trim(), "UTF-8")
            runCatching {
                val req = Request.Builder()
                    .url("$url/v1/payments/$safeId/status")
                    .header("Accept", "application/json")
                    .get()
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        error("Status check failed (HTTP ${res.code})")
                    }
                    val obj = JSONObject(res.body?.string().orEmpty())
                    PaymentStatus.fromKey(obj.optString("status"))
                }
            }
        }

    /**
     * Loads sanitized confirmed/verified contribution history from the backend.
     * Never exposes financial values unless the backend marks showAmountPublicly=true.
     */
    suspend fun fetchConfirmedHistory(): Result<List<ConfirmedContribution>> =
        withContext(Dispatchers.IO) {
            val url = baseUrl ?: return@withContext Result.success(emptyList())
            runCatching {
                val req = Request.Builder()
                    .url("$url/v1/payments/history")
                    .header("Accept", "application/json")
                    .get()
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        error("History fetch failed (HTTP ${res.code})")
                    }
                    val raw = res.body?.string().orEmpty().trim()
                    val arr = if (raw.startsWith("[")) {
                        JSONArray(raw)
                    } else {
                        JSONObject(raw).optJSONArray("items") ?: JSONArray()
                    }
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val id = obj.optString("id").trim()
                            if (id.isEmpty()) continue
                            val showAmount = obj.optBoolean("showAmountPublicly", false)
                            add(
                                ConfirmedContribution(
                                    id = id,
                                    planName = obj.optString("planName").trim().take(48),
                                    tier = SupporterTier.fromKey(obj.optString("tier")),
                                    supportType = SupportType.fromKey(obj.optString("supportType")),
                                    status = PaymentStatus.fromKey(obj.optString("status")),
                                    confirmedAtMillis = obj.optLong("confirmedAtMillis", 0L),
                                    expiresAtMillis = obj.optLong("expiresAtMillis", 0L).takeIf { it > 0L },
                                    amountLabelIfAuthorized = if (showAmount) {
                                        obj.optString("amountLabel").trim().take(28).ifBlank { null }
                                    } else null,
                                    subscriptionId = obj.optString("subscriptionId").trim().ifBlank { null },
                                    canCancelRecurring = obj.optBoolean("canCancelRecurring", false),
                                    canRenew = obj.optBoolean("canRenew", false),
                                    supporterAlias = obj.optString("supporterAlias").trim().take(40)
                                )
                            )
                        }
                    }
                }
            }
        }

    /**
     * Requests cancellation of an active recurring LivePix subscription via the creator's backend.
     */
    suspend fun cancelRecurringSubscription(subscriptionId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val url = baseUrl ?: return@withContext Result.failure(
                IllegalStateException("LivePix backend not configured")
            )
            val safeId = URLEncoder.encode(subscriptionId.trim(), "UTF-8")
            runCatching {
                val req = Request.Builder()
                    .url("$url/v1/subscriptions/$safeId/cancel")
                    .header("Accept", "application/json")
                    .post("{}".toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        error("Cancellation failed (HTTP ${res.code})")
                    }
                }
            }
        }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun sanitizeHttpsBaseUrl(raw: String): String? {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isEmpty()) return null
            return runCatching {
                val uri = URI(trimmed)
                if (uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) {
                    trimmed
                } else null
            }.getOrNull()
        }
    }
}

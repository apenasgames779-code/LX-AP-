package com.example.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.example.util.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

/**
 * Official Steam OpenID 2.0 helper + keyless public profile XML lookup.
 * - Never embeds a Steam Web API key inside the APK.
 * - Never asks for Steam passwords, Steam Guard codes, or private data.
 * - Validates OpenID assertions directly against steamcommunity.com via check_authentication.
 */
object SteamAuthHelper {

    private const val TAG = "SteamAuthHelper"
    const val OPENID_ENDPOINT = "https://steamcommunity.com/openid/login"
    private const val OPENID_NS = "http://specs.openid.net/auth/2.0"
    private const val OPENID_IDENTIFIER_SELECT = "http://specs.openid.net/auth/2.0/identifier_select"
    private const val CALLBACK_HOST = "ais-pre-srvrpwsmky7vuans36r67h-901556130771.us-east1.run.app"
    private const val CALLBACK_BASE = "https://$CALLBACK_HOST/steam-openid-callback"
    private const val CALLBACK_REALM = "https://$CALLBACK_HOST"

    private val STEAM_ID64_REGEX = Regex("^\\d{17}$")
    private val CLAIMED_ID_REGEX = Regex("^https://steamcommunity\\.com/openid/id/(\\d{17})$")
    private val VANITY_REGEX = Regex("^[a-zA-Z0-9_\\-]{2,64}$")

    @Volatile
    private var pendingCsrfState: String? = null

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(false)
            .build()
    }

    fun isSteamOpenIdCallback(uri: Uri?): Boolean {
        if (uri == null) return false
        val isCustom = uri.scheme.equals("gamernews", ignoreCase = true) &&
            uri.host.equals("steam-openid-callback", ignoreCase = true)
        val isHttps = uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals(CALLBACK_HOST, ignoreCase = true) &&
            uri.path?.startsWith("/steam-openid-callback") == true
        return (isCustom || isHttps) && uri.getQueryParameter("openid.mode") != null
    }

    fun buildOpenIdAuthUrl(): String {
        val state = generateStateToken()
        pendingCsrfState = state
        val returnTo = "$CALLBACK_BASE?state=${URLEncoder.encode(state, "UTF-8")}"
        val params = listOf(
            "openid.ns" to OPENID_NS,
            "openid.mode" to "checkid_setup",
            "openid.return_to" to returnTo,
            "openid.realm" to CALLBACK_REALM,
            "openid.identity" to OPENID_IDENTIFIER_SELECT,
            "openid.claimed_id" to OPENID_IDENTIFIER_SELECT
        )
        val query = params.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
        return "$OPENID_ENDPOINT?$query"
    }

    fun launchOfficialSteamLogin(context: Context): Boolean {
        val safeUrl = UrlUtils.sanitizeHttpsUrl(buildOpenIdAuthUrl()) ?: return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (e: Exception) {
            Log.w(TAG, "Unable to launch Steam OpenID browser: ${e.javaClass.simpleName}")
            false
        }
    }

    suspend fun verifyOpenIdCallback(callbackUri: Uri): Result<SteamAccountProfile> = withContext(Dispatchers.IO) {
        try {
            val mode = callbackUri.getQueryParameter("openid.mode")
            if (mode != "id_res") {
                return@withContext Result.failure(IllegalStateException("steam_openid_cancelled"))
            }
            val opEndpoint = callbackUri.getQueryParameter("openid.op_endpoint")
            if (opEndpoint != OPENID_ENDPOINT) {
                return@withContext Result.failure(SecurityException("invalid_op_endpoint"))
            }

            // CSRF state check when returned from an in-session launch
            val expectedState = pendingCsrfState
            val returnedState = callbackUri.getQueryParameter("state")
            if (!expectedState.isNullOrBlank() && returnedState != expectedState) {
                return@withContext Result.failure(SecurityException("invalid_csrf_state"))
            }
            pendingCsrfState = null

            val claimedId = callbackUri.getQueryParameter("openid.claimed_id").orEmpty()
            val identity = callbackUri.getQueryParameter("openid.identity").orEmpty()
            if (claimedId != identity) {
                return@withContext Result.failure(SecurityException("mismatched_identity"))
            }
            val steamId64 = CLAIMED_ID_REGEX.matchEntire(claimedId)?.groupValues?.getOrNull(1)
                ?: return@withContext Result.failure(SecurityException("invalid_claimed_id"))

            // Direct OpenID 2.0 check_authentication verification with Steam
            val formBuilder = FormBody.Builder()
            for (paramName in callbackUri.queryParameterNames) {
                if (paramName.startsWith("openid.") && paramName != "openid.mode") {
                    val value = callbackUri.getQueryParameter(paramName) ?: continue
                    formBuilder.add(paramName, value)
                }
            }
            formBuilder.add("openid.mode", "check_authentication")

            val verifyRequest = Request.Builder()
                .url(OPENID_ENDPOINT)
                .post(formBuilder.build())
                .build()

            val isValid = httpClient.newCall(verifyRequest).execute().use { resp ->
                if (!resp.isSuccessful) false
                else resp.body?.string()?.contains("is_valid:true") == true
            }
            if (!isValid) {
                return@withContext Result.failure(SecurityException("openid_signature_rejected"))
            }

            // Fetch public persona details respecting Steam privacy settings
            val publicProfile = fetchPublicProfileBySteamId(steamId64, SteamVerificationMethod.OPENID_VERIFIED)
            Result.success(publicProfile)
        } catch (e: Exception) {
            Log.w(TAG, "Steam OpenID verification failed: ${e.javaClass.simpleName}")
            Result.failure(e)
        }
    }

    /**
     * Links a user-provided public SteamID64 or official steamcommunity.com profile URL
     * using Steam's keyless public XML endpoint (clearly marked as PUBLIC_LOOKUP, not OpenID verified).
     */
    suspend fun lookupPublicSteamProfile(rawInput: String): Result<SteamAccountProfile> = withContext(Dispatchers.IO) {
        val cleaned = rawInput.trim()
        if (cleaned.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("empty_input"))
        }

        val xmlUrl = resolveAllowedSteamXmlUrl(cleaned)
            ?: return@withContext Result.failure(IllegalArgumentException("invalid_steam_identifier"))

        try {
            val request = Request.Builder()
                .url(xmlUrl)
                .header("User-Agent", "GamerNewsAndroid/1.0")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("steam_http_${response.code}"))
                }
                val xml = response.body?.string().orEmpty()
                val parsed = parseSteamProfileXml(xml, fallbackSteamId = extractSteamId64(cleaned))
                    ?: return@withContext Result.failure(IllegalStateException("steam_profile_not_found"))
                Result.success(parsed.copy(verificationMethod = SteamVerificationMethod.PUBLIC_LOOKUP))
            }
        } catch (e: Exception) {
            Log.w(TAG, "Steam public lookup failed: ${e.javaClass.simpleName}")
            Result.failure(e)
        }
    }

    private fun fetchPublicProfileBySteamId(
        steamId64: String,
        verificationMethod: SteamVerificationMethod
    ): SteamAccountProfile {
        val fallback = SteamAccountProfile(
            steamId64 = steamId64,
            personaName = "Steam #$steamId64",
            avatarUrl = null,
            profileUrl = "https://steamcommunity.com/profiles/$steamId64",
            privacyState = SteamPrivacyState.UNKNOWN,
            verificationMethod = verificationMethod,
            connectedAtMillis = System.currentTimeMillis()
        )
        return runCatching {
            val request = Request.Builder()
                .url("https://steamcommunity.com/profiles/$steamId64/?xml=1")
                .header("User-Agent", "GamerNewsAndroid/1.0")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return fallback
                val xml = response.body?.string().orEmpty()
                parseSteamProfileXml(xml, fallbackSteamId = steamId64)
                    ?.copy(verificationMethod = verificationMethod)
                    ?: fallback
            }
        }.getOrDefault(fallback)
    }

    /**
     * Strict SSRF allowlist: only permits steamcommunity.com/profiles/<17 digits>/?xml=1
     * or steamcommunity.com/id/<vanity>/?xml=1 over HTTPS.
     */
    private fun resolveAllowedSteamXmlUrl(input: String): String? {
        if (STEAM_ID64_REGEX.matches(input)) {
            return "https://steamcommunity.com/profiles/$input/?xml=1"
        }
        val normalized = input
            .removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("www.")
        val profilePrefix = "steamcommunity.com/profiles/"
        val vanityPrefix = "steamcommunity.com/id/"
        return when {
            normalized.startsWith(profilePrefix, ignoreCase = true) -> {
                val id = normalized.substring(profilePrefix.length).substringBefore("/").substringBefore("?")
                if (STEAM_ID64_REGEX.matches(id)) "https://steamcommunity.com/profiles/$id/?xml=1" else null
            }
            normalized.startsWith(vanityPrefix, ignoreCase = true) -> {
                val vanity = normalized.substring(vanityPrefix.length).substringBefore("/").substringBefore("?")
                if (VANITY_REGEX.matches(vanity)) "https://steamcommunity.com/id/$vanity/?xml=1" else null
            }
            VANITY_REGEX.matches(input) -> {
                "https://steamcommunity.com/id/$input/?xml=1"
            }
            else -> null
        }
    }

    private fun extractSteamId64(input: String): String? {
        if (STEAM_ID64_REGEX.matches(input)) return input
        val match = Regex("profiles/(\\d{17})").find(input)
        return match?.groupValues?.getOrNull(1)
    }

    private fun parseSteamProfileXml(xml: String, fallbackSteamId: String?): SteamAccountProfile? {
        if (xml.isBlank()) return null
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
            // Disable external entity / DTD resolution safely
            runCatching { setFeature("http://xmlpull.org/v1/doc/features.html#process-docdecl", false) }
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var currentTag: String? = null
        var steamId64: String? = fallbackSteamId
        var personaName: String? = null
        var avatarFull: String? = null
        var privacyStateRaw: String? = null
        var hasError = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> currentTag = parser.name
                XmlPullParser.TEXT -> {
                    val text = parser.text?.trim().orEmpty()
                    if (text.isNotEmpty()) {
                        when (currentTag) {
                            "error" -> hasError = true
                            "steamID64" -> if (STEAM_ID64_REGEX.matches(text)) steamId64 = text
                            "steamID" -> if (personaName == null) personaName = text
                            "avatarFull" -> if (avatarFull == null) avatarFull = UrlUtils.sanitizeHttpsUrl(text)
                            "privacyState" -> if (privacyStateRaw == null) privacyStateRaw = text
                        }
                    }
                }
                XmlPullParser.END_TAG -> currentTag = null
            }
            event = parser.next()
        }

        val resolvedId = steamId64?.takeIf { STEAM_ID64_REGEX.matches(it) } ?: return null
        if (hasError && personaName == null) return null

        val privacy = SteamPrivacyState.fromRaw(privacyStateRaw)
        val isPublic = privacy == SteamPrivacyState.PUBLIC

        return SteamAccountProfile(
            steamId64 = resolvedId,
            personaName = if (isPublic) personaName.orEmpty().ifBlank { "Steam #$resolvedId" } else "Steam #$resolvedId",
            avatarUrl = if (isPublic) avatarFull else null,
            profileUrl = "https://steamcommunity.com/profiles/$resolvedId",
            privacyState = privacy,
            verificationMethod = SteamVerificationMethod.PUBLIC_LOOKUP,
            connectedAtMillis = System.currentTimeMillis()
        )
    }

    private fun generateStateToken(): String {
        val bytes = ByteArray(18)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }
}

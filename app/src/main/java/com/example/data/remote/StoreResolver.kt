package com.example.data.remote

import com.example.data.local.GameOfferEntity
import java.net.URI

/**
 * Resolves real official store names strictly from API store IDs or sanitized HTTPS URLs,
 * detects free-weekend / claimable tags from authentic metadata, and canonicalizes URLs
 * to prevent duplicate news entries.
 */
object StoreResolver {

    fun fromCheapSharkStoreId(storeId: String?): String = when (storeId?.trim()) {
        "1" -> "Steam"
        "2" -> "GamersGate"
        "3" -> "GreenManGaming"
        "7" -> "GOG"
        "8" -> "Origin / EA"
        "11" -> "Humble Store"
        "13" -> "Ubisoft Store"
        "15" -> "Fanatical"
        "21" -> "WinGameStore"
        "23" -> "GameBillet"
        "25" -> "Epic Games Store"
        "27" -> "Gamesplanet"
        "29" -> "2Game"
        "30" -> "IndieGala"
        "35" -> "DreamGame"
        else -> "CheapShark"
    }

    fun resolveOfficialStore(
        officialUrl: String,
        platforms: String,
        fallbackSource: String
    ): String {
        val host = runCatching { URI(officialUrl).host?.lowercase().orEmpty() }.getOrDefault("")
        return when {
            host.contains("steampowered.com") || host.contains("steamcommunity.com") -> "Steam"
            host.contains("epicgames.com") -> "Epic Games Store"
            host.contains("gog.com") -> "GOG"
            host.contains("playstation.com") -> "PlayStation Store"
            host.contains("xbox.com") || host.contains("microsoft.com") -> "Microsoft Store / Xbox"
            host.contains("nintendo.com") || host.contains("nintendo.co") -> "Nintendo eShop"
            host.contains("play.google.com") -> "Google Play"
            host.contains("apps.apple.com") -> "App Store"
            host.contains("itch.io") -> "itch.io"
            host.contains("ubisoft.com") -> "Ubisoft Store"
            host.contains("ea.com") -> "EA App"
            host.contains("humblebundle.com") -> "Humble Store"
            platforms.contains("epic games", ignoreCase = true) -> "Epic Games Store"
            platforms.contains("steam", ignoreCase = true) -> "Steam"
            platforms.contains("gog", ignoreCase = true) -> "GOG"
            platforms.contains("playstation", ignoreCase = true) || platforms.contains("ps4", ignoreCase = true) || platforms.contains("ps5", ignoreCase = true) -> "PlayStation Store"
            platforms.contains("xbox", ignoreCase = true) -> "Microsoft Store / Xbox"
            platforms.contains("nintendo", ignoreCase = true) || platforms.contains("switch", ignoreCase = true) -> "Nintendo eShop"
            platforms.contains("android", ignoreCase = true) -> "Google Play"
            platforms.contains("ios", ignoreCase = true) -> "App Store"
            else -> fallbackSource.ifBlank { "Official Store" }
        }
    }

    fun isFreeWeekendOffer(offer: GameOfferEntity): Boolean {
        val haystack = "${offer.title} ${offer.description} ${offer.genre}".lowercase()
        return haystack.contains("free weekend") ||
            haystack.contains("fim de semana") ||
            haystack.contains("play free this weekend") ||
            haystack.contains("free trial weekend") ||
            haystack.contains("weekend trial")
    }

    fun isClaimableGiveaway(offer: GameOfferEntity): Boolean {
        if (offer.offerType != "LIMITED_TIME") return false
        val genreLower = offer.genre.lowercase()
        return genreLower.contains("game") ||
            genreLower.contains("giveaway") ||
            genreLower.contains("full") ||
            offer.officialUrl.contains("steampowered.com") ||
            offer.officialUrl.contains("epicgames.com") ||
            offer.officialUrl.contains("gog.com") ||
            offer.sourceName in setOf("Steam", "Epic Games Store", "GOG", "PlayStation Store", "Microsoft Store / Xbox", "GamerPower")
    }

    fun canonicalizeUrl(rawUrl: String): String {
        return runCatching {
            val uri = URI(rawUrl.trim())
            val scheme = uri.scheme?.lowercase() ?: "https"
            val host = uri.host?.lowercase()?.removePrefix("www.") ?: return@runCatching rawUrl.trim().lowercase()
            val path = uri.path?.trimEnd('/') ?: ""
            "$scheme://$host$path"
        }.getOrDefault(rawUrl.trim().lowercase())
    }

    fun normalizedTitleKey(title: String): String {
        return title.lowercase()
            .replace(Regex("[^a-z0-9\\u00c0-\\u024f]+"), " ")
            .trim()
    }
}

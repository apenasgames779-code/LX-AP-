package com.example.data.model

import androidx.annotation.StringRes
import com.example.R

enum class NewsCategory(val key: String, @StringRes val labelRes: Int) {
    ALL("ALL", R.string.cat_all),
    PLAYSTATION("PLAYSTATION", R.string.cat_playstation),
    XBOX("XBOX", R.string.cat_xbox),
    PC("PC", R.string.cat_pc),
    NINTENDO("NINTENDO", R.string.cat_nintendo),
    MOBILE("MOBILE", R.string.cat_mobile),
    RESIDENT_EVIL("RESIDENT_EVIL", R.string.cat_resident_evil),
    INDIE("INDIE", R.string.cat_indie),
    UPDATES("UPDATES", R.string.cat_updates);

    companion object {
        fun fromKey(key: String): NewsCategory = entries.firstOrNull { it.key == key } ?: UPDATES
    }
}

enum class OfferType(val key: String, @StringRes val labelRes: Int) {
    LIMITED_TIME("LIMITED_TIME", R.string.badge_limited_time),
    PERMANENT_FREE("PERMANENT_FREE", R.string.badge_permanent_free),
    DEAL("DEAL", R.string.badge_deal);

    companion object {
        fun fromKey(key: String): OfferType = entries.firstOrNull { it.key == key } ?: PERMANENT_FREE
    }
}

enum class FreeGameFilter(@StringRes val labelRes: Int) {
    ALL(R.string.filter_all),
    PERMANENT(R.string.filter_permanent),
    LIMITED(R.string.filter_limited),
    CLAIMABLE(R.string.filter_claimable),
    FREE_WEEKEND(R.string.filter_free_weekend),
    ANDROID(R.string.filter_android),
    PC(R.string.filter_pc),
    PLAYSTATION(R.string.cat_playstation),
    XBOX(R.string.cat_xbox),
    NINTENDO(R.string.cat_nintendo),
    DEALS(R.string.filter_deals)
}

enum class MainTab(val route: String, @StringRes val labelRes: Int) {
    HOME("home", R.string.nav_home),
    NEWS("news", R.string.nav_news),
    FREE("free", R.string.nav_free),
    COMMUNITY("community", R.string.nav_community),
    SAVED("saved", R.string.nav_saved)
}

enum class SavedSubTab(@StringRes val labelRes: Int) {
    NEWS(R.string.saved_tab_news),
    GAMES(R.string.saved_tab_games),
    LISTS(R.string.saved_tab_lists)
}

sealed interface SyncState {
    data object Idle : SyncState
    data object Refreshing : SyncState
    data class Success(
        val timestampMillis: Long,
        val newsCount: Int,
        val offersCount: Int,
        val partialError: String? = null
    ) : SyncState
    data class Error(val message: String, val hasCachedData: Boolean) : SyncState
}

data class NotificationPreferences(
    val notifyNewNews: Boolean = true,
    val notifyFreeGames: Boolean = true,
    val notifyExpiringOffers: Boolean = true,
    val notifyImportantUpdates: Boolean = true,
    val notifyWishlistDeals: Boolean = true,
    val syncIntervalHours: Int = 6,
    val lastSyncTimestamp: Long = 0L,
    val preferredPlatforms: Set<String> = setOf("PC", "PlayStation", "Xbox", "Nintendo", "Android")
)

data class NewItemsSummary(
    val newNewsCount: Int = 0,
    val newFreeGamesCount: Int = 0,
    val expiringOffersCount: Int = 0,
    val importantUpdatesCount: Int = 0,
    val wishlistMatchesCount: Int = 0,
    val topFreeGameTitle: String? = null,
    val topNewsTitle: String? = null,
    val topExpiringTitle: String? = null,
    val topUpdateTitle: String? = null,
    val topWishlistTitle: String? = null
)

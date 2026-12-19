package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.NotificationPreferences
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gamer_news_prefs")

data class LanguagePreferences(
    val languageSetting: String = "auto", // "auto" or AppLanguage.code
    val autoTranslateNews: Boolean = false
) {
    val resolvedLanguage: AppLanguage
        get() = if (languageSetting == "auto") {
            AppLanguage.detectSystemLanguage()
        } else {
            AppLanguage.fromCode(languageSetting)
        }

    val isAutoDetect: Boolean
        get() = languageSetting == "auto"
}

class PreferencesManager(private val context: Context) {

    private object Keys {
        val NOTIFY_NEW_NEWS = booleanPreferencesKey("notify_new_news")
        val NOTIFY_FREE_GAMES = booleanPreferencesKey("notify_free_games")
        val NOTIFY_EXPIRING_OFFERS = booleanPreferencesKey("notify_expiring_offers")
        val NOTIFY_IMPORTANT_UPDATES = booleanPreferencesKey("notify_important_updates")
        val NOTIFY_WISHLIST_DEALS = booleanPreferencesKey("notify_wishlist_deals")
        val SYNC_INTERVAL_HOURS = intPreferencesKey("sync_interval_hours")
        val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
        val PREFERRED_PLATFORMS = stringSetPreferencesKey("preferred_platforms")
        val NOTIFIED_OFFER_IDS = stringSetPreferencesKey("notified_offer_ids")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val AUTO_TRANSLATE_NEWS = booleanPreferencesKey("auto_translate_news")
    }

    val notificationPreferences: Flow<NotificationPreferences> = context.dataStore.data.map { prefs ->
        NotificationPreferences(
            notifyNewNews = prefs[Keys.NOTIFY_NEW_NEWS] ?: true,
            notifyFreeGames = prefs[Keys.NOTIFY_FREE_GAMES] ?: true,
            notifyExpiringOffers = prefs[Keys.NOTIFY_EXPIRING_OFFERS] ?: true,
            notifyImportantUpdates = prefs[Keys.NOTIFY_IMPORTANT_UPDATES] ?: true,
            notifyWishlistDeals = prefs[Keys.NOTIFY_WISHLIST_DEALS] ?: true,
            syncIntervalHours = prefs[Keys.SYNC_INTERVAL_HOURS] ?: 6,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TIMESTAMP] ?: 0L,
            preferredPlatforms = prefs[Keys.PREFERRED_PLATFORMS]
                ?: setOf("PC", "PlayStation", "Xbox", "Nintendo", "Android")
        )
    }

    val languagePreferences: Flow<LanguagePreferences> = context.dataStore.data.map { prefs ->
        LanguagePreferences(
            languageSetting = prefs[Keys.LANGUAGE_CODE] ?: "pt-BR",
            autoTranslateNews = prefs[Keys.AUTO_TRANSLATE_NEWS] ?: false
        )
    }

    suspend fun getPreferencesSnapshot(): NotificationPreferences = notificationPreferences.first()
    suspend fun getLanguageSnapshot(): LanguagePreferences = languagePreferences.first()

    suspend fun setLanguageCode(codeOrAuto: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = codeOrAuto }
    }

    suspend fun setAutoTranslateNews(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_TRANSLATE_NEWS] = enabled }
    }

    suspend fun setLastSyncTimestamp(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_TIMESTAMP] = timestamp }
    }

    suspend fun setNotifyNewNews(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_NEW_NEWS] = enabled }
    }

    suspend fun setNotifyFreeGames(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_FREE_GAMES] = enabled }
    }

    suspend fun setNotifyExpiringOffers(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_EXPIRING_OFFERS] = enabled }
    }

    suspend fun setNotifyImportantUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_IMPORTANT_UPDATES] = enabled }
    }

    suspend fun setNotifyWishlistDeals(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFY_WISHLIST_DEALS] = enabled }
    }

    suspend fun setSyncIntervalHours(hours: Int) {
        context.dataStore.edit { it[Keys.SYNC_INTERVAL_HOURS] = hours.coerceIn(1, 24) }
    }

    suspend fun togglePreferredPlatform(platform: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PREFERRED_PLATFORMS]?.toMutableSet()
                ?: mutableSetOf("PC", "PlayStation", "Xbox", "Nintendo", "Android")
            if (current.contains(platform)) {
                if (current.size > 1) current.remove(platform)
            } else {
                current.add(platform)
            }
            prefs[Keys.PREFERRED_PLATFORMS] = current
        }
    }

    suspend fun getNotifiedOfferIds(): Set<String> {
        return context.dataStore.data.first()[Keys.NOTIFIED_OFFER_IDS] ?: emptySet()
    }

    suspend fun addNotifiedOfferIds(ids: Set<String>) {
        context.dataStore.edit { prefs ->
            val merged = (prefs[Keys.NOTIFIED_OFFER_IDS] ?: emptySet()) + ids
            prefs[Keys.NOTIFIED_OFFER_IDS] = merged.toList().takeLast(200).toSet()
        }
    }
}

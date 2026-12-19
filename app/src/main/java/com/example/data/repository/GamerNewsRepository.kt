package com.example.data.repository

import com.example.ai.TranslationResult
import com.example.ai.TranslationService
import com.example.data.local.CustomListEntity
import com.example.data.local.CustomListItemEntity
import com.example.data.local.FavoriteGameEntity
import com.example.data.local.FavoriteNewsEntity
import com.example.data.local.GameOfferEntity
import com.example.data.local.GamerNewsDao
import com.example.data.local.LanguagePreferences
import com.example.data.local.NewsEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.NewItemsSummary
import com.example.data.model.NewsCategory
import com.example.data.model.NotificationPreferences
import com.example.data.model.OfferType
import com.example.data.remote.NetworkClient
import com.example.data.remote.RssFeedParser
import com.example.data.remote.StoreResolver
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.first
import com.example.util.DateUtils
import com.example.util.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class GamerNewsRepository(
    private val dao: GamerNewsDao,
    private val prefs: PreferencesManager,
    private val translationService: TranslationService
) {
    // News Streams
    val allNews: Flow<List<NewsEntity>> = dao.observeAllNews()
    val releaseNews: Flow<List<NewsEntity>> = dao.observeReleaseNews()
    val updateNews: Flow<List<NewsEntity>> = dao.observeUpdateNews()

    // Offers Streams
    val allOffers: Flow<List<GameOfferEntity>> = dao.observeAllOffers()
    val popularGames: Flow<List<GameOfferEntity>> = dao.observePopularGames()

    // Favorites
    val favoriteNewsIds: Flow<List<String>> = dao.observeFavoriteNewsIds()
    val favoriteNews: Flow<List<NewsEntity>> = dao.observeFavoriteNews()
    val favoriteGameIds: Flow<List<String>> = dao.observeFavoriteGameIds()
    val favoriteGames: Flow<List<GameOfferEntity>> = dao.observeFavoriteGames()

    // Custom Lists
    val customLists: Flow<List<CustomListEntity>> = dao.observeCustomLists()
    val allListItems: Flow<List<CustomListItemEntity>> = dao.observeAllListItems()

    // Preferences
    val notificationPreferences: Flow<NotificationPreferences> = prefs.notificationPreferences
    val languagePreferences: Flow<LanguagePreferences> = prefs.languagePreferences

    fun observeTranslations(targetLangCode: String): Flow<List<TranslatedContentEntity>> =
        dao.observeTranslationsForLanguage(targetLangCode)

    suspend fun getOrTranslateNews(
        article: NewsEntity,
        targetLanguage: AppLanguage
    ): Result<TranslatedContentEntity> = withContext(Dispatchers.IO) {
        val cached = dao.getTranslation(article.id, "NEWS", targetLanguage.code)
        if (cached != null) return@withContext Result.success(cached)

        when (
            val result = translationService.translateContent(
                title = article.title,
                description = article.description,
                sourceLangCode = article.sourceLanguage,
                targetLanguage = targetLanguage
            )
        ) {
            is TranslationResult.Success -> {
                val entity = TranslatedContentEntity(
                    itemId = article.id,
                    itemType = "NEWS",
                    targetLang = targetLanguage.code,
                    translatedTitle = result.data.title,
                    translatedDescription = result.data.description,
                    translatedInstructions = ""
                )
                dao.upsertTranslation(entity)
                Result.success(entity)
            }
            is TranslationResult.Error -> Result.failure(Exception(result.message))
        }
    }

    suspend fun getOrTranslateOffer(
        offer: GameOfferEntity,
        targetLanguage: AppLanguage
    ): Result<TranslatedContentEntity> = withContext(Dispatchers.IO) {
        val cached = dao.getTranslation(offer.id, "GAME", targetLanguage.code)
        if (cached != null) return@withContext Result.success(cached)

        when (
            val result = translationService.translateContent(
                title = offer.title,
                description = offer.description,
                instructions = offer.instructions,
                sourceLangCode = offer.sourceLanguage,
                targetLanguage = targetLanguage
            )
        ) {
            is TranslationResult.Success -> {
                val entity = TranslatedContentEntity(
                    itemId = offer.id,
                    itemType = "GAME",
                    targetLang = targetLanguage.code,
                    translatedTitle = result.data.title,
                    translatedDescription = result.data.description,
                    translatedInstructions = result.data.instructions
                )
                dao.upsertTranslation(entity)
                Result.success(entity)
            }
            is TranslationResult.Error -> Result.failure(Exception(result.message))
        }
    }

    suspend fun toggleFavoriteNews(newsId: String, currentlySaved: Boolean) {
        if (currentlySaved) dao.removeFavoriteNews(newsId)
        else dao.addFavoriteNews(FavoriteNewsEntity(newsId))
    }

    suspend fun toggleFavoriteGame(gameId: String, currentlySaved: Boolean) {
        if (currentlySaved) dao.removeFavoriteGame(gameId)
        else dao.addFavoriteGame(FavoriteGameEntity(gameId))
    }

    suspend fun createCustomList(name: String, description: String, accentKey: String): Long {
        return dao.createList(
            CustomListEntity(
                name = name.trim(),
                description = description.trim(),
                accentColorKey = accentKey
            )
        )
    }

    suspend fun deleteCustomList(listId: Long) = dao.deleteList(listId)

    suspend fun toggleItemInList(listId: Long, itemId: String, itemType: String, currentlyInList: Boolean) {
        if (currentlyInList) dao.removeItemFromList(listId, itemId, itemType)
        else dao.addItemToList(CustomListItemEntity(listId, itemId, itemType))
    }

    suspend fun setLanguageCode(codeOrAuto: String) = prefs.setLanguageCode(codeOrAuto)
    suspend fun setAutoTranslateNews(enabled: Boolean) = prefs.setAutoTranslateNews(enabled)
    suspend fun updateNotifyNewNews(enabled: Boolean) = prefs.setNotifyNewNews(enabled)
    suspend fun updateNotifyFreeGames(enabled: Boolean) = prefs.setNotifyFreeGames(enabled)
    suspend fun updateNotifyExpiringOffers(enabled: Boolean) = prefs.setNotifyExpiringOffers(enabled)
    suspend fun updateNotifyImportantUpdates(enabled: Boolean) = prefs.setNotifyImportantUpdates(enabled)
    suspend fun updateNotifyWishlistDeals(enabled: Boolean) = prefs.setNotifyWishlistDeals(enabled)
    suspend fun updateSyncInterval(hours: Int) = prefs.setSyncIntervalHours(hours)
    suspend fun togglePreferredPlatform(platform: String) = prefs.togglePreferredPlatform(platform)

    suspend fun hasCachedData(): Boolean = dao.countNews() > 0 || dao.countOffers() > 0

    suspend fun isCacheStale(maxAgeMinutes: Long = 30L): Boolean {
        val lastSync = prefs.getPreferencesSnapshot().lastSyncTimestamp
        if (lastSync <= 0L) return true
        return System.currentTimeMillis() - lastSync > TimeUnit.MINUTES.toMillis(maxAgeMinutes)
    }

    suspend fun refreshAll(force: Boolean = false): Result<NewItemsSummary> = withContext(Dispatchers.IO) {
        if (!force && !isCacheStale() && hasCachedData()) {
            return@withContext Result.success(NewItemsSummary())
        }

        val previousNewsIds = dao.getAllNewsIds().toSet()
        val previousOfferIds = dao.getAllOfferIds().toSet()
        val notifiedOfferIds = prefs.getNotifiedOfferIds()

        val fetchedNews = mutableListOf<NewsEntity>()
        val fetchedOffers = mutableListOf<GameOfferEntity>()
        var succeededSources = 0

        coroutineScope {
            // 1. Official & International RSS News Feeds in parallel
            val rssJobs = RssFeedParser.officialSources.map { source ->
                async {
                    runCatching { RssFeedParser.fetchFeed(source) }.getOrDefault(emptyList())
                }
            }

            // 2. Steam Official News for Resident Evil franchise
            val residentEvilJobs = listOf(2050650 to "Resident Evil 4", 1196590 to "Resident Evil Village", 883710 to "Resident Evil 2").map { (appId, gameName) ->
                async {
                    runCatching {
                        val response = NetworkClient.steamNewsApi.getNewsForApp(appId = appId, count = 4)
                        val items = response.appNews?.newsItems.orEmpty()
                        items.mapNotNull { item ->
                            val safeUrl = UrlUtils.sanitizeHttpsUrl(item.url) ?: return@mapNotNull null
                            val title = RssFeedParser.cleanHtml(item.title ?: "").ifBlank { return@mapNotNull null }
                            val desc = RssFeedParser.cleanHtml(item.contents ?: "").take(340)
                            val pubMillis = (item.date ?: 0L) * 1000L
                            NewsEntity(
                                id = RssFeedParser.hashId("steam-re:$appId:${item.gid ?: safeUrl}"),
                                title = title,
                                description = desc.ifBlank { gameName },
                                imageUrl = "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/$appId/header.jpg",
                                articleUrl = safeUrl,
                                sourceName = "Steam / Capcom",
                                category = NewsCategory.RESIDENT_EVIL.key,
                                platformTags = "PC,Steam,PlayStation,Xbox",
                                publishedAt = if (pubMillis > 0L) pubMillis else System.currentTimeMillis(),
                                isRelease = false,
                                isUpdate = true,
                                sourceLanguage = "en",
                                cachedAt = System.currentTimeMillis()
                            )
                        }
                    }.getOrDefault(emptyList())
                }
            }

            // 3. GamerPower API
            val gamerPowerJob = async {
                runCatching {
                    NetworkClient.gamerPowerApi.getGiveaways(sortBy = "popularity").take(45).mapNotNull { dto ->
                        if (dto.status?.equals("Active", ignoreCase = true) == false) return@mapNotNull null
                        val title = dto.title?.trim().orEmpty()
                        val officialUrl = UrlUtils.sanitizeHttpsUrl(dto.openGiveawayUrl ?: dto.gamerPowerUrl)
                        if (title.isBlank() || officialUrl == null) return@mapNotNull null
                        val plat = dto.platforms?.trim().orEmpty().ifBlank { "PC" }
                        val rawEnd = dto.endDate?.trim().orEmpty()
                        val endMillis = DateUtils.parseToMillis(rawEnd)
                        // Verify offer availability: skip giveaways already expired
                        if (endMillis in 1L..System.currentTimeMillis()) return@mapNotNull null
                        val worth = dto.worth?.trim().orEmpty().let {
                            if (it.isBlank() || it.equals("N/A", ignoreCase = true)) "FREE" else it.replace("$", "US$ ")
                        }
                        val users = dto.users ?: 0
                        val verifiedStore = StoreResolver.resolveOfficialStore(officialUrl, plat, "GamerPower")
                        GameOfferEntity(
                            id = "gp_${dto.id}",
                            title = title,
                            description = RssFeedParser.cleanHtml(dto.description.orEmpty()).ifBlank { title },
                            instructions = RssFeedParser.cleanHtml(dto.instructions.orEmpty()),
                            imageUrl = UrlUtils.sanitizeHttpsUrl(dto.image ?: dto.thumbnail),
                            officialUrl = officialUrl,
                            offerType = OfferType.LIMITED_TIME.key,
                            platforms = plat,
                            platformCategory = classifyOfferPlatforms(plat),
                            genre = dto.type?.trim().orEmpty().ifBlank { "Giveaway" },
                            developer = "Official Offer",
                            publisher = verifiedStore,
                            releaseDate = dto.publishedDate?.substringBefore(" ").orEmpty(),
                            worthLabel = worth,
                            salePriceLabel = "FREE",
                            savingsPercent = 100,
                            rawEndDate = rawEnd,
                            endDateMillis = endMillis,
                            sourceName = verifiedStore,
                            sourceLanguage = "en",
                            usersClaimed = users,
                            isPopular = users > 2500,
                            fetchedAt = System.currentTimeMillis()
                        )
                    }
                }.getOrDefault(emptyList())
            }

            // 4. FreeToGame API
            val freeToGameJob = async {
                runCatching {
                    NetworkClient.freeToGameApi.getGames(sortBy = "popularity").take(45).mapIndexedNotNull { idx, dto ->
                        val title = dto.title?.trim().orEmpty()
                        val officialUrl = UrlUtils.sanitizeHttpsUrl(dto.gameUrl ?: dto.profileUrl)
                        if (title.isBlank() || officialUrl == null) return@mapIndexedNotNull null
                        val plat = dto.platform?.trim().orEmpty().ifBlank { "PC" }
                        val verifiedStore = StoreResolver.resolveOfficialStore(officialUrl, plat, "FreeToGame")
                        GameOfferEntity(
                            id = "ftg_${dto.id}",
                            title = title,
                            description = RssFeedParser.cleanHtml(dto.shortDescription.orEmpty()).ifBlank { title },
                            instructions = "",
                            imageUrl = UrlUtils.sanitizeHttpsUrl(dto.thumbnail),
                            officialUrl = officialUrl,
                            offerType = OfferType.PERMANENT_FREE.key,
                            platforms = plat,
                            platformCategory = classifyOfferPlatforms(plat),
                            genre = dto.genre?.trim().orEmpty().ifBlank { "Free-to-Play" },
                            developer = dto.developer?.trim().orEmpty(),
                            publisher = dto.publisher?.trim().orEmpty(),
                            releaseDate = dto.releaseDate?.trim().orEmpty(),
                            worthLabel = "FREE",
                            salePriceLabel = "FREE TO PLAY",
                            savingsPercent = 0,
                            rawEndDate = "",
                            endDateMillis = 0L,
                            sourceName = verifiedStore,
                            sourceLanguage = "en",
                            usersClaimed = (45 - idx) * 100,
                            isPopular = idx < 12,
                            fetchedAt = System.currentTimeMillis()
                        )
                    }
                }.getOrDefault(emptyList())
            }

            // 5. CheapShark API
            val cheapSharkJob = async {
                runCatching {
                    NetworkClient.cheapSharkApi.getDeals().take(24).mapNotNull { dto ->
                        val dealId = dto.dealId?.trim().orEmpty()
                        val title = dto.title?.trim().orEmpty()
                        if (dealId.isBlank() || title.isBlank()) return@mapNotNull null
                        val normal = dto.normalPrice?.toDoubleOrNull() ?: 0.0
                        val sale = dto.salePrice?.toDoubleOrNull() ?: 0.0
                        val savings = dto.savings?.toDoubleOrNull()?.roundToInt() ?: 0
                        if (savings <= 0) return@mapNotNull null
                        val redirectUrl = UrlUtils.sanitizeHttpsUrl("https://www.cheapshark.com/redirect?dealID=$dealId")
                            ?: return@mapNotNull null
                        val storeName = StoreResolver.fromCheapSharkStoreId(dto.storeId)
                        val ratingText = dto.steamRatingPercent?.takeIf { it.isNotBlank() && it != "0" }?.let { " • Steam: $it%" } ?: ""
                        GameOfferEntity(
                            id = "cs_$dealId",
                            title = title,
                            description = "-$savings%$ratingText",
                            instructions = "",
                            imageUrl = UrlUtils.sanitizeHttpsUrl(dto.thumb),
                            officialUrl = redirectUrl,
                            offerType = if (sale <= 0.0) OfferType.LIMITED_TIME.key else OfferType.DEAL.key,
                            platforms = if (storeName == "Steam") "PC, Steam" else "PC",
                            platformCategory = "PC",
                            genre = "Deal",
                            developer = "",
                            publisher = storeName,
                            releaseDate = "",
                            worthLabel = formatUsd(normal),
                            salePriceLabel = if (sale <= 0.0) "FREE" else formatUsd(sale),
                            savingsPercent = savings,
                            rawEndDate = "",
                            endDateMillis = 0L,
                            sourceName = storeName,
                            sourceLanguage = "en",
                            usersClaimed = savings * 10,
                            isPopular = savings >= 75,
                            fetchedAt = System.currentTimeMillis()
                        )
                    }
                }.getOrDefault(emptyList())
            }

            rssJobs.awaitAll().forEach {
                if (it.isNotEmpty()) {
                    succeededSources++
                    fetchedNews.addAll(it)
                }
            }
            residentEvilJobs.awaitAll().forEach {
                if (it.isNotEmpty()) {
                    succeededSources++
                    fetchedNews.addAll(it)
                }
            }
            gamerPowerJob.await().let {
                if (it.isNotEmpty()) {
                    succeededSources++
                    fetchedOffers.addAll(it)
                }
            }
            freeToGameJob.await().let {
                if (it.isNotEmpty()) {
                    succeededSources++
                    fetchedOffers.addAll(it)
                }
            }
            cheapSharkJob.await().let {
                if (it.isNotEmpty()) {
                    succeededSources++
                    fetchedOffers.addAll(it)
                }
            }
        }

        if (succeededSources == 0 || (fetchedNews.isEmpty() && fetchedOffers.isEmpty())) {
            return@withContext Result.failure(Exception("SYNC_FAILED"))
        }

        // Deduplicate news by ID, canonical URL, and normalized title so cross-posts never repeat
        val uniqueNews = fetchedNews
            .sortedByDescending { it.publishedAt }
            .distinctBy { it.id }
            .distinctBy { StoreResolver.canonicalizeUrl(it.articleUrl) }
            .distinctBy { StoreResolver.normalizedTitleKey(it.title) }

        val uniqueOffers = fetchedOffers
            .filter { it.endDateMillis == 0L || it.endDateMillis > System.currentTimeMillis() }
            .distinctBy { it.id }
        if (uniqueNews.isNotEmpty()) dao.upsertNews(uniqueNews)
        if (uniqueOffers.isNotEmpty()) dao.upsertOffers(uniqueOffers)

        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(14)
        dao.pruneOldNews(cutoff)
        dao.pruneOldOffers(cutoff)

        prefs.setLastSyncTimestamp(System.currentTimeMillis())

        val isFirstSync = previousNewsIds.isEmpty() && previousOfferIds.isEmpty()
        val newNews = if (isFirstSync) emptyList() else uniqueNews.filter { it.id !in previousNewsIds }
        val newLimitedFree = if (isFirstSync) emptyList() else uniqueOffers.filter {
            it.offerType == OfferType.LIMITED_TIME.key && it.id !in previousOfferIds && it.id !in notifiedOfferIds
        }
        val expiringSoon = uniqueOffers.filter {
            it.offerType == OfferType.LIMITED_TIME.key &&
                DateUtils.isExpiringSoon(it.endDateMillis) &&
                it.id !in notifiedOfferIds
        }
        val newUpdates = newNews.filter { it.isUpdate || it.category == NewsCategory.RESIDENT_EVIL.key }

        // Wishlist / favorite game deal matching
        val favGames = runCatching { dao.observeFavoriteGames().first() }.getOrDefault(emptyList())
        val favTitleKeys = favGames.map { StoreResolver.normalizedTitleKey(it.title) }.filter { it.length >= 4 }.toSet()
        val wishlistMatches = if (isFirstSync || favTitleKeys.isEmpty()) emptyList() else uniqueOffers.filter { offer ->
            offer.id !in previousOfferIds &&
                offer.id !in notifiedOfferIds &&
                offer.offerType in setOf(OfferType.LIMITED_TIME.key, OfferType.DEAL.key) &&
                favTitleKeys.any { key -> StoreResolver.normalizedTitleKey(offer.title).contains(key) }
        }

        val toMarkNotified = (newLimitedFree.map { it.id } + expiringSoon.map { it.id } + wishlistMatches.map { it.id }).toSet()
        if (toMarkNotified.isNotEmpty()) prefs.addNotifiedOfferIds(toMarkNotified)

        Result.success(
            NewItemsSummary(
                newNewsCount = newNews.size,
                newFreeGamesCount = newLimitedFree.size,
                expiringOffersCount = expiringSoon.size,
                importantUpdatesCount = newUpdates.size,
                wishlistMatchesCount = wishlistMatches.size,
                topFreeGameTitle = newLimitedFree.firstOrNull()?.title,
                topNewsTitle = newNews.firstOrNull()?.title,
                topExpiringTitle = expiringSoon.firstOrNull()?.title,
                topUpdateTitle = newUpdates.firstOrNull()?.title,
                topWishlistTitle = wishlistMatches.firstOrNull()?.title
            )
        )
    }

    private fun classifyOfferPlatforms(rawPlatforms: String): String {
        val lower = rawPlatforms.lowercase()
        val tags = mutableSetOf<String>()
        if (lower.contains("pc") || lower.contains("steam") || lower.contains("epic") || lower.contains("gog") || lower.contains("browser") || lower.contains("windows") || lower.contains("itch.io") || lower.contains("ubisoft")) {
            tags.add("PC")
        }
        if (lower.contains("android") || lower.contains("ios") || lower.contains("mobile")) {
            tags.add("ANDROID")
        }
        if (lower.contains("playstation") || lower.contains("ps4") || lower.contains("ps5") || lower.contains("xbox") || lower.contains("nintendo") || lower.contains("switch") || lower.contains("console")) {
            tags.add("CONSOLE")
        }
        if (tags.isEmpty()) tags.add("PC")
        return tags.joinToString(",")
    }

    private fun formatUsd(amount: Double): String {
        return String.format(Locale.US, "$%.2f", amount)
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GameOfferEntity
import com.example.data.local.NewsEntity
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.FreeGameFilter
import com.example.data.model.NewsCategory
import com.example.data.model.OfferType
import com.example.data.model.SyncState
import com.example.i18n.i18nString
import com.example.ui.components.CompactGameOfferCard
import com.example.ui.components.CompactNewsCarouselCard
import com.example.ui.components.EmptyDataState
import com.example.ui.components.HeroNewsCard
import com.example.ui.components.LivePulseDot
import com.example.ui.components.LoadingFeedSkeleton
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.OfflineBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.PulseRed

@Composable
fun HomeScreen(
    allNews: List<NewsEntity>,
    releaseNews: List<NewsEntity>,
    updateNews: List<NewsEntity>,
    allOffers: List<GameOfferEntity>,
    popularGames: List<GameOfferEntity>,
    recommendedOffers: List<GameOfferEntity>,
    favoriteNewsIds: Set<String>,
    translationsMap: Map<String, TranslatedContentEntity>,
    syncState: SyncState,
    onRetryRefresh: () -> Unit,
    onNewsClick: (NewsEntity) -> Unit,
    onToggleSaveNews: (String) -> Unit,
    onOfferClick: (GameOfferEntity) -> Unit,
    onOpenNewsCategory: (NewsCategory) -> Unit,
    onOpenFreeFilter: (FreeGameFilter) -> Unit,
    onOpenSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEmpty = allNews.isEmpty() && allOffers.isEmpty()
    val heroItems = allNews.take(4)
    val limitedFreeHighlights = allOffers.filter { it.offerType == OfferType.LIMITED_TIME.key }.take(8)
    val permanentFreeHighlights = allOffers.filter { it.offerType == OfferType.PERMANENT_FREE.key }.take(8)
    val recentNews = allNews.drop(4).take(6).ifEmpty { allNews.take(6) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Offline / Error Banner when cache exists
        if (syncState is SyncState.Error && !isEmpty) {
            item {
                OfflineBanner(
                    message = i18nString(R.string.offline_banner_home),
                    onRetry = onRetryRefresh
                )
            }
        }

        if (isEmpty && syncState is SyncState.Refreshing) {
            item { LoadingFeedSkeleton() }
            return@LazyColumn
        }

        if (isEmpty) {
            item {
                EmptyDataState(
                    title = i18nString(R.string.empty_offline_title),
                    description = i18nString(R.string.empty_offline_desc),
                    buttonLabel = i18nString(R.string.action_refresh),
                    onButtonClick = onRetryRefresh
                )
            }
            return@LazyColumn
        }

        // 1. Hero Spotlight Carousel
        if (heroItems.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { heroItems.size })
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val article = heroItems[page]
                        HeroNewsCard(
                            article = article,
                            isSaved = article.id in favoriteNewsIds,
                            translation = translationsMap["NEWS:${article.id}"],
                            onClick = { onNewsClick(article) },
                            onToggleSave = { onToggleSaveNews(article.id) }
                        )
                    }
                    // Page indicator dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(heroItems.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(5.dp)
                                    .width(if (selected) 20.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) NeonPurple else ObsidianBorder)
                            )
                        }
                    }
                }
            }
        }

        // 1b. Support Gamer News Banner (LivePix)
        item {
            SupportHomeBanner(onOpenSupport = onOpenSupport)
        }

        // 2. Quick Stat Banner: Limited Time vs Permanent Free vs Deals
        item {
            val limitedCount = allOffers.count { it.offerType == OfferType.LIMITED_TIME.key }
            val permanentCount = allOffers.count { it.offerType == OfferType.PERMANENT_FREE.key }
            val dealsCount = allOffers.count { it.offerType == OfferType.DEAL.key }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickHighlightTile(
                    label = i18nString(R.string.home_stat_limited),
                    count = "$limitedCount",
                    color = AmberExpiring,
                    onClick = { onOpenFreeFilter(FreeGameFilter.LIMITED) },
                    modifier = Modifier.weight(1f)
                )
                QuickHighlightTile(
                    label = i18nString(R.string.home_stat_permanent),
                    count = "$permanentCount",
                    color = EmeraldFree,
                    onClick = { onOpenFreeFilter(FreeGameFilter.PERMANENT) },
                    modifier = Modifier.weight(1f)
                )
                QuickHighlightTile(
                    label = i18nString(R.string.home_stat_deals),
                    count = "$dealsCount",
                    color = CyberBlue,
                    onClick = { onOpenFreeFilter(FreeGameFilter.DEALS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Featured Free Games (Limited Time)
        if (limitedFreeHighlights.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = i18nString(R.string.home_section_free),
                        accentColor = AmberExpiring,
                        actionLabel = i18nString(R.string.action_see_all),
                        onActionClick = { onOpenFreeFilter(FreeGameFilter.LIMITED) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(limitedFreeHighlights, key = { it.id }) { offer ->
                            CompactGameOfferCard(
                                offer = offer,
                                translation = translationsMap["GAME:${offer.id}"],
                                onClick = { onOfferClick(offer) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Recent News
        if (recentNews.isNotEmpty()) {
            item {
                SectionHeader(
                    title = i18nString(R.string.home_section_recent),
                    accentColor = NeonPurple,
                    actionLabel = i18nString(R.string.action_all),
                    onActionClick = { onOpenNewsCategory(NewsCategory.ALL) }
                )
            }
            items(recentNews, key = { "home_news_${it.id}" }) { article ->
                NewsArticleCard(
                    article = article,
                    isSaved = article.id in favoriteNewsIds,
                    translation = translationsMap["NEWS:${article.id}"],
                    onClick = { onNewsClick(article) },
                    onToggleSave = { onToggleSaveNews(article.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 5. Releases
        if (releaseNews.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = i18nString(R.string.home_section_releases),
                        accentColor = CyberBlue,
                        actionLabel = i18nString(R.string.action_explore),
                        onActionClick = { onOpenNewsCategory(NewsCategory.ALL) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(releaseNews, key = { "rel_${it.id}" }) { article ->
                            CompactNewsCarouselCard(
                                article = article,
                                translation = translationsMap["NEWS:${article.id}"],
                                onClick = { onNewsClick(article) }
                            )
                        }
                    }
                }
            }
        }

        // 6. Important Updates
        if (updateNews.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = i18nString(R.string.home_section_updates),
                        accentColor = PulseRed,
                        actionLabel = i18nString(R.string.action_see_more),
                        onActionClick = { onOpenNewsCategory(NewsCategory.UPDATES) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(updateNews, key = { "upd_${it.id}" }) { article ->
                            CompactNewsCarouselCard(
                                article = article,
                                translation = translationsMap["NEWS:${article.id}"],
                                onClick = { onNewsClick(article) }
                            )
                        }
                    }
                }
            }
        }

        // 7. Popular Games
        val popularList = if (popularGames.isNotEmpty()) popularGames.take(10) else permanentFreeHighlights
        if (popularList.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = i18nString(R.string.home_section_popular),
                        accentColor = EmeraldFree,
                        actionLabel = i18nString(R.string.action_see_more),
                        onActionClick = { onOpenFreeFilter(FreeGameFilter.PERMANENT) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(popularList, key = { "pop_${it.id}" }) { offer ->
                            CompactGameOfferCard(
                                offer = offer,
                                translation = translationsMap["GAME:${offer.id}"],
                                onClick = { onOfferClick(offer) }
                            )
                        }
                    }
                }
            }
        }

        // 8. Personalized Recommendations
        if (recommendedOffers.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = i18nString(R.string.home_section_recommended),
                        accentColor = NeonPurple,
                        actionLabel = i18nString(R.string.action_central),
                        onActionClick = { onOpenFreeFilter(FreeGameFilter.ALL) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recommendedOffers, key = { "rec_${it.id}" }) { offer ->
                            CompactGameOfferCard(
                                offer = offer,
                                translation = translationsMap["GAME:${offer.id}"],
                                onClick = { onOfferClick(offer) }
                            )
                        }
                    }
                }
            }
        }

        // Resident Evil Spotlight Shortcut Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, PulseRed.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .clickable { onOpenNewsCategory(NewsCategory.RESIDENT_EVIL) }
                    .testTag("home_re_spotlight"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianCard
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(PulseRed.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LivePulseDot(color = PulseRed)
                            Text(
                                text = i18nString(R.string.home_re_tag),
                                style = MaterialTheme.typography.labelSmall,
                                color = PulseRed,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = i18nString(R.string.home_re_desc),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = i18nString(R.string.home_re_open),
                        style = MaterialTheme.typography.labelLarge,
                        color = PulseRed,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickHighlightTile(
    label: String,
    count: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.copy(alpha = 0.08f))
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

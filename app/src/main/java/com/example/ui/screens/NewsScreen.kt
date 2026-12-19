package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.NewsEntity
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.NewsCategory
import com.example.data.model.SyncState
import com.example.i18n.i18nString
import com.example.ui.components.EmptyDataState
import com.example.ui.components.HeroNewsCard
import com.example.ui.components.LoadingFeedSkeleton
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.OfflineBanner
import com.example.ui.components.categoryAccentColor
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard

@Composable
fun NewsScreen(
    selectedCategory: NewsCategory,
    articles: List<NewsEntity>,
    favoriteNewsIds: Set<String>,
    translationsMap: Map<String, TranslatedContentEntity>,
    syncState: SyncState,
    onSelectCategory: (NewsCategory) -> Unit,
    onRetryRefresh: () -> Unit,
    onNewsClick: (NewsEntity) -> Unit,
    onToggleSaveNews: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("news_category_chips")
        ) {
            items(NewsCategory.entries) { category ->
                val selected = selectedCategory == category
                val accent = categoryAccentColor(category.key)
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(
                            text = i18nString(category.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ObsidianCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = accent.copy(alpha = 0.24f),
                        selectedLabelColor = accent
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = ObsidianBorder,
                        selectedBorderColor = accent
                    ),
                    modifier = Modifier.testTag("news_chip_${category.key.lowercase()}")
                )
            }
        }

        if (syncState is SyncState.Error && articles.isNotEmpty()) {
            OfflineBanner(
                message = i18nString(R.string.offline_banner_news),
                onRetry = onRetryRefresh
            )
        }

        when {
            articles.isEmpty() && syncState is SyncState.Refreshing -> {
                LoadingFeedSkeleton()
            }
            articles.isEmpty() -> {
                EmptyDataState(
                    title = if (selectedCategory == NewsCategory.ALL) {
                        i18nString(R.string.news_empty_all)
                    } else {
                        i18nString(R.string.news_empty_category, i18nString(selectedCategory.labelRes))
                    },
                    description = i18nString(R.string.news_empty_desc),
                    buttonLabel = i18nString(R.string.news_empty_btn),
                    onButtonClick = onRetryRefresh
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("news_articles_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val lead = articles.first()
                    item(key = "lead_${lead.id}") {
                        HeroNewsCard(
                            article = lead,
                            isSaved = lead.id in favoriteNewsIds,
                            translation = translationsMap["NEWS:${lead.id}"],
                            onClick = { onNewsClick(lead) },
                            onToggleSave = { onToggleSaveNews(lead.id) }
                        )
                    }
                    items(articles.drop(1), key = { it.id }) { article ->
                        NewsArticleCard(
                            article = article,
                            isSaved = article.id in favoriteNewsIds,
                            translation = translationsMap["NEWS:${article.id}"],
                            onClick = { onNewsClick(article) },
                            onToggleSave = { onToggleSaveNews(article.id) }
                        )
                    }
                }
            }
        }
    }
}

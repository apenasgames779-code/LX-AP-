package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GameOfferEntity
import com.example.data.local.NewsEntity
import com.example.data.local.TranslatedContentEntity
import com.example.i18n.i18nString
import com.example.ui.components.EmptyDataState
import com.example.ui.components.GameOfferCard
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    newsResults: List<NewsEntity>,
    offerResults: List<GameOfferEntity>,
    favoriteNewsIds: Set<String>,
    favoriteGameIds: Set<String>,
    translationsMap: Map<String, TranslatedContentEntity>,
    onQueryChange: (String) -> Unit,
    onNewsClick: (NewsEntity) -> Unit,
    onToggleSaveNews: (String) -> Unit,
    onOfferClick: (GameOfferEntity) -> Unit,
    onToggleFavoriteGame: (String) -> Unit,
    onOpenOfficial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickSuggestions = listOf(
        "Steam", "Epic Games Store", "GOG", "PlayStation", "Xbox",
        "Nintendo", "Android", "Resident Evil", "PC", "RPG", "Action", "Indie", "FREE"
    )

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = i18nString(R.string.search_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = i18nString(R.string.nav_search),
                    tint = NeonPurple
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = i18nString(R.string.action_clear_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ObsidianCard,
                unfocusedContainerColor = ObsidianCard,
                focusedBorderColor = NeonPurple,
                unfocusedBorderColor = ObsidianBorder,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("search_input")
        )

        if (query.isBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = i18nString(R.string.search_suggestions_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickSuggestions.forEach { suggestion ->
                        AssistChip(
                            onClick = { onQueryChange(suggestion) },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelLarge) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = ObsidianCard,
                                labelColor = CyberBlue
                            ),
                            border = AssistChipDefaults.assistChipBorder(
                                enabled = true,
                                borderColor = ObsidianBorder
                            ),
                            modifier = Modifier.testTag("search_suggestion_${suggestion.lowercase().replace(" ", "_")}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = i18nString(R.string.search_helper_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (newsResults.isEmpty() && offerResults.isEmpty()) {
            EmptyDataState(
                title = i18nString(R.string.search_empty_title, query),
                description = i18nString(R.string.search_empty_desc)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("search_results_list"),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (offerResults.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = i18nString(R.string.search_section_games, offerResults.size),
                            accentColor = EmeraldFree
                        )
                    }
                    items(offerResults, key = { "sr_off_${it.id}" }) { offer ->
                        GameOfferCard(
                            offer = offer,
                            isFavorite = offer.id in favoriteGameIds,
                            translation = translationsMap["GAME:${offer.id}"],
                            onClick = { onOfferClick(offer) },
                            onToggleFavorite = { onToggleFavoriteGame(offer.id) },
                            onOpenOfficial = { onOpenOfficial(offer.officialUrl) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                if (newsResults.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = i18nString(R.string.search_section_news, newsResults.size),
                            accentColor = NeonPurple
                        )
                    }
                    items(newsResults, key = { "sr_news_${it.id}" }) { article ->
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
            }
        }
    }
}

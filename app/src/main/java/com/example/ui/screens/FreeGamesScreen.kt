package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GameOfferEntity
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.FreeGameFilter
import com.example.data.model.OfferType
import com.example.data.model.SyncState
import com.example.i18n.i18nString
import com.example.ui.components.EmptyDataState
import com.example.ui.components.GameOfferCard
import com.example.ui.components.LoadingFeedSkeleton
import com.example.ui.components.OfflineBanner
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.AmberExpiringContainer
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.EmeraldFreeContainer
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard

@Composable
fun FreeGamesScreen(
    selectedFilter: FreeGameFilter,
    allOffers: List<GameOfferEntity>,
    filteredOffers: List<GameOfferEntity>,
    favoriteGameIds: Set<String>,
    translationsMap: Map<String, TranslatedContentEntity>,
    syncState: SyncState,
    onSelectFilter: (FreeGameFilter) -> Unit,
    onRetryRefresh: () -> Unit,
    onOfferClick: (GameOfferEntity) -> Unit,
    onToggleFavoriteGame: (String) -> Unit,
    onOpenOfficial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val limitedCount = allOffers.count { it.offerType == OfferType.LIMITED_TIME.key }
    val permanentCount = allOffers.count { it.offerType == OfferType.PERMANENT_FREE.key }

    Column(modifier = modifier.fillMaxSize()) {
        // Clear Legend Banner: Limited Time vs Permanent Free
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LegendPill(
                title = i18nString(R.string.badge_limited_time),
                subtitle = i18nString(R.string.free_legend_limited_sub, limitedCount),
                bg = AmberExpiringContainer,
                accent = AmberExpiring,
                modifier = Modifier.weight(1f)
            )
            LegendPill(
                title = i18nString(R.string.badge_permanent_free),
                subtitle = i18nString(R.string.free_legend_permanent_sub, permanentCount),
                bg = EmeraldFreeContainer,
                accent = EmeraldFree,
                modifier = Modifier.weight(1f)
            )
        }

        // Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("free_games_filter_chips")
        ) {
            items(FreeGameFilter.entries) { filter ->
                val selected = selectedFilter == filter
                val accent = when (filter) {
                    FreeGameFilter.LIMITED -> AmberExpiring
                    FreeGameFilter.PERMANENT -> EmeraldFree
                    FreeGameFilter.DEALS -> CyberBlue
                    else -> NeonPurple
                }
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(filter) },
                    label = {
                        Text(
                            text = i18nString(filter.labelRes),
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
                    modifier = Modifier.testTag("free_filter_${filter.name.lowercase()}")
                )
            }
        }

        if (syncState is SyncState.Error && filteredOffers.isNotEmpty()) {
            OfflineBanner(
                message = i18nString(R.string.offline_banner_free),
                onRetry = onRetryRefresh
            )
        }

        when {
            filteredOffers.isEmpty() && syncState is SyncState.Refreshing -> {
                LoadingFeedSkeleton()
            }
            filteredOffers.isEmpty() -> {
                EmptyDataState(
                    title = i18nString(R.string.free_empty_title),
                    description = i18nString(R.string.free_empty_desc),
                    buttonLabel = i18nString(R.string.free_empty_btn),
                    onButtonClick = onRetryRefresh
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("free_games_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredOffers, key = { it.id }) { offer ->
                        GameOfferCard(
                            offer = offer,
                            isFavorite = offer.id in favoriteGameIds,
                            translation = translationsMap["GAME:${offer.id}"],
                            onClick = { onOfferClick(offer) },
                            onToggleFavorite = { onToggleFavoriteGame(offer.id) },
                            onOpenOfficial = { onOpenOfficial(offer.officialUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendPill(
    title: String,
    subtitle: String,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

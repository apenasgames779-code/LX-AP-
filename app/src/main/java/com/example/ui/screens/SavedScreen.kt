package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CustomListEntity
import com.example.data.local.CustomListItemEntity
import com.example.data.local.GameOfferEntity
import com.example.data.local.NewsEntity
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.SavedSubTab
import com.example.i18n.i18nString
import com.example.ui.components.EmptyDataState
import com.example.ui.components.GameOfferCard
import com.example.ui.components.NewsArticleCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.PulseRed

@Composable
fun SavedScreen(
    subTab: SavedSubTab,
    favoriteNews: List<NewsEntity>,
    favoriteGames: List<GameOfferEntity>,
    favoriteNewsIds: Set<String>,
    favoriteGameIds: Set<String>,
    translationsMap: Map<String, TranslatedContentEntity>,
    customLists: List<CustomListEntity>,
    allListItems: List<CustomListItemEntity>,
    allNews: List<NewsEntity>,
    allOffers: List<GameOfferEntity>,
    selectedListId: Long?,
    onSelectSubTab: (SavedSubTab) -> Unit,
    onOpenList: (Long) -> Unit,
    onCloseList: () -> Unit,
    onCreateListClick: () -> Unit,
    onDeleteList: (Long) -> Unit,
    onRemoveItemFromList: (Long, String, String) -> Unit,
    onNewsClick: (NewsEntity) -> Unit,
    onToggleSaveNews: (String) -> Unit,
    onOfferClick: (GameOfferEntity) -> Unit,
    onToggleFavoriteGame: (String) -> Unit,
    onOpenOfficial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Handle back button when viewing a specific custom list
    if (selectedListId != null) {
        BackHandler { onCloseList() }
        val list = customLists.firstOrNull { it.id == selectedListId }
        if (list != null) {
            CustomListDetailView(
                list = list,
                items = allListItems.filter { it.listId == list.id },
                allNews = allNews,
                allOffers = allOffers,
                favoriteNewsIds = favoriteNewsIds,
                favoriteGameIds = favoriteGameIds,
                translationsMap = translationsMap,
                onBack = onCloseList,
                onDeleteList = { onDeleteList(list.id) },
                onRemoveItem = { itemId, itemType -> onRemoveItemFromList(list.id, itemId, itemType) },
                onNewsClick = onNewsClick,
                onToggleSaveNews = onToggleSaveNews,
                onOfferClick = onOfferClick,
                onToggleFavoriteGame = onToggleFavoriteGame,
                onOpenOfficial = onOpenOfficial,
                modifier = modifier
            )
            return
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = subTab.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = NeonPurple,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(subTab.ordinal),
                    color = NeonPurple
                )
            }
        ) {
            SavedSubTab.entries.forEach { tab ->
                val count = when (tab) {
                    SavedSubTab.NEWS -> favoriteNews.size
                    SavedSubTab.GAMES -> favoriteGames.size
                    SavedSubTab.LISTS -> customLists.size
                }
                Tab(
                    selected = subTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    text = {
                        Text(
                            text = "${i18nString(tab.labelRes)} ($count)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (subTab == tab) NeonPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("saved_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (subTab) {
            SavedSubTab.NEWS -> {
                if (favoriteNews.isEmpty()) {
                    EmptyDataState(
                        title = i18nString(R.string.saved_empty_news_title),
                        description = i18nString(R.string.saved_empty_news_desc),
                        imageRes = R.drawable.img_empty_saved
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(favoriteNews, key = { it.id }) { article ->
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
            SavedSubTab.GAMES -> {
                if (favoriteGames.isEmpty()) {
                    EmptyDataState(
                        title = i18nString(R.string.saved_empty_games_title),
                        description = i18nString(R.string.saved_empty_games_desc),
                        imageRes = R.drawable.img_empty_saved
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(favoriteGames, key = { it.id }) { offer ->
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
            SavedSubTab.LISTS -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = onCreateListClick,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("create_list_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = i18nString(R.string.action_create_new_personal_list),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (customLists.isEmpty()) {
                        EmptyDataState(
                            title = i18nString(R.string.saved_empty_lists_title),
                            description = i18nString(R.string.saved_empty_lists_desc),
                            imageRes = R.drawable.img_empty_saved
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(customLists, key = { it.id }) { list ->
                                val itemCount = allListItems.count { it.listId == list.id }
                                val accent = listAccentColor(list.accentColorKey)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                        .clickable { onOpenList(list.id) }
                                        .testTag("custom_list_card_${list.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = ObsidianCard
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = list.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (list.description.isNotBlank()) {
                                                Text(
                                                    text = list.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = i18nString(R.string.saved_list_items_count, itemCount),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                maxLines = 1
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteList(list.id) },
                                            modifier = Modifier.testTag("delete_list_button_${list.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "${i18nString(R.string.action_delete_list)} ${list.name}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomListDetailView(
    list: CustomListEntity,
    items: List<CustomListItemEntity>,
    allNews: List<NewsEntity>,
    allOffers: List<GameOfferEntity>,
    favoriteNewsIds: Set<String>,
    favoriteGameIds: Set<String>,
    translationsMap: Map<String, TranslatedContentEntity>,
    onBack: () -> Unit,
    onDeleteList: () -> Unit,
    onRemoveItem: (String, String) -> Unit,
    onNewsClick: (NewsEntity) -> Unit,
    onToggleSaveNews: (String) -> Unit,
    onOfferClick: (GameOfferEntity) -> Unit,
    onToggleFavoriteGame: (String) -> Unit,
    onOpenOfficial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = listAccentColor(list.accentColorKey)
    val newsInList = items.filter { it.itemType == "NEWS" }
        .mapNotNull { entry -> allNews.firstOrNull { it.id == entry.itemId } }
    val gamesInList = items.filter { it.itemType == "GAME" }
        .mapNotNull { entry -> allOffers.firstOrNull { it.id == entry.itemId } }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = i18nString(R.string.action_back)
                    )
                }
                Column {
                    Text(
                        text = list.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = i18nString(R.string.saved_list_detail_count, newsInList.size + gamesInList.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
            IconButton(onClick = onDeleteList) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = i18nString(R.string.action_delete_list),
                    tint = PulseRed
                )
            }
        }

        if (newsInList.isEmpty() && gamesInList.isEmpty()) {
            EmptyDataState(
                title = i18nString(R.string.saved_list_empty_title),
                description = i18nString(R.string.saved_list_empty_desc),
                imageRes = R.drawable.img_empty_saved
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (gamesInList.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "${i18nString(R.string.saved_tab_games)} (${gamesInList.size})",
                            accentColor = EmeraldFree
                        )
                    }
                    items(gamesInList, key = { "list_g_${it.id}" }) { offer ->
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            GameOfferCard(
                                offer = offer,
                                isFavorite = offer.id in favoriteGameIds,
                                translation = translationsMap["GAME:${offer.id}"],
                                onClick = { onOfferClick(offer) },
                                onToggleFavorite = { onToggleFavoriteGame(offer.id) },
                                onOpenOfficial = { onOpenOfficial(offer.officialUrl) }
                            )
                            Text(
                                text = i18nString(R.string.action_remove_from_list),
                                style = MaterialTheme.typography.labelSmall,
                                color = PulseRed,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .clickable { onRemoveItem(offer.id, "GAME") }
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
                if (newsInList.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "${i18nString(R.string.saved_tab_news)} (${newsInList.size})",
                            accentColor = NeonPurple
                        )
                    }
                    items(newsInList, key = { "list_n_${it.id}" }) { article ->
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            NewsArticleCard(
                                article = article,
                                isSaved = article.id in favoriteNewsIds,
                                translation = translationsMap["NEWS:${article.id}"],
                                onClick = { onNewsClick(article) },
                                onToggleSave = { onToggleSaveNews(article.id) }
                            )
                            Text(
                                text = i18nString(R.string.action_remove_from_list),
                                style = MaterialTheme.typography.labelSmall,
                                color = PulseRed,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .clickable { onRemoveItem(article.id, "NEWS") }
                                    .padding(horizontal = 8.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun listAccentColor(key: String): Color = when (key) {
    "BLUE" -> CyberBlue
    "RED" -> PulseRed
    "EMERALD" -> EmeraldFree
    else -> NeonPurple
}

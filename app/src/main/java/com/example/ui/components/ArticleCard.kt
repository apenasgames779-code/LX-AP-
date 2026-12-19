package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.local.NewsEntity
import com.example.data.local.TranslatedContentEntity
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalLocalizedContext
import com.example.i18n.i18nString
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.PulseRed
import com.example.util.DateUtils

@Composable
fun HeroNewsCard(
    article: NewsEntity,
    isSaved: Boolean,
    translation: TranslatedContentEntity? = null,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val displayTitle = translation?.translatedTitle ?: article.title

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("hero_news_card"),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SafeAsyncImage(
                url = article.imageUrl,
                contentDescription = displayTitle,
                useHeroFallback = true,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.25f),
                                ObsidianBg.copy(alpha = 0.65f),
                                ObsidianBg.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    CategoryBadge(categoryKey = article.category)
                    if (DateUtils.isRecent(article.publishedAt)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(PulseRed.copy(alpha = 0.24f))
                                .border(1.dp, PulseRed.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = i18nString(R.string.badge_recent).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = PulseRed,
                                maxLines = 1
                            )
                        }
                    }
                    SourceLangBadge(
                        sourceLanguage = article.sourceLanguage,
                        isTranslated = translation != null
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.65f))
                ) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("hero_save_button")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = i18nString(if (isSaved) R.string.action_saved else R.string.action_save),
                            tint = if (isSaved) NeonPurple else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = article.sourceName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateUtils.formatPublishedDateTime(ctx, lang, article.publishedAt),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NewsArticleCard(
    article: NewsEntity,
    isSaved: Boolean,
    translation: TranslatedContentEntity? = null,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val displayTitle = translation?.translatedTitle ?: article.title
    val displayDesc = translation?.translatedDescription ?: article.description

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ObsidianBorder.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("news_article_card"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            SafeAsyncImage(
                url = article.imageUrl,
                contentDescription = displayTitle,
                modifier = Modifier
                    .size(94.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        CategoryBadge(categoryKey = article.category)
                        SourceLangBadge(
                            sourceLanguage = article.sourceLanguage,
                            isTranslated = translation != null
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = DateUtils.formatPublishedDateTime(ctx, lang, article.publishedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = displayDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = listOfNotNull(
                            article.sourceName.takeIf { it.isNotBlank() },
                            article.platformTags.split(",").firstOrNull()?.trim()?.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("news_save_button")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = i18nString(if (isSaved) R.string.action_saved else R.string.action_save),
                            tint = if (isSaved) NeonPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactNewsCarouselCard(
    article: NewsEntity,
    translation: TranslatedContentEntity? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val displayTitle = translation?.translatedTitle ?: article.title

    Surface(
        modifier = modifier
            .width(248.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ObsidianBorder.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("compact_news_card"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                SafeAsyncImage(
                    url = article.imageUrl,
                    contentDescription = displayTitle,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianCard.copy(alpha = 0.8f)))
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CategoryBadge(categoryKey = article.category)
                    SourceLangBadge(
                        sourceLanguage = article.sourceLanguage,
                        isTranslated = translation != null
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = article.sourceName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = DateUtils.formatRelativeDate(ctx, lang, article.publishedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

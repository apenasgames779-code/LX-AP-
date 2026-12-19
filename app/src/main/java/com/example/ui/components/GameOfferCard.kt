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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GameOfferEntity
import com.example.data.local.TranslatedContentEntity
import com.example.data.model.OfferType
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalLocalizedContext
import com.example.i18n.i18nString
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.PulseRed
import com.example.util.DateUtils

@Composable
fun GameOfferCard(
    offer: GameOfferEntity,
    isFavorite: Boolean,
    translation: TranslatedContentEntity? = null,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenOfficial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val type = OfferType.fromKey(offer.offerType)
    val expiringSoon = type == OfferType.LIMITED_TIME && DateUtils.isExpiringSoon(offer.endDateMillis)
    var nowMillis by remember(offer.id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(offer.endDateMillis) {
        if (offer.endDateMillis > 0L) {
            while (true) {
                delay(60_000L)
                nowMillis = System.currentTimeMillis()
            }
        }
    }
    val countdownText = if (type == OfferType.LIMITED_TIME) {
        DateUtils.formatCountdown(ctx, offer.endDateMillis, nowMillis)
    } else null
    val displayTitle = translation?.translatedTitle ?: offer.title
    val displayDesc = translation?.translatedDescription ?: when {
        type == OfferType.DEAL && offer.savingsPercent > 0 -> {
            val base = i18nString(R.string.default_offer_deal_desc, offer.savingsPercent)
            if (offer.description.contains("Steam:")) "$base ${offer.description.substringAfter("•").trim()}" else base
        }
        else -> offer.description
    }
    val displayPriceLabel = when (offer.salePriceLabel) {
        "FREE" -> i18nString(R.string.badge_free_label)
        "FREE TO PLAY" -> i18nString(R.string.badge_free_to_play)
        else -> offer.salePriceLabel
    }

    val accentBorder = when (type) {
        OfferType.LIMITED_TIME -> if (expiringSoon) PulseRed.copy(alpha = 0.65f) else AmberExpiring.copy(alpha = 0.45f)
        OfferType.PERMANENT_FREE -> EmeraldFree.copy(alpha = 0.4f)
        OfferType.DEAL -> CyberBlue.copy(alpha = 0.45f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, accentBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("game_offer_card"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                SafeAsyncImage(
                    url = offer.imageUrl,
                    contentDescription = displayTitle,
                    useHeroFallback = true,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.15f),
                                    Color.Transparent,
                                    ObsidianCard.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OfferTypeBadge(
                        offerTypeKey = offer.offerType,
                        savingsPercent = offer.savingsPercent,
                        expiringSoon = expiringSoon
                    )
                    if (translation != null) {
                        SourceLangBadge(sourceLanguage = offer.sourceLanguage, isTranslated = true)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.68f))
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("game_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = i18nString(if (isFavorite) R.string.action_favorited else R.string.action_favorite),
                            tint = if (isFavorite) PulseRed else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianBg.copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (type != OfferType.PERMANENT_FREE && offer.worthLabel.isNotBlank() && offer.worthLabel != "FREE") {
                        Text(
                            text = offer.worthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Text(
                        text = displayPriceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = when (type) {
                            OfferType.LIMITED_TIME -> AmberExpiring
                            OfferType.PERMANENT_FREE -> EmeraldFree
                            OfferType.DEAL -> CyberBlue
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleLarge,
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = offer.platforms,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (type == OfferType.LIMITED_TIME) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (expiringSoon) PulseRed else AmberExpiring,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = buildString {
                                        append(countdownText ?: DateUtils.formatExpiryLabel(ctx, lang, offer.endDateMillis, offer.rawEndDate))
                                        if (offer.sourceName.isNotBlank()) append(" • ${offer.sourceName}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (expiringSoon) PulseRed else AmberExpiring,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (offer.releaseDate.isNotBlank()) {
                                Text(
                                    text = i18nString(R.string.offer_start_date_prefix, offer.releaseDate),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else if (type == OfferType.PERMANENT_FREE) {
                            Text(
                                text = "${offer.genre} • ${offer.sourceName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldFree,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = i18nString(R.string.free_verified_store, offer.sourceName),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = onOpenOfficial,
                        color = when (type) {
                            OfferType.LIMITED_TIME -> AmberExpiring.copy(alpha = 0.2f)
                            OfferType.PERMANENT_FREE -> EmeraldFree.copy(alpha = 0.2f)
                            OfferType.DEAL -> CyberBlue.copy(alpha = 0.2f)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("open_official_offer_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = i18nString(R.string.action_claim_game),
                                style = MaterialTheme.typography.labelMedium,
                                color = when (type) {
                                    OfferType.LIMITED_TIME -> AmberExpiring
                                    OfferType.PERMANENT_FREE -> EmeraldFree
                                    OfferType.DEAL -> CyberBlue
                                },
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = i18nString(R.string.action_claim_offer),
                                tint = when (type) {
                                    OfferType.LIMITED_TIME -> AmberExpiring
                                    OfferType.PERMANENT_FREE -> EmeraldFree
                                    OfferType.DEAL -> CyberBlue
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactGameOfferCard(
    offer: GameOfferEntity,
    translation: TranslatedContentEntity? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val type = OfferType.fromKey(offer.offerType)
    val expiringSoon = type == OfferType.LIMITED_TIME && DateUtils.isExpiringSoon(offer.endDateMillis)
    val displayTitle = translation?.translatedTitle ?: offer.title

    Surface(
        modifier = modifier
            .width(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("compact_game_card"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                SafeAsyncImage(
                    url = offer.imageUrl,
                    contentDescription = displayTitle,
                    useHeroFallback = true,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianCard.copy(alpha = 0.85f)))
                        )
                )
                OfferTypeBadge(
                    offerTypeKey = offer.offerType,
                    savingsPercent = offer.savingsPercent,
                    expiringSoon = expiringSoon,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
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
                Text(
                    text = offer.platforms,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (type) {
                        OfferType.LIMITED_TIME -> DateUtils.formatExpiryLabel(ctx, lang, offer.endDateMillis, offer.rawEndDate)
                        OfferType.PERMANENT_FREE -> offer.genre
                        OfferType.DEAL -> "${offer.salePriceLabel} (${offer.worthLabel})"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (type) {
                        OfferType.LIMITED_TIME -> if (expiringSoon) PulseRed else AmberExpiring
                        OfferType.PERMANENT_FREE -> EmeraldFree
                        OfferType.DEAL -> CyberBlue
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

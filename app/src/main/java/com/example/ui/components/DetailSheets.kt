package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.LinkedAccountsState
import com.example.data.local.CustomListEntity
import com.example.data.local.CustomListItemEntity
import com.example.data.local.GameOfferEntity
import com.example.data.local.LanguagePreferences
import com.example.data.local.NewsEntity
import com.example.data.model.NotificationPreferences
import com.example.data.model.OfferType
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalLocalizedContext
import com.example.i18n.i18nString
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.theme.SupporterGold
import com.example.ui.viewmodel.ItemTranslationState
import com.example.ui.viewmodel.ListPickerTarget
import com.example.util.DateUtils

@Composable
private fun TranslationControlBar(
    sourceLanguage: String,
    translationState: ItemTranslationState,
    showTranslated: Boolean,
    onTranslate: () -> Unit,
    onToggleShowTranslated: () -> Unit
) {
    val appLanguage = LocalAppLanguage.current
    if (AppLanguage.isSameLanguageFamily(sourceLanguage, appLanguage)) return

    val flag = AppLanguage.flagForSourceCode(sourceLanguage)
    val shortSource = AppLanguage.shortLabelForSourceCode(sourceLanguage)
    val isShowingTranslation = translationState is ItemTranslationState.Ready && showTranslated

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = when {
                    isShowingTranslation -> NeonPurple.copy(alpha = 0.65f)
                    translationState is ItemTranslationState.Error -> PulseRed.copy(alpha = 0.55f)
                    else -> CyberBlue.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isShowingTranslation) Icons.Rounded.AutoAwesome else Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = if (isShowingTranslation) NeonPurple else CyberBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isShowingTranslation) {
                            i18nString(R.string.detail_translated_notice, appLanguage.nativeName)
                        } else {
                            "$flag ${i18nString(R.string.badge_original_lang, shortSource)}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isShowingTranslation) NeonPurple else CyberBlue,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                when (translationState) {
                    is ItemTranslationState.Idle -> {
                        Surface(
                            onClick = onTranslate,
                            shape = RoundedCornerShape(10.dp),
                            color = NeonPurple.copy(alpha = 0.22f),
                            modifier = Modifier.testTag("detail_translate_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = NeonPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = i18nString(R.string.detail_translate_btn, appLanguage.code.uppercase()),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonPurple,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    is ItemTranslationState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonPurple
                            )
                            Text(
                                text = i18nString(R.string.detail_translating),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    is ItemTranslationState.Ready -> {
                        Surface(
                            onClick = onToggleShowTranslated,
                            shape = RoundedCornerShape(10.dp),
                            color = if (showTranslated) CyberBlue.copy(alpha = 0.2f) else NeonPurple.copy(alpha = 0.22f),
                            modifier = Modifier.testTag("detail_toggle_translation_button")
                        ) {
                            Text(
                                text = i18nString(
                                    if (showTranslated) R.string.detail_show_original else R.string.detail_show_translated
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showTranslated) CyberBlue else NeonPurple,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                    is ItemTranslationState.Error -> {
                        Surface(
                            onClick = onTranslate,
                            shape = RoundedCornerShape(10.dp),
                            color = PulseRed.copy(alpha = 0.2f),
                            modifier = Modifier.testTag("detail_retry_translation_button")
                        ) {
                            Text(
                                text = i18nString(R.string.action_retry),
                                style = MaterialTheme.typography.labelMedium,
                                color = PulseRed,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            if (translationState is ItemTranslationState.Error) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = PulseRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = translationState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = PulseRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailSheet(
    article: NewsEntity,
    isSaved: Boolean,
    translationState: ItemTranslationState,
    showTranslated: Boolean,
    onTranslate: () -> Unit,
    onToggleShowTranslated: () -> Unit,
    onDismiss: () -> Unit,
    onToggleSave: () -> Unit,
    onAddToList: () -> Unit,
    onOpenOriginal: () -> Unit,
    onShare: (displayTitle: String) -> Unit
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val activeTranslation = (translationState as? ItemTranslationState.Ready)?.entity?.takeIf { showTranslated }
    val displayTitle = activeTranslation?.translatedTitle ?: article.title
    val displayDesc = activeTranslation?.translatedDescription ?: article.description

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SafeAsyncImage(
                url = article.imageUrl,
                contentDescription = displayTitle,
                useHeroFallback = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(categoryKey = article.category)
                    SourceLangBadge(
                        sourceLanguage = article.sourceLanguage,
                        isTranslated = activeTranslation != null
                    )
                }
                Text(
                    text = DateUtils.formatRelativeDate(ctx, lang, article.publishedAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TranslationControlBar(
                sourceLanguage = article.sourceLanguage,
                translationState = translationState,
                showTranslated = showTranslated,
                onTranslate = onTranslate,
                onToggleShowTranslated = onToggleShowTranslated
            )

            Text(
                text = displayTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = i18nString(R.string.detail_source_label),
                    tint = CyberBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = i18nString(R.string.detail_official_source, article.sourceName),
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberBlue
                )
            }
            if (article.platformTags.isNotBlank()) {
                Text(
                    text = i18nString(R.string.detail_platforms_prefix, article.platformTags.replace(",", " • ")),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = displayDesc,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleSave,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_save_news_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isSaved) NeonPurple else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = i18nString(if (isSaved) R.string.action_saved else R.string.action_save),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onAddToList,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_add_news_list_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = i18nString(R.string.action_add_to_list),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { onShare(displayTitle) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sheet_share_news_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = i18nString(R.string.action_share),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Button(
                onClick = onOpenOriginal,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_open_original_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = i18nString(R.string.action_open_original),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferDetailSheet(
    offer: GameOfferEntity,
    isFavorite: Boolean,
    translationState: ItemTranslationState,
    showTranslated: Boolean,
    onTranslate: () -> Unit,
    onToggleShowTranslated: () -> Unit,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToList: () -> Unit,
    onOpenOfficial: () -> Unit,
    onShare: (displayTitle: String) -> Unit
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    val type = OfferType.fromKey(offer.offerType)
    val expiringSoon = type == OfferType.LIMITED_TIME && DateUtils.isExpiringSoon(offer.endDateMillis)
    val activeTranslation = (translationState as? ItemTranslationState.Ready)?.entity?.takeIf { showTranslated }
    val displayTitle = activeTranslation?.translatedTitle ?: offer.title
    val displayDesc = activeTranslation?.translatedDescription ?: when {
        type == OfferType.DEAL && offer.savingsPercent > 0 -> {
            val base = i18nString(R.string.default_offer_deal_desc, offer.savingsPercent)
            if (offer.description.contains("Steam:")) "$base ${offer.description.substringAfter("•").trim()}" else base
        }
        else -> offer.description
    }
    val displayInstructions = activeTranslation?.translatedInstructions?.takeIf { it.isNotBlank() } ?: offer.instructions
    val displayPriceLabel = when (offer.salePriceLabel) {
        "FREE" -> i18nString(R.string.badge_free_label)
        "FREE TO PLAY" -> i18nString(R.string.badge_free_to_play)
        else -> offer.salePriceLabel
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SafeAsyncImage(
                url = offer.imageUrl,
                contentDescription = displayTitle,
                useHeroFallback = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OfferTypeBadge(
                        offerTypeKey = offer.offerType,
                        savingsPercent = offer.savingsPercent,
                        expiringSoon = expiringSoon
                    )
                    if (activeTranslation != null) {
                        SourceLangBadge(sourceLanguage = offer.sourceLanguage, isTranslated = true)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (type != OfferType.PERMANENT_FREE && offer.worthLabel.isNotBlank() && offer.worthLabel != "FREE") {
                        Text(
                            text = offer.worthLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Text(
                        text = displayPriceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = when (type) {
                            OfferType.LIMITED_TIME -> AmberExpiring
                            OfferType.PERMANENT_FREE -> EmeraldFree
                            OfferType.DEAL -> CyberBlue
                        }
                    )
                }
            }

            TranslationControlBar(
                sourceLanguage = offer.sourceLanguage,
                translationState = translationState,
                showTranslated = showTranslated,
                onTranslate = onTranslate,
                onToggleShowTranslated = onToggleShowTranslated
            )

            Text(
                text = displayTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            // Info grid
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InfoMetaRow(i18nString(R.string.detail_platform_label), offer.platforms)
                    InfoMetaRow(
                        i18nString(R.string.detail_period_label),
                        when (type) {
                            OfferType.LIMITED_TIME -> DateUtils.formatExpiryLabel(ctx, lang, offer.endDateMillis, offer.rawEndDate)
                            OfferType.PERMANENT_FREE -> i18nString(R.string.detail_period_permanent)
                            OfferType.DEAL -> offer.rawEndDate.ifBlank { i18nString(R.string.detail_period_unknown) }
                        }
                    )
                    InfoMetaRow(i18nString(R.string.detail_genre_label), offer.genre)
                    if (offer.developer.isNotBlank()) InfoMetaRow(i18nString(R.string.detail_studio_label), offer.developer)
                    InfoMetaRow(i18nString(R.string.detail_source_label), offer.sourceName)
                }
            }
            Text(
                text = displayDesc,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f)
            )
            if (displayInstructions.isNotBlank()) {
                Text(
                    text = i18nString(R.string.detail_how_to_claim),
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberBlue
                )
                Text(
                    text = displayInstructions,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleFavorite,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_favorite_game_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) PulseRed else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = i18nString(if (isFavorite) R.string.action_favorited else R.string.action_favorite),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onAddToList,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sheet_add_game_list_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = i18nString(R.string.action_add_to_list),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { onShare(displayTitle) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sheet_share_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = i18nString(R.string.action_share),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Button(
                onClick = onOpenOfficial,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (type) {
                        OfferType.LIMITED_TIME -> AmberExpiring
                        OfferType.PERMANENT_FREE -> EmeraldFree
                        OfferType.DEAL -> CyberBlue
                    },
                    contentColor = ObsidianSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sheet_claim_offer_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = i18nString(R.string.action_claim_game),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun InfoMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
fun ListPickerDialog(
    target: ListPickerTarget,
    lists: List<CustomListEntity>,
    allListItems: List<CustomListItemEntity>,
    onToggleItemInList: (Long) -> Unit,
    onCreateNewList: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                text = i18nString(R.string.action_add_to_list_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = target.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (lists.isEmpty()) {
                    Text(
                        text = i18nString(R.string.list_picker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    lists.forEach { list ->
                        val isInList = allListItems.any {
                            it.listId == list.id && it.itemId == target.itemId && it.itemType == target.itemType
                        }
                        Surface(
                            onClick = { onToggleItemInList(list.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isInList) NeonPurple.copy(alpha = 0.2f) else ObsidianCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (isInList) NeonPurple else ObsidianBorder,
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = list.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isInList) Icons.Rounded.PlaylistAddCheck else Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    contentDescription = null,
                                    tint = if (isInList) NeonPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(i18nString(R.string.action_done), color = NeonPurple)
            }
        },
        dismissButton = {
            TextButton(onClick = onCreateNewList) {
                Text(i18nString(R.string.action_create_list), color = CyberBlue)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateListDialog(
    onCreate: (name: String, description: String, accentKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedAccent by remember { mutableStateOf("PURPLE") }
    val accents = listOf(
        "PURPLE" to NeonPurple,
        "BLUE" to CyberBlue,
        "RED" to PulseRed,
        "EMERALD" to EmeraldFree
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(text = i18nString(R.string.action_create_personal_list), style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(i18nString(R.string.list_name_label)) },
                    placeholder = { Text(i18nString(R.string.list_name_placeholder)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_list_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(100) },
                    label = { Text(i18nString(R.string.list_desc_label)) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = i18nString(R.string.list_color_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    accents.forEach { (key, color) ->
                        val selected = selectedAccent == key
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = if (selected) 0.9f else 0.4f))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else color,
                                    shape = CircleShape
                                )
                                .clickable { selectedAccent = key },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = key,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, description, selectedAccent) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier.testTag("confirm_create_list_button")
            ) {
                Text(i18nString(R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(i18nString(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotificationSettingsSheet(
    prefs: NotificationPreferences,
    languagePrefs: LanguagePreferences,
    accountsState: LinkedAccountsState,
    hasPermission: Boolean,
    onToggleNewNews: (Boolean) -> Unit,
    onToggleFreeGames: (Boolean) -> Unit,
    onToggleExpiringOffers: (Boolean) -> Unit,
    onToggleImportantUpdates: (Boolean) -> Unit,
    onToggleWishlistDeals: (Boolean) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onTogglePlatform: (String) -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenSupport: () -> Unit,
    onTriggerTest: () -> Unit,
    onDismiss: () -> Unit
) {
    val ctx = LocalLocalizedContext.current
    val lang = LocalAppLanguage.current
    var grantedState by remember(hasPermission) { mutableStateOf(hasPermission) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        grantedState = granted
        if (granted) onTriggerTest()
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(26.dp)
                )
                Column {
                    Text(
                        text = i18nString(R.string.notif_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = i18nString(R.string.last_updated_prefix, DateUtils.formatLastUpdated(ctx, lang, prefs.lastSyncTimestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberBlue
                    )
                }
            }

            // Shortcut row to Language Settings
            Surface(
                onClick = onOpenLanguage,
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyberBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .testTag("settings_open_language_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CyberBlue.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = i18nString(R.string.action_language),
                            tint = CyberBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = i18nString(R.string.lang_settings_row_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${languagePrefs.resolvedLanguage.flagEmoji} ${languagePrefs.resolvedLanguage.nativeName} • ${i18nString(R.string.lang_settings_row_sub)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = CyberBlue
                    )
                }
            }

            // Shortcut row to Connected Accounts & Privacy
            val connectedCount = listOfNotNull(accountsState.googleAccount, accountsState.steamAccount).size
            val accountsAccent = if (connectedCount > 0) EmeraldFree else NeonPurple
            Surface(
                onClick = onOpenAccounts,
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accountsAccent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .testTag("settings_open_accounts_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accountsAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = i18nString(R.string.action_accounts),
                            tint = accountsAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = i18nString(R.string.accounts_settings_row_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${i18nString(R.string.accounts_connected_count, connectedCount)} • ${i18nString(R.string.accounts_settings_row_sub)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accountsAccent
                    )
                }
            }

            // Shortcut row to APOIE O GAMER NEWS (LivePix)
            Surface(
                onClick = onOpenSupport,
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SupporterGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .testTag("settings_open_support_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SupporterGold.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolunteerActivism,
                            contentDescription = i18nString(R.string.support_settings_row_title),
                            tint = SupporterGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = i18nString(R.string.support_settings_row_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = i18nString(R.string.support_settings_row_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = SupporterGold
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !grantedState) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PulseRed.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PulseRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = i18nString(R.string.notif_permission_prompt),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            colors = ButtonDefaults.buttonColors(containerColor = PulseRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(i18nString(R.string.action_activate))
                        }
                    }
                }
            }

            ToggleRow(
                title = i18nString(R.string.notif_new_news_title),
                subtitle = i18nString(R.string.notif_new_news_sub),
                checked = prefs.notifyNewNews,
                onCheckedChange = onToggleNewNews
            )
            ToggleRow(
                title = i18nString(R.string.notif_free_title),
                subtitle = i18nString(R.string.notif_free_sub),
                checked = prefs.notifyFreeGames,
                onCheckedChange = onToggleFreeGames
            )
            ToggleRow(
                title = i18nString(R.string.notif_expiring_title),
                subtitle = i18nString(R.string.notif_expiring_sub),
                checked = prefs.notifyExpiringOffers,
                onCheckedChange = onToggleExpiringOffers
            )
            ToggleRow(
                title = i18nString(R.string.notif_updates_title),
                subtitle = i18nString(R.string.notif_updates_sub),
                checked = prefs.notifyImportantUpdates,
                onCheckedChange = onToggleImportantUpdates
            )
            ToggleRow(
                title = i18nString(R.string.notif_wishlist_title),
                subtitle = i18nString(R.string.notif_wishlist_sub),
                checked = prefs.notifyWishlistDeals,
                onCheckedChange = onToggleWishlistDeals
            )

            HorizontalDivider(color = ObsidianBorder)

            Text(
                text = i18nString(R.string.notif_interval_label),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 6, 12, 24).forEach { hours ->
                    FilterChip(
                        selected = prefs.syncIntervalHours == hours,
                        onClick = { onSelectInterval(hours) },
                        label = { Text(i18nString(R.string.notif_interval_hours, hours)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                            selectedLabelColor = NeonPurple
                        )
                    )
                }
            }

            Text(
                text = i18nString(R.string.notif_platforms_label),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("PC", "PlayStation", "Xbox", "Nintendo", "Android").forEach { plat ->
                    val selected = prefs.preferredPlatforms.contains(plat)
                    FilterChip(
                        selected = selected,
                        onClick = { onTogglePlatform(plat) },
                        label = { Text(plat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberBlue.copy(alpha = 0.22f),
                            selectedLabelColor = CyberBlue
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !grantedState) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onTriggerTest()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("test_notification_button")
            ) {
                Text(
                    text = i18nString(R.string.notif_test_btn),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = i18nString(R.string.notif_sources_footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NeonPurple
            )
        )
    }
}

package com.example.ui.screens.community

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.community.CommunityModeration
import com.example.community.ModerationSeverity
import com.example.community.RoomDirectoryEntry
import com.example.community.RoomRole
import com.example.i18n.i18nString
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.theme.SupporterGold

@Composable
fun CommunityRoomScreen(
    room: RoomDirectoryEntry,
    isFavorite: Boolean,
    isMuted: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMuted: () -> Unit,
    onBackendRequiredNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var messageDraft by remember { mutableStateOf("") }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showOriginalNotice by remember { mutableStateOf(false) }
    val moderation = remember(messageDraft) { CommunityModeration.inspect(messageDraft) }
    val accent = Color(room.accentHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Room Top Bar
            Surface(color = ObsidianSurface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("community_room_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = i18nString(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = room.flagOrBadge, fontSize = 18.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = room.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (room.isPrivate) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = i18nString(R.string.community_room_type_private),
                                    tint = SupporterGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = "${i18nString(room.type.labelRes)} • ${i18nString(R.string.community_online_count, 0)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("community_room_fav_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                            contentDescription = i18nString(R.string.community_action_favorite_room),
                            tint = if (isFavorite) SupporterGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleMuted,
                        modifier = Modifier.testTag("community_room_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Rounded.NotificationsOff else Icons.Outlined.Notifications,
                            contentDescription = i18nString(R.string.community_action_mute_room),
                            tint = if (isMuted) AmberExpiring else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { showInfoSheet = true },
                        modifier = Modifier.testTag("community_room_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = i18nString(R.string.community_action_room_info),
                            tint = CyberBlue
                        )
                    }
                }
            }

            // Pinned Room Rules Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianElevated)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = room.rules.ifBlank { i18nString(R.string.community_pinned_default_rule) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showOriginalNotice = !showOriginalNotice },
                    modifier = Modifier.testTag("community_room_translate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = i18nString(R.string.community_action_translate_toggle),
                        tint = CyberBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showOriginalNotice) {
                Text(
                    text = i18nString(R.string.community_translate_backend_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberBlue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberBlue.copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Honest empty real-time chat stream (ZERO fake messages / ZERO simulated users)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ObsidianCard)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NeonPurple.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = i18nString(R.string.community_room_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = i18nString(R.string.community_room_empty_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(AmberExpiring.copy(alpha = 0.14f))
                                .border(1.dp, AmberExpiring.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = AmberExpiring,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = i18nString(R.string.community_backend_offline_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberExpiring
                            )
                        }
                    }
                }
            }

            // Live anti-spam / anti-scam / PII validation bar
            val ctx = com.example.i18n.LocalLocalizedContext.current
            AnimatedVisibility(visible = messageDraft.isNotBlank() && moderation.severity != ModerationSeverity.ALLOWED) {
                val warnColor = if (moderation.severity == ModerationSeverity.BLOCKED) PulseRed else AmberExpiring
                val warnIcon = if (moderation.severity == ModerationSeverity.BLOCKED) Icons.Rounded.GppBad else Icons.Rounded.Warning
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(warnColor.copy(alpha = 0.12f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(warnIcon, contentDescription = null, tint = warnColor, modifier = Modifier.size(16.dp))
                    Text(
                        text = moderation.reasonResList.joinToString(" • ") { ctx.getString(it) },
                        style = MaterialTheme.typography.labelSmall,
                        color = warnColor,
                        maxLines = 2
                    )
                }
            }

            // Composer (honestly validates locally; never fakes sending when backend is offline)
            Surface(color = ObsidianSurface, tonalElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = { if (it.length <= CommunityModeration.MAX_MESSAGE_LENGTH + 20) messageDraft = it },
                        placeholder = {
                            Text(
                                text = i18nString(R.string.community_composer_hint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianElevated
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("community_message_input")
                    )
                    IconButton(
                        onClick = { onBackendRequiredNotice() },
                        enabled = moderation.severity != ModerationSeverity.BLOCKED,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (moderation.severity == ModerationSeverity.BLOCKED) ObsidianElevated
                                else NeonPurple.copy(alpha = 0.25f)
                            )
                            .testTag("community_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = i18nString(R.string.community_action_send_requires_backend),
                            tint = if (moderation.severity == ModerationSeverity.BLOCKED) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                NeonPurple
                            }
                        )
                    }
                }
            }
        }
    }

    if (showInfoSheet) {
        RoomInfoSheet(
            room = room,
            onDismiss = { showInfoSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomInfoSheet(
    room: RoomDirectoryEntry,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = room.flagOrBadge, fontSize = 26.sp)
                Column {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${i18nString(room.type.labelRes)} • ${i18nString(R.string.community_online_count, 0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldFree
                    )
                }
            }
            Text(
                text = room.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = i18nString(R.string.community_participants_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = i18nString(R.string.community_participants_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = i18nString(R.string.community_roles_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            RoomRole.entries.forEach { role ->
                RolePermissionRow(role = role)
            }
        }
    }
}

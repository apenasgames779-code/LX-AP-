package com.example.ui.screens.community

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.LinkedAccountsState
import com.example.community.CommunityCatalog
import com.example.community.CommunityModeration
import com.example.community.CommunityPlatform
import com.example.community.LocalInviteDraft
import com.example.community.LocalRoomDraft
import com.example.community.LocalSocialProfile
import com.example.community.ModerationSeverity
import com.example.i18n.AppLanguage
import com.example.i18n.i18nString
import com.example.ui.components.SafeAsyncImage
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.theme.SupporterGold
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateInviteSheet(
    defaultCountryCode: String,
    defaultLanguageCode: String,
    onSaveDraft: (LocalInviteDraft) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var gameName by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf(CommunityPlatform.PC.key) }
    var countryCode by remember { mutableStateOf(defaultCountryCode) }
    var languageCode by remember { mutableStateOf(defaultLanguageCode) }
    var gameMode by remember { mutableStateOf("") }
    var playersNeeded by remember { mutableIntStateOf(2) }
    var scheduledTime by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val modCheck = remember(description, gameName, gameMode) {
        CommunityModeration.inspect(
            "$gameName $gameMode $description",
            maxLength = CommunityModeration.MAX_DESCRIPTION_LENGTH + 120
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = i18nString(R.string.community_cta_invite_to_play),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            DraftHonestyBadge(i18nString(R.string.community_invite_draft_notice))

            OutlinedTextField(
                value = gameName,
                onValueChange = { if (it.length <= 60) gameName = it; errorText = null },
                label = { Text(i18nString(R.string.community_field_game_name)) },
                singleLine = true,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("invite_game_input")
            )

            // Quick game presets
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommunityCatalog.games.take(6).forEach { game ->
                    FilterChip(
                        selected = gameName.equals(game.name, ignoreCase = true),
                        onClick = { gameName = game.name; errorText = null },
                        label = { Text(game.name) },
                        colors = communityChipColors()
                    )
                }
            }

            Text(
                text = i18nString(R.string.community_field_platform),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CommunityPlatform.entries.forEach { p ->
                    FilterChip(
                        selected = platform == p.key,
                        onClick = { platform = p.key },
                        label = { Text(i18nString(p.labelRes)) },
                        colors = communityChipColors()
                    )
                }
            }

            Text(
                text = i18nString(R.string.community_field_country),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommunityCatalog.countries.forEach { c ->
                    FilterChip(
                        selected = countryCode == c.code,
                        onClick = { countryCode = c.code },
                        label = { Text("${c.flagEmoji} ${i18nString(c.nameRes)}") },
                        colors = communityChipColors()
                    )
                }
            }

            Text(
                text = i18nString(R.string.community_field_language),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = languageCode == lang.code,
                        onClick = { languageCode = lang.code },
                        label = { Text("${lang.flagEmoji} ${lang.code.uppercase()}") },
                        colors = communityChipColors()
                    )
                }
            }

            OutlinedTextField(
                value = gameMode,
                onValueChange = { if (it.length <= 48) gameMode = it },
                label = { Text(i18nString(R.string.community_field_game_mode)) },
                singleLine = true,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("invite_mode_input")
            )

            // Players needed stepper
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = i18nString(R.string.community_field_players_needed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (playersNeeded > 1) playersNeeded-- }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-")
                    }
                    Text(
                        text = playersNeeded.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyberBlue,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = { if (playersNeeded < 10) playersNeeded++ }) {
                        Icon(Icons.Rounded.Add, contentDescription = "+")
                    }
                }
            }

            OutlinedTextField(
                value = scheduledTime,
                onValueChange = { if (it.length <= 48) scheduledTime = it },
                label = { Text(i18nString(R.string.community_field_schedule)) },
                singleLine = true,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= CommunityModeration.MAX_DESCRIPTION_LENGTH) description = it },
                label = { Text(i18nString(R.string.community_field_description)) },
                minLines = 2,
                maxLines = 4,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            val modBlocked = modCheck.severity == ModerationSeverity.BLOCKED
            if (modBlocked) {
                val ctx = com.example.i18n.LocalLocalizedContext.current
                Text(
                    text = modCheck.reasonResList.joinToString(" • ") { ctx.getString(it) },
                    style = MaterialTheme.typography.bodySmall,
                    color = PulseRed
                )
            }
            errorText?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = PulseRed)
            }

            val requiredMsg = i18nString(R.string.community_err_game_required)
            Button(
                onClick = {
                    if (gameName.isBlank()) {
                        errorText = requiredMsg
                        return@Button
                    }
                    if (modBlocked) return@Button
                    onSaveDraft(
                        LocalInviteDraft(
                            id = UUID.randomUUID().toString(),
                            gameName = gameName.trim(),
                            platform = platform,
                            countryCode = countryCode,
                            gameMode = gameMode.trim(),
                            playersNeeded = playersNeeded,
                            languageCode = languageCode,
                            scheduledTime = scheduledTime.trim(),
                            description = description.trim(),
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                },
                enabled = !modBlocked,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("invite_save_draft_button")
            ) {
                Text(
                    text = i18nString(R.string.community_action_save_draft),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoomSheet(
    defaultCountryCode: String,
    defaultLanguageCode: String,
    onSaveDraft: (LocalRoomDraft) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var roomName by remember { mutableStateOf("") }
    var badgeEmoji by remember { mutableStateOf("🎮") }
    var description by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf(defaultCountryCode) }
    var languageCode by remember { mutableStateOf(defaultLanguageCode) }
    var gameName by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(false) }
    var maxParticipants by remember { mutableIntStateOf(50) }
    var rules by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val modCheck = remember(roomName, description, rules) {
        CommunityModeration.inspect(
            "$roomName $description $rules",
            maxLength = CommunityModeration.MAX_DESCRIPTION_LENGTH + 150
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = i18nString(R.string.community_cta_create_room),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            DraftHonestyBadge(i18nString(R.string.community_room_draft_notice))

            // Icon selector
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommunityCatalog.badgeChoices.forEach { emoji ->
                    val selected = badgeEmoji == emoji
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (selected) NeonPurple.copy(alpha = 0.25f) else ObsidianCard)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) NeonPurple else ObsidianBorder,
                                shape = CircleShape
                            )
                            .clickable { badgeEmoji = emoji },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }
            }

            OutlinedTextField(
                value = roomName,
                onValueChange = { if (it.length <= CommunityModeration.MAX_ROOM_NAME_LENGTH) roomName = it; errorText = null },
                label = { Text(i18nString(R.string.community_field_room_name)) },
                singleLine = true,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("room_name_input")
            )
            OutlinedTextField(
                value = gameName,
                onValueChange = { if (it.length <= 48) gameName = it },
                label = { Text(i18nString(R.string.community_field_game_optional)) },
                singleLine = true,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= CommunityModeration.MAX_DESCRIPTION_LENGTH) description = it },
                label = { Text(i18nString(R.string.community_field_description)) },
                minLines = 2,
                maxLines = 3,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = SupporterGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = i18nString(R.string.community_field_private_room),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Switch(
                    checked = isPrivate,
                    onCheckedChange = { isPrivate = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = SupporterGold)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = i18nString(R.string.community_field_max_participants),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (maxParticipants > 5) maxParticipants -= 5 }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-")
                    }
                    Text(
                        text = maxParticipants.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyberBlue
                    )
                    IconButton(onClick = { if (maxParticipants < 200) maxParticipants += 5 }) {
                        Icon(Icons.Rounded.Add, contentDescription = "+")
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommunityCatalog.countries.forEach { c ->
                    FilterChip(
                        selected = countryCode == c.code,
                        onClick = { countryCode = c.code },
                        label = { Text("${c.flagEmoji} ${i18nString(c.nameRes)}") },
                        colors = communityChipColors()
                    )
                }
            }

            OutlinedTextField(
                value = rules,
                onValueChange = { if (it.length <= CommunityModeration.MAX_DESCRIPTION_LENGTH) rules = it },
                label = { Text(i18nString(R.string.community_field_room_rules)) },
                minLines = 2,
                maxLines = 3,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            val modBlocked = modCheck.severity == ModerationSeverity.BLOCKED
            if (modBlocked) {
                val ctx = com.example.i18n.LocalLocalizedContext.current
                Text(
                    text = modCheck.reasonResList.joinToString(" • ") { ctx.getString(it) },
                    style = MaterialTheme.typography.bodySmall,
                    color = PulseRed
                )
            }
            errorText?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = PulseRed)
            }

            val requiredMsg = i18nString(R.string.community_err_room_name_required)
            Button(
                onClick = {
                    if (roomName.isBlank()) {
                        errorText = requiredMsg
                        return@Button
                    }
                    if (modBlocked) return@Button
                    onSaveDraft(
                        LocalRoomDraft(
                            id = UUID.randomUUID().toString(),
                            name = roomName.trim(),
                            badgeEmoji = badgeEmoji,
                            description = description.trim(),
                            countryCode = countryCode,
                            languageCode = languageCode,
                            gameName = gameName.trim(),
                            isPrivate = isPrivate,
                            maxParticipants = maxParticipants,
                            rules = rules.trim(),
                            createdAtMillis = System.currentTimeMillis()
                        )
                    )
                },
                enabled = !modBlocked,
                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("room_save_draft_button")
            ) {
                Text(
                    text = i18nString(R.string.community_action_save_draft),
                    fontWeight = FontWeight.Bold,
                    color = ObsidianSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SocialProfileSheet(
    profile: LocalSocialProfile,
    accountsState: LinkedAccountsState,
    onSaveProfile: (LocalSocialProfile) -> Unit,
    onOpenAccounts: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var gamerTag by remember(profile.gamerTag) { mutableStateOf(profile.gamerTag) }
    var countryCode by remember(profile.countryCode) { mutableStateOf(profile.countryCode) }
    var languageCode by remember(profile.languageCode) { mutableStateOf(profile.languageCode) }
    var platform by remember(profile.primaryPlatform) { mutableStateOf(profile.primaryPlatform) }
    var favoriteGames by remember(profile.favoriteGames) { mutableStateOf(profile.favoriteGames) }

    val linkedAvatar = accountsState.googleAccount?.photoUrl ?: accountsState.steamAccount?.avatarUrl
    val linkedName = accountsState.steamAccount?.personaName ?: accountsState.googleAccount?.displayName

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (linkedAvatar != null) {
                    SafeAsyncImage(
                        url = linkedAvatar,
                        contentDescription = i18nString(R.string.community_profile_title),
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, EmeraldFree, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(NeonPurple.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = gamerTag.ifBlank { linkedName ?: i18nString(R.string.community_profile_title) },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = i18nString(R.string.community_profile_local_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (accountsState.googleAccount != null || accountsState.steamAccount != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldFree.copy(alpha = 0.12f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldFree, modifier = Modifier.size(18.dp))
                    Text(
                        text = buildList {
                            accountsState.googleAccount?.let { add("Google: ${it.displayName}") }
                            accountsState.steamAccount?.let { add("Steam: ${it.personaName}") }
                        }.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldFree
                    )
                }
            }

            DraftHonestyBadge(i18nString(R.string.community_profile_xp_honesty_note))

            OutlinedTextField(
                value = gamerTag,
                onValueChange = { if (it.length <= 28) gamerTag = it },
                label = { Text(i18nString(R.string.community_field_gamertag)) },
                singleLine = true,
                colors = communityFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("profile_gamertag_input")
            )

            Text(
                text = i18nString(R.string.community_field_platform),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CommunityPlatform.entries.forEach { p ->
                    FilterChip(
                        selected = platform == p.key,
                        onClick = { platform = p.key },
                        label = { Text(i18nString(p.labelRes)) },
                        colors = communityChipColors()
                    )
                }
            }

            Text(
                text = i18nString(R.string.community_field_country),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommunityCatalog.countries.forEach { c ->
                    FilterChip(
                        selected = countryCode == c.code,
                        onClick = { countryCode = c.code },
                        label = { Text("${c.flagEmoji} ${i18nString(c.nameRes)}") },
                        colors = communityChipColors()
                    )
                }
            }

            Text(
                text = i18nString(R.string.community_field_language),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = languageCode == lang.code,
                        onClick = { languageCode = lang.code },
                        label = { Text("${lang.flagEmoji} ${lang.code.uppercase()}") },
                        colors = communityChipColors()
                    )
                }
            }

            Text(
                text = i18nString(R.string.community_field_favorite_games),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CommunityCatalog.games.forEach { g ->
                    val selected = g.name in favoriteGames
                    FilterChip(
                        selected = selected,
                        onClick = {
                            favoriteGames = if (selected) favoriteGames - g.name else favoriteGames + g.name
                        },
                        label = { Text(g.name) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = communityChipColors()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenAccounts,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(i18nString(R.string.action_accounts), maxLines = 1)
                }
                Button(
                    onClick = {
                        onSaveProfile(
                            LocalSocialProfile(
                                gamerTag = gamerTag.trim(),
                                countryCode = countryCode,
                                languageCode = languageCode,
                                primaryPlatform = platform,
                                favoriteGames = favoriteGames
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_save_button")
                ) {
                    Text(i18nString(R.string.action_save), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DraftHonestyBadge(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AmberExpiring.copy(alpha = 0.12f))
            .border(1.dp, AmberExpiring.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = AmberExpiring,
            modifier = Modifier.padding(top = 2.dp).size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = AmberExpiring
        )
    }
}

@Composable
private fun communityFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonPurple,
    unfocusedBorderColor = ObsidianBorder,
    focusedContainerColor = ObsidianElevated,
    unfocusedContainerColor = ObsidianElevated
)

@Composable
private fun communityChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
    selectedLabelColor = NeonPurple,
    containerColor = ObsidianCard
)

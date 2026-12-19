package com.example.ui.screens.community

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.LinkedAccountsState
import com.example.community.CommunityCatalog
import com.example.community.CommunityCountry
import com.example.community.CommunityGameChannel
import com.example.community.CommunityLocalState
import com.example.community.CommunitySection
import com.example.community.LocalInviteDraft
import com.example.community.LocalRoomDraft
import com.example.community.RoomCategoryType
import com.example.community.RoomDirectoryEntry
import com.example.community.RoomFilter
import com.example.i18n.AppLanguage
import com.example.i18n.LocalLocalizedContext
import com.example.i18n.i18nString
import com.example.ui.components.SafeAsyncImage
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
fun CommunityScreen(
    localState: CommunityLocalState,
    accountsState: LinkedAccountsState,
    onOpenRoom: (RoomDirectoryEntry) -> Unit,
    onToggleFavoriteRoom: (String) -> Unit,
    onToggleMutedRoom: (String) -> Unit,
    onOpenInviteSheet: () -> Unit,
    onOpenCreateRoomSheet: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onDeleteInviteDraft: (String) -> Unit,
    onDeleteRoomDraft: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalLocalizedContext.current
    var activeSection by remember { mutableStateOf(CommunitySection.ROOMS) }
    var roomFilter by remember { mutableStateOf(RoomFilter.ALL) }
    var roomQuery by remember { mutableStateOf("") }
    var countryQuery by remember { mutableStateOf("") }
    var selectedLangFilter by remember { mutableStateOf<String?>(null) }

    val baseRooms = remember(ctx) {
        CommunityCatalog.generalRooms + CommunityCatalog.platformRooms
    }

    val filteredRooms = remember(baseRooms, roomFilter, roomQuery, localState.favoriteRoomIds) {
        val q = roomQuery.trim().lowercase()
        baseRooms.filter { room ->
            val matchesFilter = when (roomFilter) {
                RoomFilter.ALL -> true
                RoomFilter.PUBLIC -> !room.isPrivate && (room.type == RoomCategoryType.PUBLIC || room.type == RoomCategoryType.GENERAL)
                RoomFilter.PRIVATE -> room.isPrivate
                RoomFilter.PLATFORM -> room.type == RoomCategoryType.PLATFORM
                RoomFilter.GENERAL -> room.type == RoomCategoryType.GENERAL
                RoomFilter.FAVORITES -> room.id in localState.favoriteRoomIds
            }
            val matchesQuery = q.isEmpty() ||
                room.name.lowercase().contains(q) ||
                room.description.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val filteredCountries = remember(countryQuery, selectedLangFilter, ctx) {
        val q = countryQuery.trim().lowercase()
        CommunityCatalog.countries.filter { c ->
            val localizedName = ctx.getString(c.nameRes).lowercase()
            val matchesText = q.isEmpty() || localizedName.contains(q) || c.searchKeywords.contains(q)
            val matchesLang = selectedLangFilter == null || c.defaultLanguageCode == selectedLangFilter
            matchesText && matchesLang
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner
            item {
                CommunityHeroCard(
                    accountsState = accountsState,
                    localGamerTag = localState.profile.gamerTag,
                    onOpenProfile = onOpenProfileSheet
                )
            }

            // Honest Backend-Required Notice (zero fake messages / zero simulated participants)
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmberExpiring.copy(alpha = 0.10f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberExpiring.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = AmberExpiring,
                            modifier = Modifier.padding(top = 2.dp).size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = i18nString(R.string.community_backend_notice_title),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = AmberExpiring
                            )
                            Text(
                                text = i18nString(R.string.community_backend_notice_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Primary CTAs: CHAMAR PARA JOGAR & CRIAR SALA
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenInviteSheet,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("community_invite_button")
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = i18nString(R.string.community_cta_invite_to_play),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenCreateRoomSheet,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(50.dp)
                            .testTag("community_create_room_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = i18nString(R.string.community_cta_create_room),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CyberBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Sub-section pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CommunitySection.entries.forEach { section ->
                        val selected = activeSection == section
                        FilterChip(
                            selected = selected,
                            onClick = { activeSection = section },
                            label = {
                                Text(
                                    text = i18nString(section.labelRes),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurple,
                                containerColor = ObsidianCard
                            ),
                            modifier = Modifier.testTag("community_section_${section.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = activeSection,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "communitySectionAnim"
                ) { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (section) {
                            CommunitySection.ROOMS -> {
                                RoomsDirectorySection(
                                    query = roomQuery,
                                    onQueryChange = { roomQuery = it },
                                    selectedFilter = roomFilter,
                                    onSelectFilter = { roomFilter = it },
                                    rooms = filteredRooms,
                                    favoriteIds = localState.favoriteRoomIds,
                                    mutedIds = localState.mutedRoomIds,
                                    roomDrafts = localState.roomDrafts,
                                    onOpenRoom = onOpenRoom,
                                    onToggleFavorite = onToggleFavoriteRoom,
                                    onToggleMuted = onToggleMutedRoom,
                                    onDeleteRoomDraft = onDeleteRoomDraft
                                )
                            }
                            CommunitySection.COUNTRIES -> {
                                CountriesDirectorySection(
                                    query = countryQuery,
                                    onQueryChange = { countryQuery = it },
                                    selectedLangFilter = selectedLangFilter,
                                    onSelectLangFilter = { selectedLangFilter = it },
                                    countries = filteredCountries,
                                    favoriteIds = localState.favoriteRoomIds,
                                    onOpenCountry = { country ->
                                        onOpenRoom(
                                            RoomDirectoryEntry(
                                                id = "country_${country.code.lowercase()}",
                                                name = "${country.flagEmoji} ${ctx.getString(country.nameRes)}",
                                                flagOrBadge = country.flagEmoji,
                                                description = ctx.getString(R.string.community_country_room_desc, ctx.getString(country.nameRes)),
                                                type = RoomCategoryType.COUNTRY,
                                                countryCode = country.code,
                                                languageCode = country.defaultLanguageCode,
                                                accentHex = 0xFF38BDF8
                                            )
                                        )
                                    },
                                    onToggleFavorite = { code -> onToggleFavoriteRoom("country_${code.lowercase()}") }
                                )
                            }
                            CommunitySection.GAMES -> {
                                GamesDirectorySection(
                                    games = CommunityCatalog.games,
                                    favoriteIds = localState.favoriteRoomIds,
                                    onOpenGame = { game ->
                                        onOpenRoom(
                                            RoomDirectoryEntry(
                                                id = "game_${game.id}",
                                                name = game.name,
                                                flagOrBadge = "🎮",
                                                description = ctx.getString(game.subtitleRes),
                                                type = RoomCategoryType.GAME,
                                                gameId = game.id,
                                                accentHex = game.accentHex
                                            )
                                        )
                                    },
                                    onToggleFavorite = { id -> onToggleFavoriteRoom("game_$id") }
                                )
                            }
                            CommunitySection.INVITES -> {
                                InvitesSection(
                                    drafts = localState.inviteDrafts,
                                    onCreateInvite = onOpenInviteSheet,
                                    onDeleteDraft = onDeleteInviteDraft
                                )
                            }
                            CommunitySection.SAFETY -> {
                                CommunitySafetySection()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityHeroCard(
    accountsState: LinkedAccountsState,
    localGamerTag: String,
    onOpenProfile: () -> Unit
) {
    val avatarUrl = accountsState.googleAccount?.photoUrl ?: accountsState.steamAccount?.avatarUrl
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_community_hero),
            contentDescription = i18nString(R.string.community_hero_title),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.25f),
                            ObsidianBg.copy(alpha = 0.90f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = i18nString(R.string.community_hero_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = i18nString(R.string.community_hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("community_profile_button")
                ) {
                    if (avatarUrl != null) {
                        SafeAsyncImage(
                            url = avatarUrl,
                            contentDescription = localGamerTag.ifBlank { i18nString(R.string.community_profile_title) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, EmeraldFree, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(ObsidianElevated.copy(alpha = 0.9f))
                                .border(1.dp, NeonPurple, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = i18nString(R.string.community_profile_title),
                                tint = NeonPurple,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomsDirectorySection(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedFilter: RoomFilter,
    onSelectFilter: (RoomFilter) -> Unit,
    rooms: List<RoomDirectoryEntry>,
    favoriteIds: Set<String>,
    mutedIds: Set<String>,
    roomDrafts: List<LocalRoomDraft>,
    onOpenRoom: (RoomDirectoryEntry) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleMuted: (String) -> Unit,
    onDeleteRoomDraft: (String) -> Unit
) {
    val ctx = LocalLocalizedContext.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(i18nString(R.string.community_search_rooms_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonPurple) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = i18nString(R.string.action_clear_search))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonPurple,
                unfocusedBorderColor = ObsidianBorder,
                focusedContainerColor = ObsidianCard,
                unfocusedContainerColor = ObsidianCard
            ),
            modifier = Modifier.fillMaxWidth().testTag("community_room_search")
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoomFilter.entries.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(i18nString(filter.labelRes)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberBlue.copy(alpha = 0.22f),
                        selectedLabelColor = CyberBlue,
                        containerColor = ObsidianCard
                    )
                )
            }
        }

        if (roomDrafts.isNotEmpty()) {
            Text(
                text = i18nString(R.string.community_local_room_drafts_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = AmberExpiring
            )
            roomDrafts.forEach { draft ->
                val country = CommunityCatalog.countryByCode(draft.countryCode)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberExpiring.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .clickable {
                                onOpenRoom(
                                    RoomDirectoryEntry(
                                        id = "draft_${draft.id}",
                                        name = draft.name,
                                        flagOrBadge = draft.badgeEmoji,
                                        description = draft.description.ifBlank { ctx.getString(R.string.community_draft_badge) },
                                        type = if (draft.isPrivate) RoomCategoryType.PRIVATE else RoomCategoryType.PUBLIC,
                                        countryCode = draft.countryCode,
                                        languageCode = draft.languageCode,
                                        isPrivate = draft.isPrivate,
                                        rules = draft.rules
                                    )
                                )
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = draft.badgeEmoji, fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = draft.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${i18nString(R.string.community_draft_badge)} • ${country.flagEmoji} • ${draft.maxParticipants} max",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberExpiring
                            )
                        }
                        IconButton(onClick = { onDeleteRoomDraft(draft.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = i18nString(R.string.community_action_delete_draft),
                                tint = PulseRed
                            )
                        }
                    }
                }
            }
        }

        if (rooms.isEmpty()) {
            EmptyCommunityCard(
                title = i18nString(R.string.community_rooms_empty_title),
                subtitle = i18nString(R.string.community_rooms_empty_desc)
            )
        } else {
            rooms.forEach { room ->
                RoomDirectoryCard(
                    room = room,
                    isFavorite = room.id in favoriteIds,
                    isMuted = room.id in mutedIds,
                    onClick = { onOpenRoom(room) },
                    onToggleFavorite = { onToggleFavorite(room.id) },
                    onToggleMuted = { onToggleMuted(room.id) }
                )
            }
        }
    }
}

@Composable
private fun RoomDirectoryCard(
    room: RoomDirectoryEntry,
    isFavorite: Boolean,
    isMuted: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMuted: () -> Unit
) {
    val accent = Color(room.accentHex)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = room.flagOrBadge, fontSize = 22.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (room.isPrivate) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = SupporterGold, modifier = Modifier.size(14.dp))
                    }
                }
                Text(
                    text = room.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${i18nString(room.type.labelRes)} • ${i18nString(R.string.community_online_count, 0)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            IconButton(onClick = onToggleMuted) {
                Icon(
                    imageVector = if (isMuted) Icons.Rounded.NotificationsOff else Icons.Outlined.Notifications,
                    contentDescription = i18nString(R.string.community_action_mute_room),
                    tint = if (isMuted) AmberExpiring else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = i18nString(R.string.community_action_favorite_room),
                    tint = if (isFavorite) SupporterGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CountriesDirectorySection(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedLangFilter: String?,
    onSelectLangFilter: (String?) -> Unit,
    countries: List<CommunityCountry>,
    favoriteIds: Set<String>,
    onOpenCountry: (CommunityCountry) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(i18nString(R.string.community_search_country_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, tint = CyberBlue) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = i18nString(R.string.action_clear_search))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberBlue,
                unfocusedBorderColor = ObsidianBorder,
                focusedContainerColor = ObsidianCard,
                unfocusedContainerColor = ObsidianCard
            ),
            modifier = Modifier.fillMaxWidth().testTag("community_country_search")
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedLangFilter == null,
                onClick = { onSelectLangFilter(null) },
                label = { Text(i18nString(R.string.community_filter_all)) }
            )
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = selectedLangFilter == lang.code,
                    onClick = { onSelectLangFilter(if (selectedLangFilter == lang.code) null else lang.code) },
                    label = { Text("${lang.flagEmoji} ${lang.code.uppercase()}") }
                )
            }
        }

        countries.forEach { country ->
            val roomId = "country_${country.code.lowercase()}"
            val isFav = roomId in favoriteIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onOpenCountry(country) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = country.flagEmoji, fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = i18nString(country.nameRes),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${country.defaultLanguageCode.uppercase()} • ${i18nString(R.string.community_online_count, 0)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberBlue
                        )
                    }
                    IconButton(onClick = { onToggleFavorite(country.code) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                            contentDescription = i18nString(R.string.community_action_favorite_room),
                            tint = if (isFav) SupporterGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GamesDirectorySection(
    games: List<CommunityGameChannel>,
    favoriteIds: Set<String>,
    onOpenGame: (CommunityGameChannel) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        games.forEach { game ->
            val accent = Color(game.accentHex)
            val isFav = "game_${game.id}" in favoriteIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onOpenGame(game) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${i18nString(game.subtitleRes)} • ${i18nString(R.string.community_online_count, 0)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    IconButton(onClick = { onToggleFavorite(game.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                            contentDescription = i18nString(R.string.community_action_favorite_room),
                            tint = if (isFav) SupporterGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InvitesSection(
    drafts: List<LocalInviteDraft>,
    onCreateInvite: () -> Unit,
    onDeleteDraft: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmptyCommunityCard(
            title = i18nString(R.string.community_invites_empty_title),
            subtitle = i18nString(R.string.community_invites_empty_desc)
        )
        if (drafts.isNotEmpty()) {
            Text(
                text = i18nString(R.string.community_local_invite_drafts_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = AmberExpiring
            )
            drafts.forEach { draft ->
                val country = CommunityCatalog.countryByCode(draft.countryCode)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberExpiring.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = draft.gameName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteDraft(draft.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = i18nString(R.string.community_action_delete_draft),
                                    tint = PulseRed
                                )
                            }
                        }
                        Text(
                            text = "${draft.platform} • ${country.flagEmoji} ${i18nString(country.nameRes)} • ${draft.languageCode.uppercase()} • ${i18nString(R.string.community_invite_players_badge, draft.playersNeeded)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberBlue
                        )
                        if (draft.gameMode.isNotBlank() || draft.scheduledTime.isNotBlank()) {
                            Text(
                                text = listOfNotNull(
                                    draft.gameMode.takeIf { it.isNotBlank() },
                                    draft.scheduledTime.takeIf { it.isNotBlank() }
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (draft.description.isNotBlank()) {
                            Text(
                                text = draft.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = i18nString(R.string.community_draft_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberExpiring
                        )
                    }
                }
            }
        }
        Button(
            onClick = onCreateInvite,
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(i18nString(R.string.community_cta_invite_to_play), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyCommunityCard(
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Forum,
                contentDescription = null,
                tint = NeonPurple,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

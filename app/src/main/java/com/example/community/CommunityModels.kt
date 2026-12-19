package com.example.community

import androidx.annotation.StringRes
import com.example.R

enum class CommunitySection(@StringRes val labelRes: Int) {
    ROOMS(R.string.community_section_rooms),
    COUNTRIES(R.string.community_section_countries),
    GAMES(R.string.community_section_games),
    INVITES(R.string.community_section_invites),
    SAFETY(R.string.community_section_safety)
}

enum class RoomCategoryType(@StringRes val labelRes: Int) {
    PUBLIC(R.string.community_room_type_public),
    PRIVATE(R.string.community_room_type_private),
    COUNTRY(R.string.community_room_type_country),
    GAME(R.string.community_room_type_game),
    PLATFORM(R.string.community_room_type_platform),
    GENERAL(R.string.community_room_type_general)
}

enum class RoomFilter(@StringRes val labelRes: Int) {
    ALL(R.string.community_filter_all),
    PUBLIC(R.string.community_filter_public),
    PRIVATE(R.string.community_filter_private),
    PLATFORM(R.string.community_filter_platform),
    GENERAL(R.string.community_filter_general),
    FAVORITES(R.string.community_filter_favorites)
}

enum class RoomRole(
    @StringRes val labelRes: Int,
    @StringRes val permsRes: Int
) {
    CREATOR(R.string.community_role_creator, R.string.community_role_creator_perms),
    ADMIN(R.string.community_role_admin, R.string.community_role_admin_perms),
    MODERATOR(R.string.community_role_moderator, R.string.community_role_moderator_perms),
    MEMBER(R.string.community_role_member, R.string.community_role_member_perms)
}

enum class CommunityPlatform(val key: String, @StringRes val labelRes: Int) {
    PC("PC", R.string.cat_pc),
    PLAYSTATION("PlayStation", R.string.cat_playstation),
    XBOX("Xbox", R.string.cat_xbox),
    NINTENDO("Nintendo", R.string.cat_nintendo),
    MOBILE("Mobile", R.string.cat_mobile);

    companion object {
        fun fromKey(key: String?): CommunityPlatform =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PC
    }
}

data class CommunityCountry(
    val code: String,
    val flagEmoji: String,
    @StringRes val nameRes: Int,
    val defaultLanguageCode: String,
    val searchKeywords: String
)

data class CommunityGameChannel(
    val id: String,
    val name: String,
    val accentHex: Long,
    @StringRes val subtitleRes: Int
)

/**
 * Navigation directory entry representing a real-world server category, game room,
 * or platform channel.
 *
 * Honesty invariant: this entry does NOT carry fake messages, simulated participants,
 * or fabricated online counts. When no cloud backend is connected, onlineCount is 0.
 */
data class RoomDirectoryEntry(
    val id: String,
    val name: String,
    val flagOrBadge: String,
    val description: String,
    val type: RoomCategoryType,
    val countryCode: String? = null,
    val languageCode: String? = null,
    val gameId: String? = null,
    val platformKey: String? = null,
    val isPrivate: Boolean = false,
    val accentHex: Long = 0xFF8B5CF6,
    val rules: String = ""
)

data class LocalSocialProfile(
    val gamerTag: String = "",
    val countryCode: String = "BR",
    val languageCode: String = "pt-BR",
    val primaryPlatform: String = "PC",
    val favoriteGames: Set<String> = emptySet()
)

data class LocalInviteDraft(
    val id: String,
    val gameName: String,
    val platform: String,
    val countryCode: String,
    val gameMode: String,
    val playersNeeded: Int,
    val languageCode: String,
    val scheduledTime: String,
    val description: String,
    val createdAtMillis: Long
)

data class LocalRoomDraft(
    val id: String,
    val name: String,
    val badgeEmoji: String,
    val description: String,
    val countryCode: String,
    val languageCode: String,
    val gameName: String,
    val isPrivate: Boolean,
    val maxParticipants: Int,
    val rules: String,
    val createdAtMillis: Long
)

data class CommunityLocalState(
    val profile: LocalSocialProfile = LocalSocialProfile(),
    val favoriteRoomIds: Set<String> = emptySet(),
    val mutedRoomIds: Set<String> = emptySet(),
    val inviteDrafts: List<LocalInviteDraft> = emptyList(),
    val roomDrafts: List<LocalRoomDraft> = emptyList()
)

object CommunityCatalog {

    val countries: List<CommunityCountry> = listOf(
        CommunityCountry("BR", "🇧🇷", R.string.community_country_br, "pt-BR", "brasil brazil br portugues"),
        CommunityCountry("PT", "🇵🇹", R.string.community_country_pt, "pt-BR", "portugal pt portugues"),
        CommunityCountry("US", "🇺🇸", R.string.community_country_us, "en", "estados unidos united states usa eua english"),
        CommunityCountry("GB", "🇬🇧", R.string.community_country_gb, "en", "reino unido united kingdom uk england english"),
        CommunityCountry("JP", "🇯🇵", R.string.community_country_jp, "ja", "japao japan jp nihon japanese"),
        CommunityCountry("KR", "🇰🇷", R.string.community_country_kr, "ko", "coreia do sul south korea kr korean"),
        CommunityCountry("DE", "🇩🇪", R.string.community_country_de, "de", "alemanha germany deutschland de german"),
        CommunityCountry("FR", "🇫🇷", R.string.community_country_fr, "fr", "franca france fr french"),
        CommunityCountry("ES", "🇪🇸", R.string.community_country_es, "es", "espanha spain espana es spanish"),
        CommunityCountry("IT", "🇮🇹", R.string.community_country_it, "it", "italia italy it italian"),
        CommunityCountry("RU", "🇷🇺", R.string.community_country_ru, "ru", "russia ru russian"),
        CommunityCountry("CN", "🇨🇳", R.string.community_country_cn, "zh-CN", "china cn chinese zhongguo")
    )

    val games: List<CommunityGameChannel> = listOf(
        CommunityGameChannel("resident_evil", "Resident Evil", 0xFFDC2626, R.string.community_game_sub_horror),
        CommunityGameChannel("minecraft", "Minecraft", 0xFF22C55E, R.string.community_game_sub_sandbox),
        CommunityGameChannel("gta", "GTA", 0xFFF59E0B, R.string.community_game_sub_openworld),
        CommunityGameChannel("cs2", "Counter-Strike 2", 0xFF38BDF8, R.string.community_game_sub_tactical),
        CommunityGameChannel("fortnite", "Fortnite", 0xFF8B5CF6, R.string.community_game_sub_br),
        CommunityGameChannel("cod", "Call of Duty", 0xFFEF4444, R.string.community_game_sub_fps),
        CommunityGameChannel("roblox", "Roblox", 0xFFCBD5E1, R.string.community_game_sub_platform),
        CommunityGameChannel("free_fire", "Free Fire", 0xFFF97316, R.string.community_game_sub_mobile_br),
        CommunityGameChannel("ea_fc", "EA SPORTS FC", 0xFF10B981, R.string.community_game_sub_sports),
        CommunityGameChannel("indie", "Jogos Independentes", 0xFFA78BFA, R.string.community_game_sub_indie)
    )

    val platformRooms: List<RoomDirectoryEntry> = listOf(
        RoomDirectoryEntry(
            id = "platform_pc",
            name = "PC Gaming",
            flagOrBadge = "🖥️",
            description = "Steam, Epic Games, hardware, coop & mods.",
            type = RoomCategoryType.PLATFORM,
            platformKey = "PC",
            accentHex = 0xFF8B5CF6
        ),
        RoomDirectoryEntry(
            id = "platform_playstation",
            name = "PlayStation",
            flagOrBadge = "🎮",
            description = "PS5, PS4, PS Plus & squad multiplayer.",
            type = RoomCategoryType.PLATFORM,
            platformKey = "PlayStation",
            accentHex = 0xFF3B82F6
        ),
        RoomDirectoryEntry(
            id = "platform_xbox",
            name = "Xbox",
            flagOrBadge = "🟩",
            description = "Xbox Series X|S, Game Pass & crossplay.",
            type = RoomCategoryType.PLATFORM,
            platformKey = "Xbox",
            accentHex = 0xFF22C55E
        ),
        RoomDirectoryEntry(
            id = "platform_nintendo",
            name = "Nintendo",
            flagOrBadge = "🔴",
            description = "Switch, Mario Kart, Smash & indie gems.",
            type = RoomCategoryType.PLATFORM,
            platformKey = "Nintendo",
            accentHex = 0xFFEF4444
        ),
        RoomDirectoryEntry(
            id = "platform_mobile",
            name = "Android & iOS",
            flagOrBadge = "📱",
            description = "Mobile competitive, Free Fire, Genshin & releases.",
            type = RoomCategoryType.PLATFORM,
            platformKey = "Mobile",
            accentHex = 0xFF06B6D4
        )
    )

    val generalRooms: List<RoomDirectoryEntry> = listOf(
        RoomDirectoryEntry(
            id = "general_global_lobby",
            name = "Global Lobby",
            flagOrBadge = "🌍",
            description = "Open multilingual lobby for players worldwide.",
            type = RoomCategoryType.GENERAL,
            accentHex = 0xFF8B5CF6
        ),
        RoomDirectoryEntry(
            id = "general_free_games_alerts",
            name = "Free Games Radar",
            flagOrBadge = "🎁",
            description = "Share official free game links and verified deals.",
            type = RoomCategoryType.PUBLIC,
            accentHex = 0xFF10B981
        ),
        RoomDirectoryEntry(
            id = "general_lfg_squads",
            name = "Squads & Co-op",
            flagOrBadge = "🤝",
            description = "Find teammates across platforms and time zones.",
            type = RoomCategoryType.PUBLIC,
            accentHex = 0xFF38BDF8
        ),
        RoomDirectoryEntry(
            id = "general_private_template",
            name = "Private Room (Invite)",
            flagOrBadge = "🔒",
            description = "Invite-only squads protected by access code (backend required).",
            type = RoomCategoryType.PRIVATE,
            isPrivate = true,
            accentHex = 0xFFFBBF24
        )
    )

    fun countryByCode(code: String?): CommunityCountry =
        countries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: countries.first()

    val badgeChoices: List<String> = listOf("🎮", "🔥", "⚔️", "🛡️", "🏆", "🎯", "👾", "🚀", "🌍", "⭐")
}

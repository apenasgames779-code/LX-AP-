package com.example.community

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

private val Context.communityDataStore by preferencesDataStore(name = "gamer_news_community_local")

/**
 * Local DataStore persistence for Community preferences and unpublished user drafts.
 *
 * Honesty & privacy invariant:
 * - Stores ONLY the user's own local profile preferences, room stars/mutes, and unpublished drafts.
 * - Never fabricates global users, messages, XP, achievements, or online counts.
 */
class CommunityStore(private val context: Context) {

    private object Keys {
        val PROFILE_JSON = stringPreferencesKey("profile_json")
        val FAVORITE_ROOMS = stringSetPreferencesKey("favorite_rooms")
        val MUTED_ROOMS = stringSetPreferencesKey("muted_rooms")
        val INVITE_DRAFTS_JSON = stringPreferencesKey("invite_drafts_json")
        val ROOM_DRAFTS_JSON = stringPreferencesKey("room_drafts_json")
    }

    val state: Flow<CommunityLocalState> = context.communityDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences())
            else throw err
        }
        .map { prefs ->
            CommunityLocalState(
                profile = decodeProfile(prefs[Keys.PROFILE_JSON]),
                favoriteRoomIds = prefs[Keys.FAVORITE_ROOMS] ?: emptySet(),
                mutedRoomIds = prefs[Keys.MUTED_ROOMS] ?: emptySet(),
                inviteDrafts = decodeInviteDrafts(prefs[Keys.INVITE_DRAFTS_JSON]),
                roomDrafts = decodeRoomDrafts(prefs[Keys.ROOM_DRAFTS_JSON])
            )
        }

    suspend fun saveProfile(profile: LocalSocialProfile) {
        val sanitized = profile.copy(
            gamerTag = profile.gamerTag.trim().take(28),
            countryCode = profile.countryCode.trim().uppercase().ifBlank { "BR" },
            languageCode = profile.languageCode.trim().ifBlank { "pt-BR" },
            primaryPlatform = profile.primaryPlatform.trim().ifBlank { "PC" },
            favoriteGames = profile.favoriteGames.take(10).toSet()
        )
        context.communityDataStore.edit { prefs ->
            prefs[Keys.PROFILE_JSON] = JSONObject().apply {
                put("gamerTag", sanitized.gamerTag)
                put("countryCode", sanitized.countryCode)
                put("languageCode", sanitized.languageCode)
                put("primaryPlatform", sanitized.primaryPlatform)
                put("favoriteGames", JSONArray(sanitized.favoriteGames.toList()))
            }.toString()
        }
    }

    suspend fun toggleFavoriteRoom(roomId: String) {
        context.communityDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_ROOMS] ?: emptySet()
            prefs[Keys.FAVORITE_ROOMS] = if (roomId in current) current - roomId else current + roomId
        }
    }

    suspend fun toggleMutedRoom(roomId: String) {
        context.communityDataStore.edit { prefs ->
            val current = prefs[Keys.MUTED_ROOMS] ?: emptySet()
            prefs[Keys.MUTED_ROOMS] = if (roomId in current) current - roomId else current + roomId
        }
    }

    suspend fun addInviteDraft(draft: LocalInviteDraft) {
        context.communityDataStore.edit { prefs ->
            val list = decodeInviteDrafts(prefs[Keys.INVITE_DRAFTS_JSON]).toMutableList()
            val entry = draft.copy(
                id = draft.id.ifBlank { UUID.randomUUID().toString() },
                gameName = draft.gameName.trim().take(60),
                gameMode = draft.gameMode.trim().take(48),
                scheduledTime = draft.scheduledTime.trim().take(48),
                description = draft.description.trim().take(CommunityModeration.MAX_DESCRIPTION_LENGTH),
                playersNeeded = draft.playersNeeded.coerceIn(1, 10)
            )
            list.add(0, entry)
            prefs[Keys.INVITE_DRAFTS_JSON] = encodeInviteDrafts(list.take(25))
        }
    }

    suspend fun deleteInviteDraft(draftId: String) {
        context.communityDataStore.edit { prefs ->
            val next = decodeInviteDrafts(prefs[Keys.INVITE_DRAFTS_JSON]).filterNot { it.id == draftId }
            prefs[Keys.INVITE_DRAFTS_JSON] = encodeInviteDrafts(next)
        }
    }

    suspend fun addRoomDraft(draft: LocalRoomDraft) {
        context.communityDataStore.edit { prefs ->
            val list = decodeRoomDrafts(prefs[Keys.ROOM_DRAFTS_JSON]).toMutableList()
            val entry = draft.copy(
                id = draft.id.ifBlank { UUID.randomUUID().toString() },
                name = draft.name.trim().take(CommunityModeration.MAX_ROOM_NAME_LENGTH),
                description = draft.description.trim().take(CommunityModeration.MAX_DESCRIPTION_LENGTH),
                gameName = draft.gameName.trim().take(48),
                maxParticipants = draft.maxParticipants.coerceIn(5, 200),
                rules = draft.rules.trim().take(CommunityModeration.MAX_DESCRIPTION_LENGTH)
            )
            list.add(0, entry)
            prefs[Keys.ROOM_DRAFTS_JSON] = encodeRoomDrafts(list.take(20))
        }
    }

    suspend fun deleteRoomDraft(draftId: String) {
        context.communityDataStore.edit { prefs ->
            val next = decodeRoomDrafts(prefs[Keys.ROOM_DRAFTS_JSON]).filterNot { it.id == draftId }
            prefs[Keys.ROOM_DRAFTS_JSON] = encodeRoomDrafts(next)
        }
    }

    private fun decodeProfile(raw: String?): LocalSocialProfile {
        if (raw.isNullOrBlank()) return LocalSocialProfile()
        return runCatching {
            val obj = JSONObject(raw)
            val gamesArr = obj.optJSONArray("favoriteGames") ?: JSONArray()
            val games = buildSet {
                for (i in 0 until gamesArr.length()) {
                    val g = gamesArr.optString(i).trim()
                    if (g.isNotEmpty()) add(g)
                }
            }
            LocalSocialProfile(
                gamerTag = obj.optString("gamerTag", ""),
                countryCode = obj.optString("countryCode", "BR").ifBlank { "BR" },
                languageCode = obj.optString("languageCode", "pt-BR").ifBlank { "pt-BR" },
                primaryPlatform = obj.optString("primaryPlatform", "PC").ifBlank { "PC" },
                favoriteGames = games
            )
        }.getOrDefault(LocalSocialProfile())
    }

    private fun encodeInviteDrafts(list: List<LocalInviteDraft>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("gameName", d.gameName)
                put("platform", d.platform)
                put("countryCode", d.countryCode)
                put("gameMode", d.gameMode)
                put("playersNeeded", d.playersNeeded)
                put("languageCode", d.languageCode)
                put("scheduledTime", d.scheduledTime)
                put("description", d.description)
                put("createdAtMillis", d.createdAtMillis)
            })
        }
        return arr.toString()
    }

    private fun decodeInviteDrafts(raw: String?): List<LocalInviteDraft> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        LocalInviteDraft(
                            id = o.optString("id"),
                            gameName = o.optString("gameName"),
                            platform = o.optString("platform", "PC"),
                            countryCode = o.optString("countryCode", "BR"),
                            gameMode = o.optString("gameMode"),
                            playersNeeded = o.optInt("playersNeeded", 1).coerceIn(1, 10),
                            languageCode = o.optString("languageCode", "pt-BR"),
                            scheduledTime = o.optString("scheduledTime"),
                            description = o.optString("description"),
                            createdAtMillis = o.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeRoomDrafts(list: List<LocalRoomDraft>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(JSONObject().apply {
                put("id", d.id)
                put("name", d.name)
                put("badgeEmoji", d.badgeEmoji)
                put("description", d.description)
                put("countryCode", d.countryCode)
                put("languageCode", d.languageCode)
                put("gameName", d.gameName)
                put("isPrivate", d.isPrivate)
                put("maxParticipants", d.maxParticipants)
                put("rules", d.rules)
                put("createdAtMillis", d.createdAtMillis)
            })
        }
        return arr.toString()
    }

    private fun decodeRoomDrafts(raw: String?): List<LocalRoomDraft> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        LocalRoomDraft(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            badgeEmoji = o.optString("badgeEmoji", "🎮"),
                            description = o.optString("description"),
                            countryCode = o.optString("countryCode", "BR"),
                            languageCode = o.optString("languageCode", "pt-BR"),
                            gameName = o.optString("gameName"),
                            isPrivate = o.optBoolean("isPrivate", false),
                            maxParticipants = o.optInt("maxParticipants", 50).coerceIn(5, 200),
                            rules = o.optString("rules"),
                            createdAtMillis = o.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

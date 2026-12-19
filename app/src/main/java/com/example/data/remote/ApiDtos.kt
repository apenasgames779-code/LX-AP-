package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FreeToGameDto(
    @Json(name = "id") val id: Int,
    @Json(name = "title") val title: String?,
    @Json(name = "thumbnail") val thumbnail: String?,
    @Json(name = "short_description") val shortDescription: String?,
    @Json(name = "game_url") val gameUrl: String?,
    @Json(name = "genre") val genre: String?,
    @Json(name = "platform") val platform: String?,
    @Json(name = "publisher") val publisher: String?,
    @Json(name = "developer") val developer: String?,
    @Json(name = "release_date") val releaseDate: String?,
    @Json(name = "freetogame_profile_url") val profileUrl: String?
)

@JsonClass(generateAdapter = true)
data class GamerPowerGiveawayDto(
    @Json(name = "id") val id: Int,
    @Json(name = "title") val title: String?,
    @Json(name = "worth") val worth: String?,
    @Json(name = "thumbnail") val thumbnail: String?,
    @Json(name = "image") val image: String?,
    @Json(name = "description") val description: String?,
    @Json(name = "instructions") val instructions: String?,
    @Json(name = "open_giveaway_url") val openGiveawayUrl: String?,
    @Json(name = "published_date") val publishedDate: String?,
    @Json(name = "type") val type: String?,
    @Json(name = "platforms") val platforms: String?,
    @Json(name = "end_date") val endDate: String?,
    @Json(name = "users") val users: Int?,
    @Json(name = "status") val status: String?,
    @Json(name = "gamerpower_url") val gamerPowerUrl: String?
)

@JsonClass(generateAdapter = true)
data class CheapSharkDealDto(
    @Json(name = "dealID") val dealId: String?,
    @Json(name = "title") val title: String?,
    @Json(name = "salePrice") val salePrice: String?,
    @Json(name = "normalPrice") val normalPrice: String?,
    @Json(name = "savings") val savings: String?,
    @Json(name = "steamRatingPercent") val steamRatingPercent: String?,
    @Json(name = "thumb") val thumb: String?,
    @Json(name = "storeID") val storeId: String?,
    @Json(name = "releaseDate") val releaseDate: Long?,
    @Json(name = "isOnSale") val isOnSale: String?
)

@JsonClass(generateAdapter = true)
data class SteamNewsResponseDto(
    @Json(name = "appnews") val appNews: SteamAppNewsDto?
)

@JsonClass(generateAdapter = true)
data class SteamAppNewsDto(
    @Json(name = "appid") val appId: Long?,
    @Json(name = "newsitems") val newsItems: List<SteamNewsItemDto>?
)

@JsonClass(generateAdapter = true)
data class SteamNewsItemDto(
    @Json(name = "gid") val gid: String?,
    @Json(name = "title") val title: String?,
    @Json(name = "url") val url: String?,
    @Json(name = "author") val author: String?,
    @Json(name = "contents") val contents: String?,
    @Json(name = "feedlabel") val feedLabel: String?,
    @Json(name = "date") val date: Long?,
    @Json(name = "feedname") val feedName: String?
)

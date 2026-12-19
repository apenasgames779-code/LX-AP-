package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface FreeToGameApi {
    @GET("api/games")
    suspend fun getGames(
        @Query("sort-by") sortBy: String = "popularity"
    ): List<FreeToGameDto>
}

interface GamerPowerApi {
    @GET("api/giveaways")
    suspend fun getGiveaways(
        @Query("sort-by") sortBy: String = "popularity"
    ): List<GamerPowerGiveawayDto>
}

interface CheapSharkApi {
    @GET("api/1.0/deals")
    suspend fun getDeals(
        @Query("onSale") onSale: Int = 1,
        @Query("sortBy") sortBy: String = "Savings",
        @Query("pageSize") pageSize: Int = 25,
        @Query("lowerPrice") lowerPrice: Int = 0
    ): List<CheapSharkDealDto>
}

interface SteamNewsApi {
    @GET("ISteamNews/GetNewsForApp/v2/")
    suspend fun getNewsForApp(
        @Query("appid") appId: Int,
        @Query("count") count: Int = 6,
        @Query("maxlength") maxLength: Int = 320,
        @Query("format") format: String = "json"
    ): SteamNewsResponseDto
}

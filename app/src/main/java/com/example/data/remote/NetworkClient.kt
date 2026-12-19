package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {

    private const val USER_AGENT = "GamerNewsAndroid/1.0 (Official Feed Reader)"

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json, application/rss+xml, application/xml, text/xml;q=0.9, */*;q=0.8")
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private fun buildRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val freeToGameApi: FreeToGameApi by lazy {
        buildRetrofit("https://www.freetogame.com/").create(FreeToGameApi::class.java)
    }

    val gamerPowerApi: GamerPowerApi by lazy {
        buildRetrofit("https://www.gamerpower.com/").create(GamerPowerApi::class.java)
    }

    val cheapSharkApi: CheapSharkApi by lazy {
        buildRetrofit("https://www.cheapshark.com/").create(CheapSharkApi::class.java)
    }

    val steamNewsApi: SteamNewsApi by lazy {
        buildRetrofit("https://api.steampowered.com/").create(SteamNewsApi::class.java)
    }
}

package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "news_articles",
    indices = [Index("category"), Index("publishedAt"), Index("isRelease"), Index("isUpdate")]
)
data class NewsEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val articleUrl: String,
    val sourceName: String,
    val category: String,
    val platformTags: String,
    val publishedAt: Long,
    val isRelease: Boolean = false,
    val isUpdate: Boolean = false,
    val sourceLanguage: String = "en",
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "game_offers",
    indices = [Index("offerType"), Index("platformCategory"), Index("isPopular"), Index("endDateMillis")]
)
data class GameOfferEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val instructions: String,
    val imageUrl: String?,
    val officialUrl: String,
    val offerType: String, // LIMITED_TIME, PERMANENT_FREE, DEAL
    val platforms: String,
    val platformCategory: String,
    val genre: String,
    val developer: String,
    val publisher: String,
    val releaseDate: String,
    val worthLabel: String,
    val salePriceLabel: String,
    val savingsPercent: Int = 0,
    val rawEndDate: String,
    val endDateMillis: Long = 0L,
    val sourceName: String,
    val sourceLanguage: String = "en",
    val usersClaimed: Int = 0,
    val isPopular: Boolean = false,
    val fetchedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "translated_content",
    primaryKeys = ["itemId", "itemType", "targetLang"]
)
data class TranslatedContentEntity(
    val itemId: String,
    val itemType: String, // "NEWS" or "GAME"
    val targetLang: String,
    val translatedTitle: String,
    val translatedDescription: String,
    val translatedInstructions: String = "",
    val translatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_news")
data class FavoriteNewsEntity(
    @PrimaryKey val newsId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_games")
data class FavoriteGameEntity(
    @PrimaryKey val gameId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_lists")
data class CustomListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val accentColorKey: String = "PURPLE",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "custom_list_items",
    primaryKeys = ["listId", "itemId", "itemType"],
    foreignKeys = [
        ForeignKey(
            entity = CustomListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("listId")]
)
data class CustomListItemEntity(
    val listId: Long,
    val itemId: String,
    val itemType: String, // "NEWS" or "GAME"
    val addedAt: Long = System.currentTimeMillis()
)

package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GamerNewsDao {

    // News Queries
    @Query("SELECT * FROM news_articles ORDER BY publishedAt DESC")
    fun observeAllNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM news_articles WHERE category = :category ORDER BY publishedAt DESC")
    fun observeNewsByCategory(category: String): Flow<List<NewsEntity>>

    @Query("SELECT * FROM news_articles WHERE isRelease = 1 ORDER BY publishedAt DESC LIMIT 15")
    fun observeReleaseNews(): Flow<List<NewsEntity>>

    @Query("SELECT * FROM news_articles WHERE isUpdate = 1 OR category = 'UPDATES' ORDER BY publishedAt DESC LIMIT 15")
    fun observeUpdateNews(): Flow<List<NewsEntity>>

    @Query(
        """
        SELECT * FROM news_articles 
        WHERE title LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%' 
           OR sourceName LIKE '%' || :query || '%' 
           OR category LIKE '%' || :query || '%' 
           OR platformTags LIKE '%' || :query || '%'
        ORDER BY publishedAt DESC
        """
    )
    fun searchNews(query: String): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNews(items: List<NewsEntity>)

    @Query("SELECT id FROM news_articles")
    suspend fun getAllNewsIds(): List<String>

    @Query("SELECT COUNT(*) FROM news_articles")
    suspend fun countNews(): Int

    @Query("DELETE FROM news_articles WHERE cachedAt < :thresholdMillis AND id NOT IN (SELECT newsId FROM favorite_news) AND id NOT IN (SELECT itemId FROM custom_list_items WHERE itemType = 'NEWS')")
    suspend fun pruneOldNews(thresholdMillis: Long)

    // Game Offers Queries
    @Query(
        """
        SELECT * FROM game_offers 
        ORDER BY 
            CASE offerType 
                WHEN 'LIMITED_TIME' THEN 0 
                WHEN 'PERMANENT_FREE' THEN 1 
                ELSE 2 
            END ASC,
            isPopular DESC,
            usersClaimed DESC,
            savingsPercent DESC,
            fetchedAt DESC
        """
    )
    fun observeAllOffers(): Flow<List<GameOfferEntity>>

    @Query("SELECT * FROM game_offers WHERE offerType = :type ORDER BY isPopular DESC, usersClaimed DESC, fetchedAt DESC")
    fun observeOffersByType(type: String): Flow<List<GameOfferEntity>>

    @Query("SELECT * FROM game_offers WHERE isPopular = 1 OR offerType = 'PERMANENT_FREE' ORDER BY isPopular DESC, usersClaimed DESC LIMIT 20")
    fun observePopularGames(): Flow<List<GameOfferEntity>>

    @Query(
        """
        SELECT * FROM game_offers 
        WHERE title LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%' 
           OR developer LIKE '%' || :query || '%' 
           OR publisher LIKE '%' || :query || '%' 
           OR platforms LIKE '%' || :query || '%' 
           OR genre LIKE '%' || :query || '%'
        ORDER BY 
            CASE offerType WHEN 'LIMITED_TIME' THEN 0 WHEN 'PERMANENT_FREE' THEN 1 ELSE 2 END ASC,
            usersClaimed DESC
        """
    )
    fun searchOffers(query: String): Flow<List<GameOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOffers(items: List<GameOfferEntity>)

    @Query("SELECT id FROM game_offers")
    suspend fun getAllOfferIds(): List<String>

    @Query("SELECT COUNT(*) FROM game_offers")
    suspend fun countOffers(): Int

    @Query("DELETE FROM game_offers WHERE fetchedAt < :thresholdMillis AND id NOT IN (SELECT gameId FROM favorite_games) AND id NOT IN (SELECT itemId FROM custom_list_items WHERE itemType = 'GAME')")
    suspend fun pruneOldOffers(thresholdMillis: Long)

    // Favorites
    @Query("SELECT newsId FROM favorite_news ORDER BY savedAt DESC")
    fun observeFavoriteNewsIds(): Flow<List<String>>

    @Query(
        """
        SELECT n.* FROM news_articles n 
        INNER JOIN favorite_news f ON n.id = f.newsId 
        ORDER BY f.savedAt DESC
        """
    )
    fun observeFavoriteNews(): Flow<List<NewsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteNews(entity: FavoriteNewsEntity)

    @Query("DELETE FROM favorite_news WHERE newsId = :newsId")
    suspend fun removeFavoriteNews(newsId: String)

    @Query("SELECT gameId FROM favorite_games ORDER BY savedAt DESC")
    fun observeFavoriteGameIds(): Flow<List<String>>

    @Query(
        """
        SELECT g.* FROM game_offers g 
        INNER JOIN favorite_games f ON g.id = f.gameId 
        ORDER BY f.savedAt DESC
        """
    )
    fun observeFavoriteGames(): Flow<List<GameOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteGame(entity: FavoriteGameEntity)

    @Query("DELETE FROM favorite_games WHERE gameId = :gameId")
    suspend fun removeFavoriteGame(gameId: String)

    // Custom Lists
    @Query("SELECT * FROM custom_lists ORDER BY createdAt DESC")
    fun observeCustomLists(): Flow<List<CustomListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createList(list: CustomListEntity): Long

    @Query("DELETE FROM custom_lists WHERE id = :listId")
    suspend fun deleteList(listId: Long)

    @Query("SELECT * FROM custom_list_items ORDER BY addedAt DESC")
    fun observeAllListItems(): Flow<List<CustomListItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addItemToList(item: CustomListItemEntity)

    @Query("DELETE FROM custom_list_items WHERE listId = :listId AND itemId = :itemId AND itemType = :itemType")
    suspend fun removeItemFromList(listId: Long, itemId: String, itemType: String)

    // Translations Cache
    @Query("SELECT * FROM translated_content WHERE targetLang = :targetLang")
    fun observeTranslationsForLanguage(targetLang: String): Flow<List<TranslatedContentEntity>>

    @Query("SELECT * FROM translated_content WHERE itemId = :itemId AND itemType = :itemType AND targetLang = :targetLang LIMIT 1")
    suspend fun getTranslation(itemId: String, itemType: String, targetLang: String): TranslatedContentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTranslation(entity: TranslatedContentEntity)
}

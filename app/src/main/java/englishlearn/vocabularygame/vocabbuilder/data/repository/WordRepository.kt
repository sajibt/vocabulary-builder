package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity

interface WordRepository {
    suspend fun insertWordItems(wordItems: List<WordItemEntity>)
    suspend fun getAllWordItems(): List<WordItemEntity>
    fun getFavoriteItems(): LiveData<List<WordItemEntity>>
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteItems(favoriteItems: List<WordItemEntity>)
    suspend fun addToFavorites(wordItemEntity: WordItemEntity)

    suspend fun removeFromFavorites(wordItemEntity: WordItemEntity)
//    suspend fun removeFromFavorites(itemId: Int)


    // Method to clear all word items from the database
    suspend fun clearWordItems()

    suspend fun toggleFavoriteStatus(wordItemEntity: WordItemEntity)
    suspend fun getWordItemById(itemId: Int): WordItemEntity?

    // Function to refresh data from JSON files
    suspend fun refreshDataFromJson(context: Context, fileNames: List<String>)


    // New functions for handling JSON and SQLite data sources
    suspend fun getAllWordItemsFromJson(context: Context, fileNames: List<String>): List<WordItemEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<WordItemEntity>




}

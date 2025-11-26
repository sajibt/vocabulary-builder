package englishlearn.vocabularygame.vocabbuilder.data.repository


import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.IdiomsEntity

interface IdiomsRepository {
    suspend fun insertWordItems(wordItems: List<IdiomsEntity>)
    suspend fun getAllWordItems(): List<IdiomsEntity>
    fun getFavoriteItems(): LiveData<List<IdiomsEntity>>
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteItems(favoriteItems: List<IdiomsEntity>)
    suspend fun addToFavorites(IdiomsEntity: IdiomsEntity)

    suspend fun removeFromFavorites(IdiomsEntity: IdiomsEntity)
//    suspend fun removeFromFavorites(itemId: Int)


    // Method to clear all word items from the database
    suspend fun clearWordItems()

    suspend fun toggleFavoriteStatus(IdiomsEntity: IdiomsEntity)
    suspend fun getWordItemById(itemId: Int): IdiomsEntity?

    // Function to refresh data from JSON files
    suspend fun refreshDataFromJson(context: Context, fileNames: List<String>)


    // New functions for handling JSON and SQLite data sources
    suspend fun getAllWordItemsFromJson(
        context: Context,
        fileNames: List<String>
    ): List<IdiomsEntity>

    suspend fun getAllDataFromSqlite(context: Context): List<IdiomsEntity>


}

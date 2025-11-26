package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.DailyWordEntity

interface DailyWordRepository {
    suspend fun insertWordItems(wordItems: List<DailyWordEntity>)
    suspend fun getAllWordItems(): List<DailyWordEntity>
    fun getFavoriteItems(): LiveData<List<DailyWordEntity>>
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteItems(favoriteItems: List<DailyWordEntity>)
    suspend fun addToFavorites(wordItemEntity: DailyWordEntity)
    suspend fun removeFromFavorites(wordItemEntity: DailyWordEntity)
    suspend fun clearWordItems()
    suspend fun toggleFavoriteStatus(wordItemEntity: DailyWordEntity)
    suspend fun getWordItemById(itemId: Int): DailyWordEntity?
    suspend fun refreshDataFromJson(context: Context, fileNames: List<String>)
    suspend fun getAllWordItemsFromJson(context: Context, fileNames: List<String>): List<DailyWordEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<DailyWordEntity>

}

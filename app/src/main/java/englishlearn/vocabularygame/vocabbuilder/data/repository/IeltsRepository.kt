package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.IeltsWordEntity

interface IeltsRepository {
    suspend fun insertWordItems(wordItems: List<IeltsWordEntity>)
    suspend fun getAllWordItems(): List<IeltsWordEntity>
    fun getFavoriteItems(): LiveData<List<IeltsWordEntity>>
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteItems(favoriteItems: List<IeltsWordEntity>)
    suspend fun addToFavorites(wordItemEntity: IeltsWordEntity)
    suspend fun removeFromFavorites(wordItemEntity: IeltsWordEntity)
    suspend fun clearWordItems()
    suspend fun toggleFavoriteStatus(wordItemEntity: IeltsWordEntity)
    suspend fun getWordItemById(itemId: Int): IeltsWordEntity?
    suspend fun refreshDataFromJson(context: Context, fileNames: List<String>)
    suspend fun getAllWordItemsFromJson(context: Context, fileNames: List<String>): List<IeltsWordEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<IeltsWordEntity>


}

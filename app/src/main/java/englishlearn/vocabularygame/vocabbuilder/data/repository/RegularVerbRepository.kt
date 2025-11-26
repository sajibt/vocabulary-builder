package englishlearn.vocabularygame.vocabbuilder.data.repository

import androidx.lifecycle.LiveData
import android.content.Context
import englishlearn.vocabularygame.vocabbuilder.data.entities.GreEntity

interface RegularVerbRepository {
    suspend fun insertAll(regularVerbs: List<GreEntity>)
    suspend fun getAll(): List<GreEntity>

    fun getFavoriteItems(): LiveData<List<GreEntity>>

    suspend fun toggleFavoriteStatus(GreEntity: GreEntity)
    suspend fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteItems(favoriteItems: List<GreEntity>)

    suspend fun addToFavorites(GreEntity: GreEntity)
    suspend fun removeFromFavorites(GreEntity: GreEntity)
    suspend fun clearWordItems()

    suspend fun getAllFromJson(context: Context, fileNames: List<String>): List<GreEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<GreEntity>

}

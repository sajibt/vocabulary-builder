package englishlearn.vocabularygame.vocabbuilder.data.repository


import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.AbbreviationEntity

interface AbbreviationRepository {
    suspend fun insertAbbreviations(abbreviations: List<AbbreviationEntity>)
    suspend fun getAllAbbreviations(): List<AbbreviationEntity>
    fun getFavoriteAbbreviations(): LiveData<List<AbbreviationEntity>>
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteAbbreviations(favoriteAbbreviations: List<AbbreviationEntity>)
    suspend fun addToFavorites(abbreviationEntity: AbbreviationEntity)
    suspend fun removeFromFavorites(abbreviationEntity: AbbreviationEntity)
    suspend fun clearAbbreviations()
    suspend fun toggleFavoriteStatus(abbreviationEntity: AbbreviationEntity)
    suspend fun getAbbreviationById(itemId: Int): AbbreviationEntity?
    suspend fun refreshDataFromJson(context: Context, fileNames: List<String>)
    suspend fun getAllAbbreviationsFromJson(context: Context, fileNames: List<String>): List<AbbreviationEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<AbbreviationEntity>
}

package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.ProverbEntity

interface ProverbRepository {
    suspend fun insertProverbs(proverbs: List<ProverbEntity>)
    suspend fun getAllProverbs(): List<ProverbEntity>
    fun getFavoriteProverbs(): LiveData<List<ProverbEntity>>
    fun observeFavoriteStatus(proverbId: Int): LiveData<Boolean>
    suspend fun saveFavoriteProverbs(favoriteProverbs: List<ProverbEntity>)
    suspend fun addToFavorites(proverb: ProverbEntity)
    suspend fun removeFromFavorites(proverb: ProverbEntity)
    suspend fun clearProverbs()
    suspend fun toggleFavoriteStatus(proverb: ProverbEntity)
    suspend fun getProverbById(proverbId: Int): ProverbEntity?
    suspend fun refreshDataFromJson(context: Context, fileNames: List<String>)
    suspend fun getAllProverbsFromJson(context: Context, fileNames: List<String>): List<ProverbEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<ProverbEntity>
}

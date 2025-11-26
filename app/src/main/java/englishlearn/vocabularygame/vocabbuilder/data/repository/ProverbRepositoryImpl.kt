package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.ProverbDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.ProverbEntity

class ProverbRepositoryImpl(
    private val proverbDao: ProverbDao,
    private val jsonDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource
) : ProverbRepository {

    override suspend fun insertProverbs(proverbs: List<ProverbEntity>) {
        proverbDao.insertAll(proverbs)
    }

    override suspend fun getAllProverbs(): List<ProverbEntity> {
        return proverbDao.getAll()
    }

    override fun getFavoriteProverbs(): LiveData<List<ProverbEntity>> {
        return proverbDao.getFavoritesLiveData()
    }

    override fun observeFavoriteStatus(proverbId: Int): LiveData<Boolean> {
        return proverbDao.observeFavoriteStatus(proverbId)
    }

    override suspend fun saveFavoriteProverbs(favoriteProverbs: List<ProverbEntity>) {
        proverbDao.insertAll(favoriteProverbs)
    }

    override suspend fun addToFavorites(proverb: ProverbEntity) {
        proverbDao.updateFavoriteStatus(proverb.id, true)
    }

    override suspend fun removeFromFavorites(proverb: ProverbEntity) {
        val favoriteProverb = proverbDao.getFavoriteById(proverb.id)
        if (favoriteProverb != null) {
            proverbDao.deleteProverbById(favoriteProverb.id)
        }
    }

    override suspend fun clearProverbs() {
        proverbDao.clearAll()
    }

    override suspend fun toggleFavoriteStatus(proverb: ProverbEntity) {
        val isFavorite = !proverb.isFavorite
        proverb.isFavorite = isFavorite
        proverbDao.updateFavoriteStatus(proverb.id, isFavorite)
    }

    override suspend fun getProverbById(proverbId: Int): ProverbEntity? {
        return proverbDao.getProverbById(proverbId)
    }

    override suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        // Implement refresh data from JSON if needed
    }

    override suspend fun getAllProverbsFromJson(context: Context, fileNames: List<String>): List<ProverbEntity> {
        // Implement getting all proverbs from JSON if needed
        return emptyList()
    }

    override suspend fun getAllDataFromSqlite(context: Context): List<ProverbEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.Proverbs)
        return items.filterIsInstance<ProverbEntity>()
    }
}

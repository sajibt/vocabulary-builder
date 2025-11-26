package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.AbbreviationDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.AbbreviationEntity

class AbbreviationRepositoryImpl(
    private val abbreviationDao: AbbreviationDao,
    private val jsonDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource
) : AbbreviationRepository {

    override suspend fun insertAbbreviations(abbreviations: List<AbbreviationEntity>) {
        abbreviationDao.insertAll(abbreviations)
    }

    override suspend fun getAllAbbreviations(): List<AbbreviationEntity> {
        return abbreviationDao.getAll()
    }

    override fun getFavoriteAbbreviations(): LiveData<List<AbbreviationEntity>> {
        return abbreviationDao.getFavoritesLiveData()
    }

    override fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return abbreviationDao.observeFavoriteStatus(itemId)
    }

    override suspend fun saveFavoriteAbbreviations(favoriteAbbreviations: List<AbbreviationEntity>) {
        abbreviationDao.insertAll(favoriteAbbreviations)
    }

    override suspend fun addToFavorites(abbreviationEntity: AbbreviationEntity) {
        abbreviationDao.updateFavoriteStatus(abbreviationEntity.id, true)
    }

    override suspend fun removeFromFavorites(abbreviationEntity: AbbreviationEntity) {
        val favoriteItem = abbreviationDao.getFavoriteById(abbreviationEntity.id)
        if (favoriteItem != null) {
            abbreviationDao.delete(favoriteItem)
        }
    }

    override suspend fun clearAbbreviations() {
        abbreviationDao.clearAll()
    }

    override suspend fun toggleFavoriteStatus(abbreviationEntity: AbbreviationEntity) {
        val isFavorite = !abbreviationEntity.isFavorite
        abbreviationEntity.isFavorite = isFavorite
        abbreviationDao.updateFavoriteStatus(abbreviationEntity.id, isFavorite)
    }

    override suspend fun getAbbreviationById(itemId: Int): AbbreviationEntity? {
        return abbreviationDao.getAbbreviationById(itemId)
    }

    override suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        // Implementation to refresh data from JSON files
    }

    override suspend fun getAllAbbreviationsFromJson(context: Context, fileNames: List<String>): List<AbbreviationEntity> {
//        return jsonDataSource.getAllAbbreviationsFromJson(context, fileNames)
        TODO()
    }

    override suspend fun getAllDataFromSqlite(context: Context): List<AbbreviationEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.Abbreviation)
        return items.filterIsInstance<AbbreviationEntity>()
    }
}

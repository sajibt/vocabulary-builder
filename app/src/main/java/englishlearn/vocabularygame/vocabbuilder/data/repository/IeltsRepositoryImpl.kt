package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.IeltsWordDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.IeltsWordEntity

class IeltsRepositoryImpl(
    private val ieltsWordDao: IeltsWordDao,
    private val jsonWordDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource
) : IeltsRepository {

    override suspend fun insertWordItems(wordItems: List<IeltsWordEntity>) {
        ieltsWordDao.insertAll(wordItems)
    }

    override suspend fun getAllWordItems(): List<IeltsWordEntity> {
        return ieltsWordDao.getAll()
    }

    override fun getFavoriteItems(): LiveData<List<IeltsWordEntity>> {
        return ieltsWordDao.getFavoritesLiveData()
    }

    override fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return ieltsWordDao.observeFavoriteStatus(itemId)
    }

    override suspend fun saveFavoriteItems(favoriteItems: List<IeltsWordEntity>) {
        ieltsWordDao.insertAll(favoriteItems)
    }

    override suspend fun addToFavorites(wordItemEntity: IeltsWordEntity) {
        ieltsWordDao.updateFavoriteStatus(wordItemEntity.id, true)
    }

    override suspend fun removeFromFavorites(wordItemEntity: IeltsWordEntity) {
        val favoriteItem = ieltsWordDao.getFavoriteById(wordItemEntity.id)
        if (favoriteItem != null) {
            ieltsWordDao.deleteIeltsWord(favoriteItem)
        }
    }

    override suspend fun clearWordItems() {
        ieltsWordDao.clearAll()
    }

    override suspend fun toggleFavoriteStatus(wordItemEntity: IeltsWordEntity) {
        val isFavorite = !wordItemEntity.isFavorite
        wordItemEntity.isFavorite = isFavorite
        ieltsWordDao.updateFavoriteStatus(wordItemEntity.id, isFavorite)
    }

    override suspend fun getWordItemById(itemId: Int): IeltsWordEntity? {
        return ieltsWordDao.getIeltsWordById(itemId)
    }

    override suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        // Implementation to refresh data from JSON files
    }

    override suspend fun getAllWordItemsFromJson(context: Context, fileNames: List<String>): List<IeltsWordEntity> {
//        return jsonWordDataSource.getAllWordItemsFromJson(context, fileNames)
        TODO()
    }

    override suspend fun getAllDataFromSqlite(context: Context): List<IeltsWordEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.Ielts)
        return items.filterIsInstance<IeltsWordEntity>()
    }


}

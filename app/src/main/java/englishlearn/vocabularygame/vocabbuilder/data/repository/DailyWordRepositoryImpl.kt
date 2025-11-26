package englishlearn.vocabularygame.vocabbuilder.data.repository


import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.DailyWordDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.DailyWordEntity

class DailyWordRepositoryImpl(
    private val ieltsWordDao: DailyWordDao,
    private val jsonWordDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource
) : DailyWordRepository {

    override suspend fun insertWordItems(wordItems: List<DailyWordEntity>) {
        ieltsWordDao.insertAll(wordItems)
    }

    override suspend fun getAllWordItems(): List<DailyWordEntity> {
        return ieltsWordDao.getAll()
    }

    override fun getFavoriteItems(): LiveData<List<DailyWordEntity>> {
        return ieltsWordDao.getFavoritesLiveData()
    }

    override fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return ieltsWordDao.observeFavoriteStatus(itemId)
    }

    override suspend fun saveFavoriteItems(favoriteItems: List<DailyWordEntity>) {
        ieltsWordDao.insertAll(favoriteItems)
    }

    override suspend fun addToFavorites(wordItemEntity: DailyWordEntity) {
        ieltsWordDao.updateFavoriteStatus(wordItemEntity.id, true)
    }

    override suspend fun removeFromFavorites(wordItemEntity: DailyWordEntity) {
        val favoriteItem = ieltsWordDao.getFavoriteById(wordItemEntity.id)
        if (favoriteItem != null) {
            ieltsWordDao.deleteIeltsWord(favoriteItem)
        }
    }

    override suspend fun clearWordItems() {
        ieltsWordDao.clearAll()
    }

    override suspend fun toggleFavoriteStatus(wordItemEntity: DailyWordEntity) {
        val isFavorite = !wordItemEntity.isFavorite
        wordItemEntity.isFavorite = isFavorite
        ieltsWordDao.updateFavoriteStatus(wordItemEntity.id, isFavorite)
    }

    override suspend fun getWordItemById(itemId: Int): DailyWordEntity? {
        return ieltsWordDao.getIeltsWordById(itemId)
    }

    override suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        // Implementation to refresh data from JSON files
    }

    override suspend fun getAllWordItemsFromJson(context: Context, fileNames: List<String>): List<DailyWordEntity> {
//        return jsonWordDataSource.getAllWordItemsFromJson(context, fileNames)
        TODO()
    }

    override suspend fun getAllDataFromSqlite(context: Context): List<DailyWordEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.DailyWord)
        return items.filterIsInstance<DailyWordEntity>()
    }


}

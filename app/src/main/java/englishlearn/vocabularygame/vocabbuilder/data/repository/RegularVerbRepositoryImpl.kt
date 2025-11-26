package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.RegularVerbDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.GreEntity

class RegularVerbRepositoryImpl(
    private val regularVerbDao: RegularVerbDao,
    private val jsonDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource
) : RegularVerbRepository {

    override suspend fun insertAll(regularVerbs: List<GreEntity>) {
        regularVerbDao.insertAll(regularVerbs)
    }

    override suspend fun getAll(): List<GreEntity> {
        return regularVerbDao.getAll()
    }

    override fun getFavoriteItems(): LiveData<List<GreEntity>> {
        return regularVerbDao.getFavoritesLiveData()
    }

    override suspend fun toggleFavoriteStatus(GreEntity: GreEntity) {
        val isFavorite = !GreEntity.isFavorite
        GreEntity.isFavorite = isFavorite
        regularVerbDao.updateFavoriteStatus(GreEntity.id, isFavorite)
    }

    override suspend fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return regularVerbDao.observeFavoriteStatus(itemId)
    }

    override suspend fun saveFavoriteItems(favoriteItems: List<GreEntity>) {
        regularVerbDao.insertAll(favoriteItems)
    }

    // dont need now
    override suspend fun addToFavorites(GreEntity: GreEntity) {
        // Implement adding to favorites
    }

    // dont need bcz you areusign toggle fav only
    override suspend fun removeFromFavorites(GreEntity: GreEntity) {
        TODO("Not yet implemented")
    }


    override suspend fun clearWordItems() {
        regularVerbDao.clearAll()
    }

    override suspend fun getAllFromJson(
        context: Context,
        fileNames: List<String>
    ): List<GreEntity> {
        TODO("Not yet implemented")
    }

    // we are not using json here so dont need this
//    override suspend fun getAllFromJson(context: Context, fileNames: List<String>): List<GreEntity> {
//        return jsonDataSource.getAllRegularVerbsFromJson(context, fileNames)
//    }

    // we nee  to conect the dao with sqlhelper to get all the data from table
    override suspend fun getAllDataFromSqlite(context: Context): List<GreEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.RegularVerb)
        return items.filterIsInstance<GreEntity>()
    }
}

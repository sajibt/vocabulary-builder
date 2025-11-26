package englishlearn.vocabularygame.vocabbuilder.data.repository


import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.IdiomsDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.IdiomsEntity

class IdiomsRepositoryImpl(
    private val wordItemDao: IdiomsDao,
    private val jsonWordDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource

) : IdiomsRepository {

    override suspend fun insertWordItems(wordItems: List<IdiomsEntity>) {
        wordItemDao.insertAll(wordItems)
    }

    override suspend fun getAllWordItems(): List<IdiomsEntity> {
        return wordItemDao.getAll()
    }

    override fun getFavoriteItems(): LiveData<List<IdiomsEntity>> {
        return wordItemDao.getFavoritesLiveData()
    }

    override fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return wordItemDao.observeFavoriteStatus(itemId)
    }

    override suspend fun saveFavoriteItems(favoriteItems: List<IdiomsEntity>) {
        wordItemDao.insertAll(favoriteItems)
    }

    override suspend fun addToFavorites(IdiomsEntity: IdiomsEntity) {
        // Update the isFavorite status of the item to true when adding to favorites
        wordItemDao.updateFavoriteStatus(IdiomsEntity.id, true)
    }

//    override suspend fun removeFromFavorites(IdiomsEntity: IdiomsEntity) {
//        // Update the isFavorite status of the item to false when removing from favorites
//        wordItemDao.updateFavoriteStatus(IdiomsEntity.id, false)
//    }

//    override suspend fun removeFromFavorites(IdiomsEntity: IdiomsEntity) {
//        // Delete the item from the database
//        wordItemDao.deleteWordItem(IdiomsEntity)
//    }


    override suspend fun removeFromFavorites(IdiomsEntity: IdiomsEntity) {
        val favoriteItem = wordItemDao.getFavoriteById(IdiomsEntity.id)
        if (favoriteItem != null) {
            wordItemDao.deleteWordItem(favoriteItem)
        }
    }

//    override suspend fun removeFromFavorites(itemId: Int) {
//        wordItemDao.deleteWordItemById(itemId)
//    }


    override suspend fun clearWordItems() {
        wordItemDao.clearAll() // Assuming 'clearAll' is a method in your DAO to delete all word items
    }

    override suspend fun toggleFavoriteStatus(IdiomsEntity: IdiomsEntity) {
        // Toggle the favorite status of the item
        val isFavorite = !IdiomsEntity.isFavorite
        IdiomsEntity.isFavorite = isFavorite
        // Update the item in the database
        wordItemDao.updateFavoriteStatus(IdiomsEntity.id, isFavorite)
    }

    override suspend fun getWordItemById(itemId: Int): IdiomsEntity? {
        // Query the data source (e.g., Room database) to fetch the IdiomsEntity by its ID
        return wordItemDao.getWordItemById(itemId)
    }

    override suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        TODO("Not yet implemented")
    }

    override suspend fun getAllWordItemsFromJson(
        context: Context,
        fileNames: List<String>
    ): List<IdiomsEntity> {
        TODO()
//        return jsonWordDataSource.getAllWordItemsFromJson(context, fileNames)
    }

    override suspend fun getAllDataFromSqlite(context: Context): List<IdiomsEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.Idioms)
        // Now filter and cast the list to IdiomsEntity
        return items.filterIsInstance<IdiomsEntity>()
    }

//    override suspend fun getAllWordItemsFromSqlite(context: Context): List<IdiomsEntity> {
//        return wordItemDao.getAll()
//    }

}

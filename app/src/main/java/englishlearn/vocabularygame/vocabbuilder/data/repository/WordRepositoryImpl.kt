package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.WordItemDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity

class WordRepositoryImpl(
    private val wordItemDao: WordItemDao,
    private val jsonWordDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource

) : WordRepository {

    override suspend fun insertWordItems(wordItems: List<WordItemEntity>) {
        wordItemDao.insertAll(wordItems)
    }

    override suspend fun getAllWordItems(): List<WordItemEntity> {
        return wordItemDao.getAll()
    }

    override fun getFavoriteItems(): LiveData<List<WordItemEntity>> {
        return wordItemDao.getFavoritesLiveData()
    }

    override fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return wordItemDao.observeFavoriteStatus(itemId)
    }

    override suspend fun saveFavoriteItems(favoriteItems: List<WordItemEntity>) {
        wordItemDao.insertAll(favoriteItems)
    }

    override suspend fun addToFavorites(wordItemEntity: WordItemEntity) {
        // Update the isFavorite status of the item to true when adding to favorites
        wordItemDao.updateFavoriteStatus(wordItemEntity.id, true)
    }

//    override suspend fun removeFromFavorites(wordItemEntity: WordItemEntity) {
//        // Update the isFavorite status of the item to false when removing from favorites
//        wordItemDao.updateFavoriteStatus(wordItemEntity.id, false)
//    }

//    override suspend fun removeFromFavorites(wordItemEntity: WordItemEntity) {
//        // Delete the item from the database
//        wordItemDao.deleteWordItem(wordItemEntity)
//    }


    override suspend fun removeFromFavorites(wordItemEntity: WordItemEntity) {
        val favoriteItem = wordItemDao.getFavoriteById(wordItemEntity.id)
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

    override suspend fun toggleFavoriteStatus(wordItemEntity: WordItemEntity) {
        // Toggle the favorite status of the item
        val isFavorite = !wordItemEntity.isFavorite
        wordItemEntity.isFavorite = isFavorite
        // Update the item in the database
        wordItemDao.updateFavoriteStatus(wordItemEntity.id, isFavorite)
    }

    override suspend fun getWordItemById(itemId: Int): WordItemEntity? {
        // Query the data source (e.g., Room database) to fetch the WordItemEntity by its ID
        return wordItemDao.getWordItemById(itemId)
    }

    override suspend fun refreshDataFromJson(context: Context, fileNames: List<String>) {
        TODO("Not yet implemented")
    }

    override suspend fun getAllWordItemsFromJson(
        context: Context,
        fileNames: List<String>
    ): List<WordItemEntity> {
        return jsonWordDataSource.getAllWordItemsFromJson(context, fileNames)
    }

    override suspend fun getAllDataFromSqlite(context: Context): List<WordItemEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.WordItem)
        // Now filter and cast the list to WordItemEntity
        return items.filterIsInstance<WordItemEntity>()
    }

//    override suspend fun getAllWordItemsFromSqlite(context: Context): List<WordItemEntity> {
//        return wordItemDao.getAll()
//    }

}

package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.dao.VerbConjugationDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.JsonDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteDataSource
import englishlearn.vocabularygame.vocabbuilder.data.datasource.SqliteItemType
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity

class VerbConjugationRepositoryImpl(
    private val verbConjugationDao: VerbConjugationDao,
    private val jsonDataSource: JsonDataSource,
    private val sqliteDataSource: SqliteDataSource
) : VerbConjugationRepository {

    // Function to insert a list of verb conjugations into the database
    override suspend fun insertAll(verbConjugations: List<VerbConjugationEntity>) {
        verbConjugationDao.insertAll(verbConjugations)
    }

    // Function to get all verb conjugations from the database
    override suspend fun getAll(): List<VerbConjugationEntity> {
        return verbConjugationDao.getAll()
    }

    // Function to fetch verb conjugations from JSON files
    override suspend fun getAllFromJson(context: Context, fileNames: List<String>): List<VerbConjugationEntity> {
        return jsonDataSource.getAllVerbConjugationsFromJson(context, fileNames)
    }

    // Function to fetch all verb conjugations from the SQLite database
    override suspend fun getAllDataFromSqlite(context: Context): List<VerbConjugationEntity> {
        val items = sqliteDataSource.getAllItemsFromSqlite(context, SqliteItemType.VerbConjugation)
        return items.filterIsInstance<VerbConjugationEntity>()
    }

    override suspend fun clearWordItems() {
        verbConjugationDao.clearAll()
    }


    // Function to get all favorite verb conjugations
    override fun getFavoriteItems(): LiveData<List<VerbConjugationEntity>> {
        return verbConjugationDao.getFavoritesLiveData()
    }



    // Function to toggle the favorite status of a verb conjugation
    override suspend fun toggleFavoriteStatus(verbConjugationEntity: VerbConjugationEntity) {
        // Implement toggling favorite status
        val isFavorite = !verbConjugationEntity.isFavorite
        verbConjugationEntity.isFavorite = isFavorite
        // Update the item in the database
        verbConjugationDao.updateFavoriteStatus(verbConjugationEntity.id, isFavorite)
    }

//    override suspend fun getVerbConjugationById(itemId: Int): VerbConjugationEntity? {
//        TODO("Not yet implemented")
//    }


    // Function to observe the favorite status of a verb conjugation
    override suspend fun observeFavoriteStatus(itemId: Int): LiveData<Boolean> {
        return verbConjugationDao.observeFavoriteStatus(itemId)
    }

    // Function to save favorite items
    override suspend fun saveFavoriteItems(favoriteItems: List<VerbConjugationEntity>) {
        // Implement saving favorite items
        verbConjugationDao.insertAll(favoriteItems)

    }

    // Function to add a verb conjugation to favorites
    override suspend fun addToFavorites(verbConjugationEntity: VerbConjugationEntity) {
        // Implement adding to favorites
    }



    // Function to remove a verb conjugation from favorites
    override suspend fun removeFromFavorites(verbConjugationEntity: VerbConjugationEntity) {
        // Implement removing from favorites
        val favoriteItem = verbConjugationDao.getFavoriteById(verbConjugationEntity.id)
        if (favoriteItem != null) {
            verbConjugationDao.deleteWordItem(favoriteItem)
        }
    }

}

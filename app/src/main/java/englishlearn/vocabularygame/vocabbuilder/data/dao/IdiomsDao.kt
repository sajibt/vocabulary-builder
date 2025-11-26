package englishlearn.vocabularygame.vocabbuilder.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.IdiomsEntity

@Dao
interface IdiomsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(wordItems: List<IdiomsEntity>)

    @Query("SELECT * FROM idioms")
    suspend fun getAll(): List<IdiomsEntity>

    @Query("UPDATE idioms SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM idioms WHERE isFavorite = 1")
    suspend fun getFavorites(): List<IdiomsEntity>

    @Query("SELECT * FROM idioms WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<IdiomsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wordItem: IdiomsEntity)

    @Query("SELECT * FROM idioms WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): IdiomsEntity?

    @Delete
    suspend fun delete(wordItem: IdiomsEntity)

    @Delete
    suspend fun deleteWordItem(wordItem: IdiomsEntity)

    // New method to delete a IdiomsEntity by ID
    @Query("DELETE FROM idioms WHERE id = :id")
    suspend fun deleteWordItemById(id: Int)


    // Method to observe the favorite status of a specific item by ID
    @Query("SELECT isFavorite FROM idioms WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>

    @Query("DELETE FROM idioms")
    suspend fun clearAll()

    @Query("SELECT * FROM idioms WHERE id = :id")
    suspend fun getWordItemById(id: Int): IdiomsEntity?


}

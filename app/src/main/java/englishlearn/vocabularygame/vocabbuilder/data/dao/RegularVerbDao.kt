package englishlearn.vocabularygame.vocabbuilder.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.GreEntity

@Dao
interface RegularVerbDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(regularVerbs: List<GreEntity>)

    @Query("SELECT * FROM gre_words")
    suspend fun getAll(): List<GreEntity>

    @Query("UPDATE gre_words SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM gre_words WHERE isFavorite = 1")
    suspend fun getFavorites(): List<GreEntity>

    @Query("SELECT * FROM gre_words WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<GreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(regularVerb: GreEntity)

    @Query("SELECT * FROM gre_words WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): GreEntity?

    @Delete
    suspend fun delete(regularVerb: GreEntity)

    // New method to delete a GreEntity by ID
    @Query("DELETE FROM gre_words WHERE id = :id")
    suspend fun deleteRegularVerbById(id: Int)

    // Method to observe the favorite status of a specific item by ID
    @Query("SELECT isFavorite FROM gre_words WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>

    @Query("DELETE FROM gre_words")
    suspend fun clearAll()

    @Query("SELECT * FROM gre_words WHERE id = :id")
    suspend fun getRegularVerbById(id: Int): GreEntity?
}

package englishlearn.vocabularygame.vocabbuilder.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.ProverbEntity

@Dao
interface ProverbDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(proverbs: List<ProverbEntity>)

    @Query("SELECT * FROM proverbs")
    suspend fun getAll(): List<ProverbEntity>

    @Query("UPDATE proverbs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM proverbs WHERE isFavorite = 1")
    suspend fun getFavorites(): List<ProverbEntity>

    @Query("SELECT * FROM proverbs WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<ProverbEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(proverb: ProverbEntity)

    @Query("SELECT * FROM proverbs WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): ProverbEntity?

    @Delete
    suspend fun delete(proverb: ProverbEntity)

    // New method to delete a ProverbEntity by ID
    @Query("DELETE FROM proverbs WHERE id = :id")
    suspend fun deleteProverbById(id: Int)

    // Method to observe the favorite status of a specific item by ID
    @Query("SELECT isFavorite FROM proverbs WHERE id = :proverbId")
    fun observeFavoriteStatus(proverbId: Int): LiveData<Boolean>

    @Query("DELETE FROM proverbs")
    suspend fun clearAll()

    @Query("SELECT * FROM proverbs WHERE id = :id")
    suspend fun getProverbById(id: Int): ProverbEntity?
}

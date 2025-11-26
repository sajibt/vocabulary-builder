package englishlearn.vocabularygame.vocabbuilder.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity

@Dao
interface VerbConjugationDao {
    // Inserts a list of verb conjugations into the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(verbConjugations: List<VerbConjugationEntity>)

    // Retrieves all verb conjugations from the database
    @Query("SELECT * FROM VerbConjugations")
    suspend fun getAll(): List<VerbConjugationEntity>

    // Retrieves favorite verb conjugations from the database
    @Query("SELECT * FROM VerbConjugations WHERE isFavorite = 1")
    suspend fun getFavorites(): List<VerbConjugationEntity>

    // get favorites by id
    @Query("SELECT * FROM VerbConjugations WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): VerbConjugationEntity?


    @Delete
    suspend fun deleteWordItem(wordItem: VerbConjugationEntity)

    @Query("DELETE FROM VerbConjugations")
    suspend fun clearAll()

    // Retrieves a LiveData of favorite verb conjugations from the database
    @Query("SELECT * FROM VerbConjugations WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<VerbConjugationEntity>>

    // Updates the favorite status of a verb conjugation in the database
    @Query("UPDATE VerbConjugations SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    // Method to observe the favorite status of a specific item by ID
    @Query("SELECT isFavorite FROM VerbConjugations WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>


}

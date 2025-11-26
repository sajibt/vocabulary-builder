package englishlearn.vocabularygame.vocabbuilder.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity

@Dao
interface WordItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(wordItems: List<WordItemEntity>)

    @Query("SELECT * FROM words")
    suspend fun getAll(): List<WordItemEntity>

    @Query("UPDATE words SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM words WHERE isFavorite = 1")
    suspend fun getFavorites(): List<WordItemEntity>

    @Query("SELECT * FROM words WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<WordItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wordItem: WordItemEntity)

    @Query("SELECT * FROM words WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): WordItemEntity?

    @Delete
    suspend fun delete(wordItem: WordItemEntity)

    @Delete
    suspend fun deleteWordItem(wordItem: WordItemEntity)

    // New method to delete a WordItemEntity by ID
    @Query("DELETE FROM words WHERE id = :id")
    suspend fun deleteWordItemById(id: Int)


    // Method to observe the favorite status of a specific item by ID
    @Query("SELECT isFavorite FROM words WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>

    @Query("DELETE FROM words")
    suspend fun clearAll()

    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getWordItemById(id: Int): WordItemEntity?


}

package englishlearn.vocabularygame.vocabbuilder.data.dao


import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.AbbreviationEntity

@Dao
interface AbbreviationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(abbreviations: List<AbbreviationEntity>)

    @Query("SELECT * FROM abbreviations")
    suspend fun getAll(): List<AbbreviationEntity>

    @Query("UPDATE abbreviations SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM abbreviations WHERE isFavorite = 1")
    suspend fun getFavorites(): List<AbbreviationEntity>

    @Query("SELECT * FROM abbreviations WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<AbbreviationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(abbreviation: AbbreviationEntity)

    @Query("SELECT * FROM abbreviations WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): AbbreviationEntity?

    @Delete
    suspend fun delete(abbreviation: AbbreviationEntity)

    @Delete
    suspend fun deleteAbbreviation(abbreviation: AbbreviationEntity)

    @Query("DELETE FROM abbreviations WHERE id = :id")
    suspend fun deleteAbbreviationById(id: Int)

    @Query("SELECT isFavorite FROM abbreviations WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>

    @Query("DELETE FROM abbreviations")
    suspend fun clearAll()

    @Query("SELECT * FROM abbreviations WHERE id = :id")
    suspend fun getAbbreviationById(id: Int): AbbreviationEntity?
}

package englishlearn.vocabularygame.vocabbuilder.data.dao


import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.DailyWordEntity

@Dao
interface DailyWordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dailywords: List<DailyWordEntity>)

    @Query("SELECT * FROM dailywords")
    suspend fun getAll(): List<DailyWordEntity>

    @Query("UPDATE dailywords SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM dailywords WHERE isFavorite = 1")
    suspend fun getFavorites(): List<DailyWordEntity>

    @Query("SELECT * FROM dailywords WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<DailyWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ieltsWord: DailyWordEntity)

    @Query("SELECT * FROM dailywords WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): DailyWordEntity?

    @Delete
    suspend fun delete(ieltsWord: DailyWordEntity)

    @Delete
    suspend fun deleteIeltsWord(ieltsWord: DailyWordEntity)

    @Query("DELETE FROM dailywords WHERE id = :id")
    suspend fun deleteIeltsWordById(id: Int)

    @Query("SELECT isFavorite FROM dailywords WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>

    @Query("DELETE FROM dailywords")
    suspend fun clearAll()

    @Query("SELECT * FROM dailywords WHERE id = :id")
    suspend fun getIeltsWordById(id: Int): DailyWordEntity?

}

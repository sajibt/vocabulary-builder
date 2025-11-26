package englishlearn.vocabularygame.vocabbuilder.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import englishlearn.vocabularygame.vocabbuilder.data.entities.IeltsWordEntity

@Dao
interface IeltsWordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ieltsWords: List<IeltsWordEntity>)

    @Query("SELECT * FROM ieltswords")
    suspend fun getAll(): List<IeltsWordEntity>

    @Query("UPDATE ieltswords SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("SELECT * FROM ieltswords WHERE isFavorite = 1")
    suspend fun getFavorites(): List<IeltsWordEntity>

    @Query("SELECT * FROM ieltswords WHERE isFavorite = 1")
    fun getFavoritesLiveData(): LiveData<List<IeltsWordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ieltsWord: IeltsWordEntity)

    @Query("SELECT * FROM ieltswords WHERE id = :id AND isFavorite = 1")
    suspend fun getFavoriteById(id: Int): IeltsWordEntity?

    @Delete
    suspend fun delete(ieltsWord: IeltsWordEntity)

    @Delete
    suspend fun deleteIeltsWord(ieltsWord: IeltsWordEntity)

    @Query("DELETE FROM ieltswords WHERE id = :id")
    suspend fun deleteIeltsWordById(id: Int)

    @Query("SELECT isFavorite FROM ieltswords WHERE id = :itemId")
    fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>

    @Query("DELETE FROM ieltswords")
    suspend fun clearAll()

    @Query("SELECT * FROM ieltswords WHERE id = :id")
    suspend fun getIeltsWordById(id: Int): IeltsWordEntity?

}
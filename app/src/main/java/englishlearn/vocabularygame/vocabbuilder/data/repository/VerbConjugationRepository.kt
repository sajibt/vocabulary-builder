package englishlearn.vocabularygame.vocabbuilder.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity

interface VerbConjugationRepository {
    suspend fun insertAll(verbConjugations: List<VerbConjugationEntity>)
    suspend fun getAll(): List<VerbConjugationEntity>


    // New functions for handling JSON and SQLite data sources
    suspend fun getAllFromJson(context: Context, fileNames: List<String>): List<VerbConjugationEntity>
    suspend fun getAllDataFromSqlite(context: Context): List<VerbConjugationEntity>

    // Method to clear all word items from the database
    suspend fun clearWordItems()

    // Functions for favorite items
    fun getFavoriteItems(): LiveData<List<VerbConjugationEntity>>
    suspend fun observeFavoriteStatus(itemId: Int): LiveData<Boolean>
    suspend fun saveFavoriteItems(favoriteItems: List<VerbConjugationEntity>)
    suspend fun addToFavorites(verbConjugationEntity: VerbConjugationEntity)
    suspend fun removeFromFavorites(verbConjugationEntity: VerbConjugationEntity)

    // Method to toggle favorite status of a verb conjugation item
    suspend fun toggleFavoriteStatus(verbConjugationEntity: VerbConjugationEntity)


//    suspend fun getVerbConjugationById(itemId: Int): VerbConjugationEntity?
}

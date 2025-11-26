package englishlearn.vocabularygame.vocabbuilder.data.datasource

import android.content.Context
import englishlearn.vocabularygame.vocabbuilder.data.database.AppDatabase
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity

sealed class SqliteItemType {
    data object WordItem : SqliteItemType()
    data object VerbConjugation : SqliteItemType()
    data object RegularVerb : SqliteItemType()
    data object Idioms : SqliteItemType()
    data object Proverbs : SqliteItemType()
    data object Ielts : SqliteItemType()
    data object Abbreviation : SqliteItemType()
    data object DailyWord : SqliteItemType()
}

class SqliteDataSource(private val database: AppDatabase) {

    suspend fun getAllItemsFromSqlite(context: Context, type: SqliteItemType): List<Any> {
        return when (type) {
            is SqliteItemType.WordItem -> database.wordItemDao()
                .getAll() // get the data for words table
            is SqliteItemType.VerbConjugation -> database.verbConjugationDao()
                .getAll() // get the data for verb table
            is SqliteItemType.RegularVerb -> database.regularVerbDao()
                .getAll() // Handle regularvarb case
            is SqliteItemType.Idioms -> database.idiomsDao().getAll()
            is SqliteItemType.Proverbs -> database.proverbDao().getAll()
            is SqliteItemType.Ielts -> database.ieltsDao().getAll()
            is SqliteItemType.Abbreviation -> database.abbreviationDao().getAll()
            is SqliteItemType.DailyWord -> database.dailyWordDao().getAll()
        }
    }
}


class SqliteDataSourceOld(private val database: AppDatabase) {

    // get data from sql
    suspend fun getAllWordItemsFromSqlite(context: Context): List<WordItemEntity> {
        return database.wordItemDao().getAll()
    }

    // get verb data from sql
    suspend fun getAllVerbConjugationsFromSqlite(context: Context): List<VerbConjugationEntity> {
        return database.verbConjugationDao().getAll()
    }
}
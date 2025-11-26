package  englishlearn.vocabularygame.vocabbuilder.data.database


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import englishlearn.vocabularygame.vocabbuilder.data.dao.AbbreviationDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.DailyWordDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.IdiomsDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.IeltsWordDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.ProverbDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.RegularVerbDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.VerbConjugationDao
import englishlearn.vocabularygame.vocabbuilder.data.dao.WordItemDao
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.AbbreviationEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.DailyWordEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.IdiomsEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.IeltsWordEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.ProverbEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.GreEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity

@Database(
    entities = [
        WordItemEntity::class,
        VerbConjugationEntity::class,
        GreEntity::class,
        IdiomsEntity::class,
        ProverbEntity::class,
        IeltsWordEntity::class,
        AbbreviationEntity::class,
    DailyWordEntity::class

    ],
    version = 3
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordItemDao(): WordItemDao
    abstract fun verbConjugationDao(): VerbConjugationDao
    abstract fun regularVerbDao(): RegularVerbDao
    abstract fun idiomsDao(): IdiomsDao
    abstract fun proverbDao(): ProverbDao
    abstract fun ieltsDao(): IeltsWordDao
    abstract fun abbreviationDao(): AbbreviationDao
    abstract fun dailyWordDao(): DailyWordDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private const val MAIN_DB = "dict.db"
        private const val DATABASE_NAME = "mowsajib10.db"


        fun getInstance(context: Context, dataSourceType: DataSourceType): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val databaseName = when (dataSourceType) {
                    DataSourceType.JSON -> "mowsajib"
                    DataSourceType.SQLITE -> DATABASE_NAME
                }

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    databaseName
                )
                    .apply {
                        if (dataSourceType == DataSourceType.SQLITE) {
                            createFromAsset(MAIN_DB)
                        }

                    }
//                    .fallbackToDestructiveMigration()
//                    .addMigrations(MIGRATION_1_2)

                    .build()

                INSTANCE = instance
                instance
            }
        }

    }
}


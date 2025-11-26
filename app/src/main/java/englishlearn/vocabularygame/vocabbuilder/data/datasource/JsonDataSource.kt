package englishlearn.vocabularygame.vocabbuilder.data.datasource

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

class JsonDataSource {

    suspend fun getAllWordItemsFromJson(context: Context, fileNames: List<String>): List<WordItemEntity> {
        return withContext(Dispatchers.IO) {
            val gson = Gson()
            val wordItems = mutableListOf<WordItemEntity>()
            fileNames.forEach { fileName ->
                context.assets.open(fileName).use { inputStream ->
                    val reader = InputStreamReader(inputStream)
                    val listType = object : TypeToken<List<WordItemEntity>>() {}.type
                    val wordList: List<WordItemEntity> = gson.fromJson(reader, listType)
                    wordItems.addAll(wordList)
                }
            }
            return@withContext wordItems
        }
    }

    suspend fun getAllVerbConjugationsFromJson(
        context: Context,
        fileNames: List<String>
    ): List<VerbConjugationEntity> {
        return withContext(Dispatchers.IO) {
            val gson = Gson()
            val verbConjugations = mutableListOf<VerbConjugationEntity>()
            fileNames.forEach { fileName ->
                context.assets.open(fileName).use { inputStream ->
                    val reader = InputStreamReader(inputStream)
                    val listType = object : TypeToken<List<VerbConjugationEntity>>() {}.type
                    val verbConjugationList: List<VerbConjugationEntity> =
                        gson.fromJson(reader, listType)
                    verbConjugations.addAll(verbConjugationList)
                }
            }
            return@withContext verbConjugations
        }
    }


}

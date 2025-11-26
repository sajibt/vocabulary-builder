package englishlearn.vocabularygame.vocabbuilder.data.remote

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import englishlearn.vocabularygame.vocabbuilder.models.games.CategoryPair
import englishlearn.vocabularygame.vocabbuilder.models.games.WordPairs
import java.io.IOException

class WordPairsRepository {
    fun getWordsFromJson(context: Context): WordPairs? {
        return try {
            val inputStream = context.assets.open("games/wordpair.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            Log.d("Repository", "JSON Data: $json")

            Gson().fromJson(json, WordPairs::class.java)
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            Log.e("Repository", "Error reading JSON file: ${ioException.message}", ioException)
            null
        }
    }

    fun getCategoriesFromJson(context: Context): List<CategoryPair> {
        return try {
            val inputStream = context.assets.open("games/wordpair.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            Log.d("Repository", "JSON Data: $json")

            val response = Gson().fromJson(json, WordPairs::class.java)
            response.categories
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            Log.e("Repository", "Error reading JSON file: ${ioException.message}", ioException)
            emptyList()
        }
    }



}

package englishlearn.vocabularygame.vocabbuilder.data.remote

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import englishlearn.vocabularygame.vocabbuilder.data.model.Category
import englishlearn.vocabularygame.vocabbuilder.data.model.WordScramble
import java.io.IOException

class Repository {
    private val apiService: ApiService = ApiClient.create()

//    suspend fun getWords(): List<WordScramble> {
//        return apiService.getWords()
//    }


    fun getWordsFromJson(context: Context): WordScramble? {
        return try {
            val inputStream = context.assets.open("games/ws.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            Log.d("Repository", "JSON Data: $json")

            Gson().fromJson(json, WordScramble::class.java)
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            Log.e("Repository", "Error reading JSON file: ${ioException.message}", ioException)
            null
        }
    }


    fun getCategoriesFromJson(context: Context): List<Category> {
        return try {
            val inputStream = context.assets.open("games/ws.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            Log.d("Repository", "JSON Data: $json")

            val response = Gson().fromJson(json, WordScramble::class.java)
            response.categories
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            Log.e("Repository", "Error reading JSON file: ${ioException.message}", ioException)
            emptyList()
        }
    }

}


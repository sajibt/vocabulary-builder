package englishlearn.vocabularygame.vocabbuilder.utils

import android.content.Context
import android.content.res.AssetManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import englishlearn.vocabularygame.vocabbuilder.models.WordList
import englishlearn.vocabularygame.vocabbuilder.models.database.VerbList
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLesson
import englishlearn.vocabularygame.vocabbuilder.models.quiz.GrammarQuiz
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LoadData {

//    fun getWordsData(context: Context): WordList? {
//        val locale = LoadSettings.getLocale(context)
//        val jsonString = context.assets.readFile("$locale/words.json")
//        return Gson().fromJson(jsonString, WordList::class.java)
//    }

    fun getWordsData(context: Context, fileNames: List<String>): List<WordList> {
        val locale = LoadSettings.getLocale(context)
        val wordLists = mutableListOf<WordList>()

        for (fileName in fileNames) {
            val jsonString = context.assets.readFile("$locale/$fileName")
            val wordList = Gson().fromJson(jsonString, WordList::class.java)
            wordLists.add(wordList)
        }

        return wordLists
    }


    // Function to asynchronously fetch data from JSON files
    suspend fun getWordsDataC(context: Context, fileNames: List<String>): List<WordList> =
        withContext(Dispatchers.IO) {
            val locale = LoadSettings.getLocale(context)
            val wordLists = mutableListOf<WordList>()

            for (fileName in fileNames) {
                val jsonString = context.assets.readFileAsync("$locale/$fileName")
                val wordList = Gson().fromJson(jsonString, WordList::class.java)
                wordLists.add(wordList)
            }

            return@withContext wordLists
        }

    // for verb json data fetching main source file
    suspend fun getVerbsDataV(context: Context, fileNames: List<String>): List<VerbList> =
        withContext(Dispatchers.IO) {
            val verbLists = mutableListOf<VerbList>()

            for (fileName in fileNames) {
                val jsonString = context.assets.readFileAsync("$fileName")
                val verbList = Gson().fromJson(jsonString, VerbList::class.java)
                verbLists.add(verbList)
            }

            return@withContext verbLists
        }






    // Extension function to asynchronously read file content
    suspend fun AssetManager.readFileAsync(fileName: String): String = withContext(Dispatchers.IO) {
        return@withContext open(fileName).use {
            it.bufferedReader().use { reader ->
                reader.readText()
            }
        }
    }

    fun getGrammarLessonData(context: Context): GrammarLesson? {
        val locale = LoadSettings.getLocale(context)
        val jsonString = context.assets.readFile("$locale/parts_of_speech.json")
        return Gson().fromJson(jsonString, GrammarLesson::class.java)
    }


    //fetch categories
    fun getCategories(context: Context): List<Category>? {
        val gm = LoadSettings.getGrammarFolderName(context)
        val jsonString = context.assets.readFile("$gm/categories.json")
        return Gson().fromJson(jsonString, object : TypeToken<List<Category>>() {}.type)
    }


    fun getGrammarQuizData(context: Context, locale: String): GrammarQuiz? {
        val jsonString = context.assets.readFile("$locale/grammar_quiz.json")
        return Gson().fromJson(jsonString, GrammarQuiz::class.java)
    }


    //idioms quiz
    fun getIdiomsQuizData(context: Context, locale: String): GrammarQuiz? {
        val jsonString = context.assets.readFile("$locale/idioms.json")
        return Gson().fromJson(jsonString, GrammarQuiz::class.java)
    }


    //verbs quiz
    fun getVerbsQuizData(context: Context, locale: String): GrammarQuiz? {
        val jsonString = context.assets.readFile("$locale/verbs.json")
        return Gson().fromJson(jsonString, GrammarQuiz::class.java)
    }


    private fun AssetManager.readFile(fileName: String) = open(fileName)
        .bufferedReader()
        .use { it.readText() }
}

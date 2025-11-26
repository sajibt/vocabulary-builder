package englishlearn.vocabularygame.vocabbuilder.ui.viewmodel

//import android.util.Log
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import englishlearn.grammar.verbphraseidioms.data.model.WordScramble
//import englishlearn.grammar.verbphraseidioms.data.remote.Repository
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//
//class WordScrambleViewModel(private val repository: Repository) : ViewModel() {
//
//    private val _words = MutableLiveData<List<WordScramble>>()
//    val words: LiveData<List<WordScramble>> = _words
//
//    private val _errorMessage = MutableLiveData<String>()
//    val errorMessage: LiveData<String> = _errorMessage
//
//    // Cache for fetched data
//    private var cachedWords: List<WordScramble>? = null
//
//    init {
//        // Fetch data from API only once when ViewModel is created
//        fetchWords()
//    }
//
//    fun fetchWords() {
//        viewModelScope.launch {
//            try {
//                // Fetch data only if not already cached
//                if (cachedWords == null) {
//                    val wordsFromApi = fetchWordsFromApi()
//                    cachedWords = wordsFromApi
//                    _words.value = wordsFromApi
//                    Log.d("WordScrambleViewModel", "Words from API: $wordsFromApi")
//                } else {
//                    // Use cached data
//                    _words.value = cachedWords!!
//                    Log.d("WordScrambleViewModel", "Using cached words: $cachedWords")
//                }
//            } catch (e: Exception) {
//                // Handle errors
//                Log.e("WordScrambleViewModel", "Error fetching words: ${e.message}", e)
//            }
//        }
//    }
//
//    private suspend fun fetchWordsFromApi(): List<WordScramble> {
//        return withContext(Dispatchers.IO) {
//            repository.getWords()
//        }
//    }
//    private fun handleError(error: Throwable) {
//        // Handle different types of errors, e.g., network errors, API errors
//        _errorMessage.value = "Error occurred: ${error.message}"
//    }
//}


import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import englishlearn.vocabularygame.vocabbuilder.data.model.Category
import englishlearn.vocabularygame.vocabbuilder.data.model.WordScramble
import englishlearn.vocabularygame.vocabbuilder.data.remote.Repository

class WordScrambleViewModel(private val repository: Repository): ViewModel() {

    private val _wordScramble = MutableLiveData<WordScramble>()
    val wordScramble: LiveData<WordScramble> = _wordScramble

    private val _categories = MutableLiveData<List<Category>>()
    val categories: LiveData<List<Category>> = _categories

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage


    fun fetchWordScrambleFromLocal(context: Context) {
        try {
            val wordScrambleFromJson = repository.getWordsFromJson(context)
            _wordScramble.value = wordScrambleFromJson!!
        } catch (e: Exception) {
            _errorMessage.value = "Error fetching Word Scramble data: ${e.message}"
        }
    }

    //fetch categories
    fun fetchCategoriesFromLocal(context: Context) {
        try {
            val categoriesFromJson = repository.getCategoriesFromJson(context) // Update LiveData with the fetched categories
            _categories.value = categoriesFromJson
        } catch (e: Exception) {
            // Handle errors
            _errorMessage.value = "Error fetching categories: ${e.message}"
        }
    }


}

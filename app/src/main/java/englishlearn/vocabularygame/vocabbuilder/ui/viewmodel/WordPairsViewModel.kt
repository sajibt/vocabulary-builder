package englishlearn.vocabularygame.vocabbuilder.ui.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import englishlearn.vocabularygame.vocabbuilder.models.games.CategoryPair
import englishlearn.vocabularygame.vocabbuilder.models.games.WordPairs
import englishlearn.vocabularygame.vocabbuilder.data.remote.WordPairsRepository

class WordPairsViewModel(private val repository: WordPairsRepository) : ViewModel() {

    private val _wordPairs = MutableLiveData<WordPairs>()
    val wordPairs: LiveData<WordPairs> = _wordPairs

    private val _categories = MutableLiveData<List<CategoryPair>>()
    val categories: LiveData<List<CategoryPair>> = _categories

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun fetchWordPairsFromLocal(context: Context) {
        try {
            val wordPairsFromJson = repository.getWordsFromJson(context)
            _wordPairs.value = wordPairsFromJson!!
        } catch (e: Exception) {
            _errorMessage.value = "Error fetching Word Pairs data: ${e.message}"
        }
    }

    fun fetchCategoriesFromLocal(context: Context) {
        try {
            val categoriesFromJson = repository.getCategoriesFromJson(context)
            _categories.value = categoriesFromJson
        } catch (e: Exception) {
            _errorMessage.value = "Error fetching categories: ${e.message}"
        }
    }
}

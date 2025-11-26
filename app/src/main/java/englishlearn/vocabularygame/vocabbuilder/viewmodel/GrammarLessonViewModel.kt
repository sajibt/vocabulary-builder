package englishlearn.vocabularygame.vocabbuilder.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLesson
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLessonItem
import englishlearn.vocabularygame.vocabbuilder.utils.LoadData

class GrammarLessonViewModel : ViewModel() {
    private val _grammarLessonListLiveData: MutableLiveData<GrammarLesson> = MutableLiveData()
    val grammarLessonListLiveData: LiveData<GrammarLesson> = _grammarLessonListLiveData


    private var cachedGrammarLesson: GrammarLesson? = null

//    // Load data and expose through LiveData
//    fun loadGrammarLessonData(context: Context) {
//        val grammarLessonData = LoadData.getGrammarLessonData(context)
//        grammarLessonData?.let {
//            _grammarLessonListLiveData.value = it
//        }
//    }


    // Method to load data and cache it if needed
//    fun loadGrammarLessonData(context: Context, forceRefresh: Boolean = false) {
//        if (cachedGrammarLesson == null || forceRefresh) {
//            val grammarLessonData = LoadData.getGrammarLessonData(context)
//            grammarLessonData?.let {
//                cachedGrammarLesson = it
//                _grammarLessonListLiveData.value = it
//            }
//        }
//    }

    fun loadGrammarLessonData(context: Context, forceRefresh: Boolean = false) {
        if (cachedGrammarLesson != null && !forceRefresh) {
            // Use cached data
            _grammarLessonListLiveData.value = cachedGrammarLesson!!

        } else {
            // Fetch data from source
            val grammarLessonData = LoadData.getGrammarLessonData(context)
            grammarLessonData?.let {
                cachedGrammarLesson = it
                _grammarLessonListLiveData.value = it
            }
        }
    }


    fun getGrammarLessonItem(position: Int): GrammarLessonItem? {
        return _grammarLessonListLiveData.value?.grammarLessons?.getOrNull(position)
    }



    // Method to update the LiveData with a new GrammarLesson
    fun updateGrammarLessonList(grammarLesson: GrammarLesson) {
        _grammarLessonListLiveData.value = grammarLesson
        Log.d("ViewModel", "Updated grammar lesson data: $grammarLesson")
    }
}


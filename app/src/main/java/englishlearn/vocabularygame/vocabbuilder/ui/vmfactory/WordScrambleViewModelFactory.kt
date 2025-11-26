package englishlearn.vocabularygame.vocabbuilder.ui.vmfactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import englishlearn.vocabularygame.vocabbuilder.data.remote.Repository
import englishlearn.vocabularygame.vocabbuilder.data.remote.WordPairsRepository
import englishlearn.vocabularygame.vocabbuilder.ui.viewmodel.WordPairsViewModel
import englishlearn.vocabularygame.vocabbuilder.ui.viewmodel.WordScrambleViewModel

//class WordScrambleViewModelFactory(private val repository: Repository) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(WordScrambleViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return WordScrambleViewModel(repository) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}


class WordScrambleViewModelFactory(private val repository: Repository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WordScrambleViewModel::class.java)) {
            return WordScrambleViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class WordPairsViewModelFactory(private val repository: WordPairsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WordPairsViewModel::class.java)) {
            return WordPairsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

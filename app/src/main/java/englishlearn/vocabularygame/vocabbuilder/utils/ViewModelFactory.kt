package englishlearn.vocabularygame.vocabbuilder.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import englishlearn.vocabularygame.vocabbuilder.data.repository.AbbreviationRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.DailyWordRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.IdiomsRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.IeltsRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.ProverbRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.RegularVerbRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.VerbConjugationRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.data.repository.WordRepositoryImpl
import englishlearn.vocabularygame.vocabbuilder.viewmodel.AbbreviationViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.DailyWordViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.IdiomsViewmodel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.IeltsWordViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.ProverbViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.GreViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.VerbConjugationViewModel
import englishlearn.vocabularygame.vocabbuilder.viewmodel.WordVm

class ViewModelFactory(
    private val wordRepository: WordRepositoryImpl,
    private val verbConjugationRepository: VerbConjugationRepositoryImpl,
    private val regularVerbRepository: RegularVerbRepositoryImpl,
    private val idiomsRepository: IdiomsRepositoryImpl,
    private val proverbRepository: ProverbRepositoryImpl,
    private val ieltsRepository: IeltsRepositoryImpl,
    private val abbreviationRepository: AbbreviationRepositoryImpl,
    private val dailyWordRepository: DailyWordRepositoryImpl

) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(WordVm::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                WordVm(wordRepository) as T
            }

            modelClass.isAssignableFrom(VerbConjugationViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                VerbConjugationViewModel(verbConjugationRepository) as T
            }

            modelClass.isAssignableFrom(GreViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                GreViewModel(regularVerbRepository) as T
            }

            modelClass.isAssignableFrom(IdiomsViewmodel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                IdiomsViewmodel(idiomsRepository) as T
            }

            modelClass.isAssignableFrom(ProverbViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ProverbViewModel(proverbRepository) as T
            }

            modelClass.isAssignableFrom(IeltsWordViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                IeltsWordViewModel(ieltsRepository) as T
            }

            modelClass.isAssignableFrom(AbbreviationViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                AbbreviationViewModel(abbreviationRepository) as T
            }

            modelClass.isAssignableFrom(DailyWordViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                DailyWordViewModel(dailyWordRepository) as T
            }


            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

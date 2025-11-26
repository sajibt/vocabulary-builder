package englishlearn.vocabularygame.vocabbuilder.data.model

data class WordScramble(
    val categories: List<Category>
)

data class Category(
    val name: String,
    val words: List<Word>
)

data class Word(
    val word: String
)


package englishlearn.vocabularygame.vocabbuilder.models.games


// Model classes
data class WordPairs(
    val categories: List<CategoryPair>
)

data class CategoryPair(
    val name: String,
    val words: List<WordPair>
)

data class WordPair(
    val word: String,
    val definition: String
)

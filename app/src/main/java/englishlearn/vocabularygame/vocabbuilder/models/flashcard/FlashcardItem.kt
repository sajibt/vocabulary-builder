package englishlearn.vocabularygame.vocabbuilder.models.flashcard

data class FlashcardItem(
    val flashcardSetName: String,
    val flashcardSetDescription: String,
    val flashcardSetIcon: Int? = null
)

package englishlearn.vocabularygame.vocabbuilder.models.quiz

data class Quiz(
    var id: Int = -1,
    val question: String,
    val choices: Map<String, String>,
    val correctAnswer: String
)

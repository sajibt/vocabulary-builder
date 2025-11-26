package englishlearn.vocabularygame.vocabbuilder.models.lesson
import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Suppress("DEPRECATED_ANNOTATION")
@Parcelize
data class GrammarLessonItem(
    val lessonTitle: String?,
    val steps: List<Step>?,
    var categories: List<GrammarLessonItem>? = null
) : Parcelable

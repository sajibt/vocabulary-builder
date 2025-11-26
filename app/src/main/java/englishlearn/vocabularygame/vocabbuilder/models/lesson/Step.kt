package englishlearn.vocabularygame.vocabbuilder.models.lesson

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Step(
    val title: String,
    val subtitle: String?,
    val example: String,
    val secondExample: String,
    val explanation: String
) : Parcelable

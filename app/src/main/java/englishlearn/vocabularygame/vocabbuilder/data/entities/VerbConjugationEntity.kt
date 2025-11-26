package englishlearn.vocabularygame.vocabbuilder.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "VerbConjugations")
data class VerbConjugationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val infinitive: String,
    val simplePast: String,
    val pastParticiple: String,
    val example: String,
    var isFavorite: Boolean = false
)



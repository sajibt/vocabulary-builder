package englishlearn.vocabularygame.vocabbuilder.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "abbreviations")
data class AbbreviationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String,
    val definition: String,
    var isFavorite: Boolean = false
)

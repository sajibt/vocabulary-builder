package englishlearn.vocabularygame.vocabbuilder.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String? = null,
    val definition: String,
    val type: String,
    val example: String,
    var isFavorite: Boolean = false
)
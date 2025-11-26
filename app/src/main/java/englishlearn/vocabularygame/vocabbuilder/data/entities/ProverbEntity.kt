package englishlearn.vocabularygame.vocabbuilder.data.entities

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "proverbs")
@Parcelize
data class ProverbEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String? = null,
    val definition: String,
    val example: String,
    var isFavorite: Boolean = false
):Parcelable

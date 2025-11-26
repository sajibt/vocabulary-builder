package englishlearn.vocabularygame.vocabbuilder.data.entities

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "dailywords")
@Parcelize
data class DailyWordEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String? = null,
    val definition: String,
    val pronunciation: String,
    val example: String,
    var isFavorite: Boolean = false
) : Parcelable
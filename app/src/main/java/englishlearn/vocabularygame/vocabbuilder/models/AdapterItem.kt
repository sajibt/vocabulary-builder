package englishlearn.vocabularygame.vocabbuilder.models

import android.app.LauncherActivity
import android.view.View
import englishlearn.vocabularygame.vocabbuilder.data.entities.WordItemEntity

sealed class AdapterItem {
    data class WordItem(val wordItem: WordItemEntity) : AdapterItem()
    data class NativeAdItem(val nativeAdView: View) : LauncherActivity.ListItem()
}

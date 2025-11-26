package englishlearn.vocabularygame.vocabbuilder.fragments

import android.os.Bundle
import androidx.navigation.NavDirections
import englishlearn.vocabularygame.vocabbuilder.R

class WordTwistListToWordScrambleDirections private constructor(
    private val selectedCategory: String
) : NavDirections {
    override val actionId: Int = R.id.action_wordTwistListFragment_to_wordScrambleFragment
    override val arguments: Bundle

    init {
        arguments = Bundle().apply {
            putString("selectedCategory", selectedCategory)
        }
    }

    companion object {
        fun actionWordTwistListFragmentToWordScrambleFragment(selectedCategory: String): NavDirections =
            WordTwistListToWordScrambleDirections(selectedCategory)
    }
}

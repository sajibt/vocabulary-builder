package englishlearn.vocabularygame.vocabbuilder.adapters.viewpager

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import englishlearn.vocabularygame.vocabbuilder.fragments.IdiomsFavFragment
import englishlearn.vocabularygame.vocabbuilder.fragments.IdiomsFragment
import englishlearn.vocabularygame.vocabbuilder.fragments.IdiomsQuizUi

class IdiomsPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int {
        return 3 // Number of fragments in the ViewPager
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> IdiomsFragment() // First fragment
            1 -> IdiomsFavFragment() // Second fragment
            2 -> IdiomsQuizUi() // Second fragment
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}

package englishlearn.vocabularygame.vocabbuilder.adapters.viewpager

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import englishlearn.vocabularygame.vocabbuilder.fragments.VerbFav
import englishlearn.vocabularygame.vocabbuilder.fragments.VerbFragment

class VerbPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int {
        return 2 // Number of fragments in the ViewPager
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> VerbFragment() // First fragment
            1 -> VerbFav() // Second fragment
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}

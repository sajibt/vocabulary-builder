package englishlearn.vocabularygame.vocabbuilder.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import englishlearn.vocabularygame.vocabbuilder.fragments.CommunityFragment
import englishlearn.vocabularygame.vocabbuilder.fragments.ExplorerListFragment
import englishlearn.vocabularygame.vocabbuilder.fragments.FlashcardFragmentList
import englishlearn.vocabularygame.vocabbuilder.fragments.LearnFragment
import englishlearn.vocabularygame.vocabbuilder.fragments.WordPairsListFragment
import englishlearn.vocabularygame.vocabbuilder.fragments.WordTwistList

class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    private val fragmentList = mutableListOf<Fragment>()
    fun addFragment(fragment: Fragment) {
        fragmentList.add(fragment)
    }


    override fun getItemCount(): Int {
        return 4
    }


    // it wil show the top navbar with items
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> {
                ExplorerListFragment()
            }

//            1 -> {
////                ExploreFragment()
////                ExplorerListFragment()
////                ProverbsFragment()
//
//            }

            1 -> {
//                CommunityFragment()
                WordPairsListFragment()

            }

            2 -> {
                FlashcardFragmentList()
            }

            3 -> {
//                FavoriteFragment()
//                WordScrambleFragment()
                WordTwistList()
//                WordPuzzleFragment()

//                FavoriteListFragment()
//                VerbFav()
            }

            else -> {
                LearnFragment()
            }
        }
    }



}

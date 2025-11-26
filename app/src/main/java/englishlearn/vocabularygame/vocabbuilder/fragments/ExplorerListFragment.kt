package englishlearn.vocabularygame.vocabbuilder.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.ExplorerListAdapter
import englishlearn.vocabularygame.vocabbuilder.models.explorer.ExplorerItem

class ExplorerListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_explorer_list, container, false)

        val itemList = arrayListOf(

            ExplorerItem(
                "IELTS Vocabulary",
                "Expand your English vocabulary with over 8,000 general and academic words to ace the IELTS exam.",
                R.drawable.ielts_icon
            ),

//            ExplorerItem(
//                "IELTS  Advanced Vocabulary",
//                "Master advanced English vocabulary for the IELTS exam.",
//                R.drawable.ielts_icon
//            ),

            ExplorerItem(
                "Daily Word Vocabulary",
                "Discover a range of daily word lists to expand your vocabulary.",
                R.drawable.daily_icon
            ),

            ExplorerItem(
                "GRE Vocabulary", "Master high-frequency GRE words(3700+)",
                R.drawable.verb_icon
            ),

            ExplorerItem(
                "Irregular Verbs",
                "The complete list of irregular verbs in English.",
                R.drawable.irregular_icon
            ),
            ExplorerItem("Proverbs", "Over 800 proverbs with examples.", R.drawable.proverbs_icon),
            ExplorerItem(
                "Idioms and Phrases",
                "A collection of 1,616 idioms with clear examples.",
                R.drawable.idioms_icon
            ),

            ExplorerItem(
                "Phrasal Verbs",
                "A comprehensive collection of over 3,000 phrasal verbs with examples.",
                R.drawable.pv_icon
            ),

            ExplorerItem(
                "Abbreviations and Acronyms",
                "Explore common abbreviations and acronyms.",
                R.drawable.abbreviations_icon
            ),


        )

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView)
        val adapter = ExplorerListAdapter(requireContext(), itemList)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        adapter.setOnItemClickListener { position ->
            // Handle item click based on position
            when (position) {
                0 -> {
                    // Navigate to Ielts viewpager
                    findNavController().navigate(R.id.action_mainFragment_to_ieltsViewPager)
                }

                1 -> {
                    // Navigate to  daily word
                    findNavController().navigate(R.id.action_mainFragment_to_dailyWordViewPager)
                }


                2 -> {
                    // Navigate to daily gre  words
                    findNavController().navigate(R.id.action_mainFragment_to_rverbViewPager)
                }

                3 -> {
                    // Navigate to VerbFragment aka irregula verb
                    findNavController().navigate(R.id.action_mainFragment_to_verbViewPager)
                }

                4 -> {
                    // Navigate to proverbs
                    findNavController().navigate(R.id.action_mainFragment_to_proverbsViewPager)
                }

                5 -> {
                    // Navigate to Idioms nad phrases
                    findNavController().navigate(R.id.action_mainFragment_to_idiomsViewPager)
                }

                6 -> {
                    // Navigate to Phrsaal view pager
                    findNavController().navigate(R.id.action_mainFragment_to_phrasalViewPager)
                }

                7 -> {
                    // Navigate to abbreviations
                    findNavController().navigate(R.id.action_mainFragment_to_abbreviationsViewPager)
                }


            }
        }

        return view
    }
}

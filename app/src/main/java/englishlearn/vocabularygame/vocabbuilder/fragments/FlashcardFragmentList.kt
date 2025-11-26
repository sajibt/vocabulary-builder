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
import englishlearn.vocabularygame.vocabbuilder.adapters.FlashcardListAdapter
import englishlearn.vocabularygame.vocabbuilder.models.flashcard.FlashcardItem

class FlashcardFragmentList : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_explorer_list, container, false)



        return view
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val itemList = arrayListOf(
            FlashcardItem(
                "IELTS Vocabulary Flashcards",
                "Master essential vocabulary for the IELTS exam with our flashcards.",
                        R.drawable.ielts_icon

            ),
            FlashcardItem(
                "GRE Vocabulary Flashcards",
                "Ace the GRE test by mastering high-frequency words with our flashcards.",
                R.drawable.verb_icon
            ),
            FlashcardItem(
                "Daily Vocabulary Flashcards",
                "Enhance your vocabulary daily with our TOEFL exam-focused flashcards.",
                R.drawable.daily_icon
            ),
            FlashcardItem(
                "Proverbs Flashcards",
                "Improve your English speaking skills with our everyday situation-focused flashcards.",
                R.drawable.pv_icon
            ),
            FlashcardItem(
                "Idioms and Phrases Flashcards",
                "Master common idioms and phrases in English with our flashcards.",
                R.drawable.idioms_icon
            )
        )


        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView)
        val adapter = FlashcardListAdapter(requireContext(), itemList)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        adapter.setOnItemClickListener { position ->
            // Handle item click based on position
            when (position) {
                // Navigate to FlashcardFragment with appropriate arguments
                0 -> {
                    // Navigate to Ielts
                    findNavController().navigate(R.id.action_mainFragment_to_flashCardFragment)
                }

                1 -> {
                    // Navigate to Gre
                    findNavController().navigate(R.id.action_mainFragment_to_gre_flashCardFragment)
                }

                2 -> {
                    // Navigate to Daily
                    findNavController().navigate(R.id.action_mainFragment_to_daily_flashCardFragment)
                }


                3 -> {
                    // Navigate to Proverbs
                    findNavController().navigate(R.id.action_mainFragment_to_proverbs_flashCardFragment)
                }


                4 -> {
                    // Navigate to Idios
                    findNavController().navigate(R.id.action_mainFragment_to_idioms_flashCardFragment)
                }

            }
        }

    }
}

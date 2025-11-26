package englishlearn.vocabularygame.vocabbuilder.fragments


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.WordCategoryAdapter
import englishlearn.vocabularygame.vocabbuilder.models.games.WordCategory

class WordPairsListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_explorer_list, container, false)

        val wordCategories = arrayListOf(
            WordCategory("Synonyms",R.drawable.synonyms_icon),
            WordCategory("Antonyms",R.drawable.antonyms_icon),
            WordCategory("Hypernyms",R.drawable.hypernym_icon),
            WordCategory("IELTS 1000",R.drawable.ielts_icon),
            WordCategory("GRE 4000",R.drawable.verb_icon),
        )

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView)
        // Decide whether to show the icon or not
        val showIcon = true // Set your condition here
        val adapter = WordCategoryAdapter(requireContext(), wordCategories,showIcon)
        val columns = 2 // Number of columns
        val layoutManager = GridLayoutManager(requireContext(), columns)
        recyclerView.layoutManager = layoutManager

        recyclerView.adapter = adapter

        adapter.setOnItemClickListener { position ->
            val selectedCategory = wordCategories[position].name
            val action = MainFragmentDirections.actionMainFragmentToWordPairsFragment(selectedCategory)
            findNavController().navigate(action)
        }



        return view
    }
}

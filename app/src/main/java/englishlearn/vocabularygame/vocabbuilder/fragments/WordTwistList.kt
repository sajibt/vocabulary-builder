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

class WordTwistList : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_explorer_list, container, false)

        val wordCategories = arrayListOf(
            WordCategory("Activities"),
            WordCategory("Animals"),
            WordCategory("Artists"),
            WordCategory("Art"),
            WordCategory("Body Parts"),
            WordCategory("Books"),
            WordCategory("Clothing"),
            WordCategory("Colors"),
            WordCategory("Countries"),
            WordCategory("Days of the Week"),
            WordCategory("Drinks"),
            WordCategory("Emotions and Feelings"),
            WordCategory("Family Members"),
            WordCategory("Food"),
            WordCategory("Fruits"),
            WordCategory("Geography"),
            WordCategory("Hobbies"),
            WordCategory("Holidays"),
            WordCategory("Insects"),
            WordCategory("Jobs and Occupations"),
            WordCategory("Jewelry"),
            WordCategory("Kitchen Items"),
            WordCategory("Languages"),
            WordCategory("Months of the Year"),
            WordCategory("Music"),
            WordCategory("Nature"),
            WordCategory("Numbers"),
            WordCategory("Objects"),
            WordCategory("Planets"),
            WordCategory("Plants"),
            WordCategory("Quantities"),
            WordCategory("Question Words"),
            WordCategory("Rooms"),
            WordCategory("Shapes"),
            WordCategory("Sports"),
            WordCategory("Technology"),
            WordCategory("Tools"),
            WordCategory("Transportation"),
            WordCategory("Units of Measurement"),
            WordCategory("Vegetables"),
            WordCategory("Vehicles"),
            WordCategory("Weather"),
            WordCategory("Weapons"),
            WordCategory("X-Rays (Medical)"),
            WordCategory("Yoga"),
            WordCategory("Zoology"),
            WordCategory("Universe"),
            WordCategory("Movies"),
            WordCategory("Cities"),
            WordCategory("Personal Information")
        )

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView)
        val adapter = WordCategoryAdapter(requireContext(), wordCategories)
        val columns = 2 // Number of columns
        val layoutManager = GridLayoutManager(requireContext(), columns)
        recyclerView.layoutManager = layoutManager

        recyclerView.adapter = adapter

        adapter.setOnItemClickListener { position ->
            val selectedCategory = wordCategories[position].name
            val action = WordTwistListToWordScrambleDirections.actionWordTwistListFragmentToWordScrambleFragment(selectedCategory)
            findNavController().navigate(action)

        }


//        adapter.setOnItemClickListener { position ->
//            // Handle item click based on position
//            when (position) {
//                0 -> {
//                    // Navigate to ExploreFragment
//                    findNavController().navigate(R.id.action_mainFragment_to_wordTwist)
//                }
//                // Add cases for other items as needed
//            }
//        }

        return view
    }
}

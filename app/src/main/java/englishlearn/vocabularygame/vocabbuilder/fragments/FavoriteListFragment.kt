package englishlearn.vocabularygame.vocabbuilder.fragments

import FavoriteListAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.models.explorer.FavoriteItem

class FavoriteListFragment : Fragment(), FavoriteListAdapter.OnItemClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FavoriteListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_favorite_list, container, false)
        recyclerView = view.findViewById(R.id.favoriteRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Sample list of favorite items
        val favoriteItemList = listOf(
            FavoriteItem("Favorite Phrasal Verbs", R.drawable.pv_icon),
            FavoriteItem("Favorite Irregular Verbs", R.drawable.irregular_icon),
//            FavoriteItem("Favorite Regular Verbs", R.drawable.letterr),
//            FavoriteItem("Favorite English Verb Forms", R.drawable.verb_icon),
//            FavoriteItem("Favorite Transitive Verbs", R.drawable.lettert),
//            FavoriteItem("Favorite Intransitive Verbs", R.drawable.irregular_icon),
//            FavoriteItem("Favorite Helping Verbs", R.drawable.letterh),
//            FavoriteItem("Favorite Linking Verbs", R.drawable.letterl),
//            FavoriteItem("Favorite Modal Verbs", R.drawable.letterm)
        )

        adapter = FavoriteListAdapter(requireContext(), favoriteItemList, this)
        recyclerView.adapter = adapter

        return view
    }

    override fun onItemClick(position: Int) {
        // Handle item click based on position
        when (position) {
            0 -> {
                // Navigate to Fragment for Favorite Verbs
                findNavController().navigate(R.id.action_mainFragment_to_mainfav)
            }
            1 -> {
                // Navigate to Fragment for Favorite Nouns
                findNavController().navigate(R.id.action_mainFragment_to_favoriteVerbsFragment)
            }
            // Add cases for other positions as needed
        }
    }


}

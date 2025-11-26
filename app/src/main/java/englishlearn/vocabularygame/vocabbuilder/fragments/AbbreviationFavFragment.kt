package englishlearn.vocabularygame.vocabbuilder.fragments



import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.AbbreviationAdapter
import englishlearn.vocabularygame.vocabbuilder.data.entities.AbbreviationEntity
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.viewmodel.AbbreviationViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AbbreviationFavFragment : Fragment(), AbbreviationAdapter.BookmarkClickListener  {

    private lateinit var favoriteRecyclerView: RecyclerView
    private lateinit var favoriteAdapter: AbbreviationAdapter

    private lateinit var noFavoritesMessage: TextView
    private lateinit var emptyFavIcon: ImageView

    private val viewModel: AbbreviationViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_favorite, container, false)

        // Initialize views
        favoriteRecyclerView = view.findViewById(R.id.favoriteRecyclerView)
        noFavoritesMessage = view.findViewById(R.id.noFavoritesMessage) // Initialize TextView
        emptyFavIcon = view.findViewById(R.id.emptyfav)


        // Return the inflated view
        return view
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize TextToSpeech
        val tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // TTS initialized successfully
            } else {
                // TTS initialization failed
            }
        }

        // Initialize RecyclerView
        favoriteRecyclerView.layoutManager = LinearLayoutManager(context)

        // Initialize Adapter
        favoriteAdapter = AbbreviationAdapter(requireContext(), mutableListOf(), tts, this)
        favoriteRecyclerView.adapter = favoriteAdapter

        // Observe favorite items from ViewModel
//        viewModel.favoriteItems.observe(viewLifecycleOwner) { favoriteItems ->
//            // Update UI with favorite items
//            // Update your UI with the new favorite items
//            favoriteAdapter.setFavoriteItems(favoriteItems)
//        }

//        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
//            // Find the updated item in the list and update its favorite status
//            favoriteAdapter.updateWordItem(updatedItem)
//        }

//        // Observe changes to individual items in the favorite list
        viewModel.updatedAbbreviation.observe(viewLifecycleOwner) { updatedItem ->
            // Update the UI to reflect the change in favorite status for the updated item
            favoriteAdapter.updateWordItem(updatedItem)
        }

//        viewModel.filteredData.observe(viewLifecycleOwner) { filteredList ->
//            // Update UI with the filtered list
//            favoriteAdapter.setFilteredList(filteredList)
//        }



//        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
//            // Find the updated item in the list and update its favorite status
//            favoriteAdapter.updateWordItem(updatedItem)
//        }



//        viewModel.favoriteItems.observe(viewLifecycleOwner) { favoriteItems ->
//            favoriteAdapter.setFavoriteItems(favoriteItems)
//        }

        // Initialize ViewModel
//        viewModel = ViewModelProvider(this, factory).get(WordVm::class.java)

        // Observe the LiveData containing the favorite items
        viewModel.favoriteItems.observe(viewLifecycleOwner, Observer { favoriteItems ->
            // Update the UI with the latest list of favorite items
            updateUIWithFavoriteItems(favoriteItems)
        })

        // Load favorite data in background
        loadFavoriteDataInBackground()
    }


    override fun onBookmarkClick(item: AbbreviationEntity) {
        // Update the favorite status in the database
        viewModel.toggleFavoriteStatus(item)
//        favoriteAdapter.updateWordItem(item)
        // Update the UI to reflect the change in favorite status for the clicked item
//        val position = favoriteAdapter.getWordList().indexOfFirst { it.id == item.id }
//        if (position != -1) {
//            favoriteAdapter.updateBookmarkIcon(position, item.isFavorite)
//        }
        // Remove the item from the UI
        favoriteAdapter.removeItem(item)
        VibrationUtil.vibrate(requireContext(), 50)


    }







    private fun loadFavoriteDataInBackground() {
        CoroutineScope(Dispatchers.IO).launch {
            // Fetch favorite items from the ViewModel
            val favoriteItems = viewModel.getFavoriteItemsFromDatabase()
            withContext(Dispatchers.Main) {
                // Observe the LiveData containing the favorite items on the main thread
                favoriteItems.observe(viewLifecycleOwner, Observer { favoriteItems ->
                    // Update the UI with the latest list of favorite items
                    updateUIWithFavoriteItems(favoriteItems)
                })
            }
        }
    }

    private fun updateUIWithFavoriteItems(favoriteItems: List<AbbreviationEntity>) {
        Log.d("FavoriteFragment", "Received ${favoriteItems.size} favorite items")
        if (favoriteItems.isEmpty()) {
            Log.d("FavoriteFragment", "No favorite items found")
            noFavoritesMessage.visibility = View.VISIBLE
            emptyFavIcon.visibility = View.VISIBLE
            favoriteRecyclerView.visibility = View.GONE
        } else {
            Log.d("FavoriteFragment", "Favorite items found: $favoriteItems")
            favoriteAdapter.setFavoriteItems(favoriteItems)
            noFavoritesMessage.visibility = View.GONE
            emptyFavIcon.visibility = View.GONE
            favoriteRecyclerView.visibility = View.VISIBLE
        }
    }



    override fun onPause() {
        super.onPause()
        // Stop TextToSpeech when the fragment is paused
        favoriteAdapter.stopTextToSpeech()
    }
}

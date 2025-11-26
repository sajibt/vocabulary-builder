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
import englishlearn.vocabularygame.vocabbuilder.adapters.VerbInfoAdapter
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.viewmodel.VerbConjugationViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VerbFav : Fragment(), VerbInfoAdapter.BookmarkClickListener  {

    private lateinit var favoriteRecyclerView: RecyclerView
    private lateinit var favoriteAdapter: VerbInfoAdapter

    private lateinit var noFavoritesMessage: TextView
    private lateinit var emptyFavIcon: ImageView

    private val viewModel: VerbConjugationViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_verb_fav, container, false)


        // Initialize views
        favoriteRecyclerView = view.findViewById(R.id.favoriteRecyclerView)
        noFavoritesMessage = view.findViewById(R.id.noFavoritesMessage)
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
//        var linearLayoutManager = LinearLayoutManager(this)
//        favoriteRecyclerView.layoutManager = linearLayoutManager


        // Initialize Adapter
        favoriteAdapter = VerbInfoAdapter(requireContext(), mutableListOf(), tts, this)
        favoriteRecyclerView.adapter = favoriteAdapter

        // Observe favorite items from ViewModel
//        viewModel.favoriteItems.observe(viewLifecycleOwner) { favoriteItems ->
//            // Update UI with favorite items
//            // Update your UI with the new favorite items
//            favoriteAdapter.setFavoriteItems(favoriteItems)
//        }

//        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
////            // Find the updated item in the list and update its favorite status
//            favoriteAdapter.updateWordItem(updatedItem)
//        }

//        // Observe changes to individual items in the favorite list
        viewModel.updatedVerbConjugation.observe(viewLifecycleOwner) { updatedItem ->
            // Update the UI to reflect the change in favorite status for the updated item
            favoriteAdapter.updateBookmarkItem(updatedItem)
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


    override fun onBookmarkClick(item: VerbConjugationEntity) {
        // Update the favorite status in the database
        viewModel.toggleFavoriteStatus(item)
        // Log.d to confirm that the favorite item is being added
        Log.d("VerbFav", "Adding item to favorites: $item")

//        favoriteAdapter.updateWordItem(item)
        // Update the UI to reflect the change in favorite status for the clicked item
//        val position = favoriteAdapter.getWordList().indexOfFirst { it.id == item.id }
//        if (position != -1) {
//            favoriteAdapter.updateBookmarkIcon(position, item.isFavorite)
//        }
        // Remove the item from the UI
        favoriteAdapter.removeItem(item)
        VibrationUtil.vibrate(requireContext(), 50)
        // Notify the VerbFragment to refresh the data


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

    private fun updateUIWithFavoriteItems(favoriteItems: List<VerbConjugationEntity>) {
        Log.d("VerbFav", "Received ${favoriteItems.size} favorite items")
        if (favoriteItems.isEmpty()) {
            Log.d("VerbFav", "No favorite items found")
            noFavoritesMessage.visibility = View.VISIBLE
            emptyFavIcon.visibility = View.VISIBLE
            favoriteRecyclerView.visibility = View.GONE
        } else {
            Log.d("VerbFav", "Favorite items found: $favoriteItems")
            favoriteAdapter.setFavoriteItems(favoriteItems)
            noFavoritesMessage.visibility = View.GONE
            emptyFavIcon.visibility = View.GONE

            // Log.d to confirm RecyclerView visibility when favorite items are present
            Log.d("VerbFav", "RecyclerView visibility: Visible")
            favoriteRecyclerView.visibility = View.VISIBLE
        }
    }



    override fun onPause() {
        super.onPause()
        // Stop TextToSpeech when the fragment is paused
        favoriteAdapter.stopTextToSpeech()
    }
}

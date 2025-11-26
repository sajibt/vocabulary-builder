package englishlearn.vocabularygame.vocabbuilder.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.SearchView
import android.widget.TextView
import android.widget.Toast
import androidx.dynamicanimation.animation.SpringForce
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.DailyWordAdapter
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentExploreBinding
import englishlearn.vocabularygame.vocabbuilder.models.WordList
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import englishlearn.vocabularygame.vocabbuilder.data.entities.DailyWordEntity
import englishlearn.vocabularygame.vocabbuilder.viewmodel.DailyWordViewModel


class DailyWordFragment  : Fragment(), DailyWordAdapter.BookmarkClickListener {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    private var isFocused = false

    private lateinit var DailyWordAdapter: DailyWordAdapter
    private lateinit var allWordList: WordList
    private lateinit var tts: TextToSpeech


    // admob setup
    private var adLoader: AdLoader? = null
    private var nativeAds: MutableList<NativeAd> = mutableListOf()
    private var adLoadingJob: Job? = null


    //viewmodel
//    private lateinit var viewModel: WordVm
//    private lateinit var viewModel: WordVm

    private val viewModel: DailyWordViewModel by activityViewModels()


    //progress bar
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingMessage: TextView
    private lateinit var noDataTextView: TextView


    // show loading  state
    private fun showLoadingState() {
        // Show loading indicator
        progressBar.visibility = View.VISIBLE
        loadingMessage.visibility = View.VISIBLE
    }

    private fun hideLoadingState() {
        // Hide loading indicator
        progressBar.visibility = View.GONE
        loadingMessage.visibility = View.GONE
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        //load settings
        LoadSettings.loadTheme(requireContext())


        // Inflate the layout for this fragment
        _binding = FragmentExploreBinding.inflate(inflater, container, false)





        return binding.root
    }


//    private fun loadWordDataInBackground() {
//        CoroutineScope(Dispatchers.IO).launch {
//
//            val fileNames = listOf("words.json")
////            val fileNames = listOf("git_commands.json")
//            val wordLists = context?.let { getWordsData(it, fileNames) }
//            val allWords = wordLists?.flatMap { it.words } ?: emptyList()
//
//            // Initialize allWordList with the first WordList in the list, or with an empty WordList if the list is null or empty
//            allWordList = wordLists?.firstOrNull() ?: WordList(emptyList())
//
//            withContext(Dispatchers.Main) {
//                // Initialize adapter with the parsed data
//                DailyWordAdapter.setData(allWords)
//            }
//        }
//    }


    //upgrade with room database
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


//        // Initialize ViewModel Factory
//        val dao = AppDatabase.getInstance(requireContext()).wordItemDao()
//        val repository = WordRepositoryImpl(dao)
//        val factory = WordVmFactory(repository)
//
        // Initialize ViewModel
//        viewModel = ViewModelProvider(this).get(WordVm::class.java)
        // Initialize ViewModel
//        viewModel = ViewModelProvider(this, factory).get(WordVm::class.java)
//        viewModel = ViewModelProvider(this, factory)[WordVm::class.java]


//            viewModel.fetchFavoriteItems(viewLifecycleOwner)
        // Observe changes to data LiveData
//        viewModel.data.observe(viewLifecycleOwner) { wordItems ->
//            // Update your UI with the new word items
//            DailyWordAdapter.setData(wordItems)
//        }
//        viewModel.filteredData.observe(viewLifecycleOwner) { wordItems ->
//            // Update your UI with the new word items
//            DailyWordAdapter.setData(wordItems)
//        }
//        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
//            // Find the updated item in the list and update its favorite status
//            DailyWordAdapter.updateWordItem(updatedItem)
//        }

        // Observe the updatedWordItem LiveData from the ViewModel
        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
//            updatedItem.isFavorite
            // Find the position of the updated item in the current list
            val position = DailyWordAdapter.getWordList().indexOfFirst { it.id == updatedItem.id }
            if (position != -1) {
                // Update the item's bookmark icon
                DailyWordAdapter.updateBookmarkIcon(position, updatedItem.isFavorite)
            }
        }

//        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
//            // Update the adapter with the new list using DiffUtil
//            val position = DailyWordAdapter.getWordList().indexOfFirst { it.id == updatedItem.id }
//            if (position != -1) {
//                // Update the item's favorite status in the adapter
//                DailyWordAdapter.getWordList()[position].isFavorite = updatedItem.isFavorite
//                // Notify the adapter that only the item at this position has changed
//                DailyWordAdapter.notifyItemChanged(position)
//            }
//        }


        // Call fetchFavoriteItems in Fragment's onViewCreated method
//        viewModel.fetchFavoriteItems()


//        lifecycleScope.launch {
//            viewModel.loadWordItemsFromDatabase()
//        }


        // Initialize TextToSpeech
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Set language to English
                val result = tts.setLanguage(Locale.ENGLISH)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Language not supported")
                }
            } else {
                Log.e("TTS", "Initialization failed")
            }
        }


        // Initialize adapter with the bookmark click listener
        DailyWordAdapter = DailyWordAdapter(requireContext(), emptyList(), tts, this, nativeAds)

        // Load data asynchronously in the background

        // Load word items

//        fun showLoadingState() {
//            // Show loading indicator
//            progressBar.visibility = View.VISIBLE
//            loadingMessage.visibility = View.VISIBLE
//        }
//
//        fun hideLoadingState() {
//            // Hide loading indicator
//            progressBar.visibility = View.GONE
//            loadingMessage.visibility = View.GONE
//        }

        // Initialize views
        progressBar = view.findViewById(R.id.progressBar)
        loadingMessage = view.findViewById(R.id.loadingMessage)
        noDataTextView = view.findViewById(R.id.noDataTextView)
        // Observe loading state
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                // Show loading indicator
                showLoadingState()
                // Hide no data text view when loading
                noDataTextView.visibility = View.GONE
            } else {
                // Hide loading indicator
                hideLoadingState()

                // Check if the list of word items is null or empty
                val wordItems = viewModel.data.value
                if (wordItems.isNullOrEmpty() || !viewModel.hasData()) {
                    // Show "No data available" text view
                    noDataTextView.visibility = View.VISIBLE
                } else {
                    // Hide "No data available" text view
                    noDataTextView.visibility = View.GONE
                    // Update your UI with the new word items
                    DailyWordAdapter.setData(wordItems)
                }
            }
        }

        // Observe error state
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            // Display error message
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
            noDataTextView.visibility = View.VISIBLE
        }

//        val fileNames = listOf("words.json")
//        val fileNames = listOf("dict.db")
//        loadWordDataInBackground( fileNames)
        // Fetch word items
//        viewModel.fetchWordItems(fileNames, requireContext())


//        val fileNames = listOf("test.json")
        val fileNames = null
//        val dataSourceType = DataSourceType.JSON // or DataSourceType.JSON, depending on your data source
        val dataSourceType =
            DataSourceType.SQLITE // or DataSourceType.JSON, depending on your data source
        val forceRefresh = false // or true if you want to force refresh
        viewModel.fetchWordItems(dataSourceType, fileNames, requireContext(), forceRefresh)

//        val wordLists = getWordsData(requireContext(), fileNames)
//        viewModel.loadWordItems(wordLists)

        //load native ads
        initializeAdLoaderIfRequired()
        loadNativeAdsInBackground()

        // Set up RecyclerView and other UI components
        setupRecyclerView()

        // Observe changes to filteredData LiveData
//        viewModel.filteredData.observe(viewLifecycleOwner) { filteredItems ->
//            // Update allWordList with the filtered data
//            allWordList = WordList(filteredItems)
//            // Update your adapter with the filtered list
//            DailyWordAdapter.setFilteredList(filteredItems)
//        }


//        binding.searchBar.queryHint = getString(R.string.search_command)
        setupSearchBar()


    }


    @SuppressLint("ClickableViewAccessibility")
    private fun setupRecyclerView() {
        binding.rvWordInfo.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(requireContext())
            adapter = DailyWordAdapter
        }

        // Access the filterButton and set OnClickListener
        val filterButton = binding.root.findViewById<ImageButton>(R.id.filterButton)
//        val animation = AnimationUtils.loadAnimation(context, R.anim.spring)
        // Load the animation for button press
        val menuButtonAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.blink)

        filterButton?.setOnClickListener {
            // Apply the animation to the button
            filterButton.startAnimation(menuButtonAnimation)

            // Show the menu
            showPopupMenu(filterButton)

            // Perform other actions like vibration
            context?.let { it1 -> VibrationUtil.vibrate(it1, 50) }
        }

    }

    // Define your createSpringForce() method here
    private fun createSpringForce(): SpringForce {
        return SpringForce()
            .setStiffness(SpringForce.STIFFNESS_MEDIUM)
            .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY)
    }


    //filter menu
    private fun sortByNameAscending() {
        // Show loading state
        showLoadingState()

        val sortedList = viewModel.data.value?.sortedWith(compareBy { it.name?.toLowerCase() })
        sortedList?.let {
            // Delay the setting of data to simulate sorting process
            CoroutineScope(Dispatchers.Main).launch {
                delay(100)
                DailyWordAdapter.setData(it)
                // Hide loading state after sorting is finished
                hideLoadingState()
                // Scroll RecyclerView to the top
                scrollToTop()
                // Notify the adapter that the data set has changed
                DailyWordAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun sortByNameDescending() {
        // Show loading state
        showLoadingState()

        val sortedList =
            viewModel.data.value?.sortedWith(compareByDescending { it.name?.toLowerCase() })
        sortedList?.let {
            // Delay the setting of data to simulate sorting process
            CoroutineScope(Dispatchers.Main).launch {
                delay(100)
                DailyWordAdapter.setData(it)
                // Hide loading state after sorting is finished
                hideLoadingState()
                // Scroll RecyclerView to the top
                scrollToTop()
                // Notify the adapter that the data set has changed
                DailyWordAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun sortById() {
        // Show loading state
        showLoadingState()

        val sortedList = viewModel.data.value?.sortedBy { it.id }
        sortedList?.let {
            // Delay the setting of data to simulate sorting process
            CoroutineScope(Dispatchers.Main).launch {
                delay(100)
                DailyWordAdapter.setData(it)
                // Hide loading state after sorting is finished
                hideLoadingState()
                // Scroll RecyclerView to the top
                scrollToTop()
                // Notify the adapter that the data set has changed
                DailyWordAdapter.notifyDataSetChanged()
            }
        }
    }


    private fun scrollToTop() {
        // Scroll RecyclerView to the first position
        binding.rvWordInfo.scrollToPosition(0)
    }


    // Inside your showPopupMenu() method
    private fun showPopupMenu(anchor: View) {
        val popupMenu = PopupMenu(requireContext(), anchor, Gravity.END, 0, R.style.PopupMenuStyle)
        popupMenu.inflate(R.menu.menu_filter)

        // Set custom background drawable
        popupMenu.setOnMenuItemClickListener { item ->

            context?.let { it1 -> VibrationUtil.vibrate(it1, 50) }
            when (item.itemId) {
                R.id.sort_by_name_a_to_z -> {
                    sortByNameAscending()
                    true
                }

                R.id.sort_by_name_z_to_a -> {
                    sortByNameDescending()
                    true
                }

                R.id.sort_by_id -> {
                    sortById() // Add this option to revert to default sorting by ID
                    true
                }
                // Handle other menu items here
                else -> false
            }
        }

        // Show the PopupMenu
        popupMenu.show()
    }


    // search data
    private fun setupSearchBar() {

        binding.searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            //when the text in the SearchView changes. This triggers the filtering process:
            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText)
                return true
            }
        })
    }


    // This method will be called when the text in the SearchView changes
    // Perform filtering on the dataset and update the adapter accordingly
    private var searchJob: Job? = null

    private fun filterList(query: String?) {
        // Cancel the previous search job if it exists
        searchJob?.cancel()

        // Start a new coroutine to perform the search after a short delay
        searchJob = CoroutineScope(Dispatchers.Main).launch {
            delay(100)

            // Perform the search only if the query is not null or empty
            query?.let { searchText ->
                // Perform the filtering operation in the background thread
                val filteredList = withContext(Dispatchers.Default) {
                    viewModel.data.value?.filter { wordItem ->
//                        !wordItem.name.isNullOrEmpty() && wordItem.name.lowercase(Locale.ROOT)
//                            .startsWith(searchText.lowercase(Locale.ROOT))
//
                        // Check if name or description contains the search text
                        val nameMatch = !wordItem.name.isNullOrEmpty() &&
                                wordItem.name.lowercase(Locale.ROOT)
                                    .contains(searchText.lowercase(Locale.ROOT))
                        // exact match
//                        !wordItem.name.isNullOrEmpty() && wordItem.name.lowercase(Locale.ROOT)
//                            .startsWith(searchText.lowercase(Locale.ROOT))


//                        val descriptionMatch = !wordItem.definition.isNullOrEmpty() &&
//                                wordItem.definition.lowercase(Locale.ROOT)
//                                    .contains(searchText.lowercase(Locale.ROOT))
                        // Return true if either name or description matches the search text
//                        nameMatch || descriptionMatch
                        nameMatch


                    }


                }

                // Update the adapter with the filtered list on the main thread
                filteredList?.let {
                    DailyWordAdapter.setFilteredList(it)
                }
            }
        }
    }


//    override fun onBookmarkClick(item: WordItemEntity) {
//        // Handle bookmark click here, e.g., add or remove the item from favorites
//        viewModel.toggleFavoriteStatus(item)
//    }

    override fun onBookmarkClick(item: DailyWordEntity) {
        // Update the favorite status in the database
        viewModel.toggleFavoriteStatus(item)
//        // Update the UI to reflect the change in favorite status for the clicked item
//        DailyWordAdapter.updateWordItem(item)
        VibrationUtil.vibrate(requireContext(), 50)


    }

    // Admob setup
    private fun initializeAdLoaderIfRequired() {
        if (adLoader == null) {
            val adUnitId = getString(R.string.admob_native)
            adLoader = AdLoader.Builder(requireContext(), adUnitId)
                .forNativeAd { ad: NativeAd ->
                    nativeAds.add(ad)
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.e("AdLoadingError", "Failed to load native ad: ${adError.message}")
                    }
                })
                .withNativeAdOptions(NativeAdOptions.Builder().build())
                .build()

            // Load 3 ads
//            adLoader?.loadAds(AdRequest.Builder().build(), 3)
        }

    }

    private fun loadNativeAdsInBackground() {
        adLoadingJob = lifecycleScope.launch(Dispatchers.IO) {
//            adLoader?.loadAds(AdRequest.Builder().build(), 2)
            adLoader?.loadAd(AdRequest.Builder().build())
        }
    }




    override fun onPause() {
        super.onPause()
        // Stop TextToSpeech when the fragment is paused
        tts.stop()
//        adLoadingJob?.cancel()
    }

    override fun onResume() {
        super.onResume()
//        MainActivity.appBarLayout.visibility = View.GONE
        loadNativeAdsInBackground()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Clear focus and collapse the SearchView when the fragment's view is destroyed
        resetSearchView()
        // Release TextToSpeech resources
        tts.stop()
        tts.shutdown()
        _binding = null
        // Release native ads
        adLoadingJob?.cancel()
        nativeAds.forEach { ad ->
            ad.destroy()
        }
        nativeAds.clear() // Clear the native ads list
    }

    private fun resetSearchView() {
        binding.searchBar.clearFocus()
        binding.searchBar.isIconified = true // Collapse the SearchView
        isFocused = false
    }




}

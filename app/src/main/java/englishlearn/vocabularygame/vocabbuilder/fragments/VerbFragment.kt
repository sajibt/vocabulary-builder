package englishlearn.vocabularygame.vocabbuilder.fragments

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
import englishlearn.vocabularygame.vocabbuilder.adapters.VerbInfoAdapter
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentVerbBinding
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.viewmodel.VerbConjugationViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class VerbFragment : Fragment(), VerbInfoAdapter.BookmarkClickListener {

    private var _binding: FragmentVerbBinding? = null
    private val binding get() = _binding!!

    private lateinit var verbInfoAdapter: VerbInfoAdapter
    private lateinit var tts: TextToSpeech

    private val viewModel: VerbConjugationViewModel by activityViewModels()

    //progress bar
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingMessage: TextView
    private lateinit var noDataTextView: TextView


    // admob setup
    private var adLoader: AdLoader? = null
    private var nativeAds: MutableList<NativeAd> = mutableListOf()
    private var adLoadingJob: Job? = null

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

        _binding = FragmentVerbBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe the updatedWordItem LiveData from the ViewModel
        viewModel.updatedVerbConjugation.observe(viewLifecycleOwner) { updatedItem ->
//            updatedItem.isFavorite
            // Find the position of the updated item in the current list
            val position = verbInfoAdapter.getWordList().indexOfFirst { it.id == updatedItem.id }
            if (position != -1) {
                // Update the item's bookmark icon
                verbInfoAdapter.updateBookmarkIcon(position, updatedItem.isFavorite)
            }
        }

        // turn of if you dont need sqllite db
//        observeVerbData()
        initializeTTS()

        verbInfoAdapter = VerbInfoAdapter(requireContext(), emptyList(), tts, this,nativeAds)

//        val fileNames = listOf("tt.json",) //use for json only
        val fileNames = null
//        val dataSourceType = DataSourceType.JSON // or DataSourceType.JSON, depending on your data source
        val dataSourceType = DataSourceType.SQLITE // or DataSourceType.JSON, depending on your data source
        val forceRefresh = false // or true if you want to force refresh
        viewModel.fetchMainData(dataSourceType, fileNames, requireContext(), forceRefresh)


        //load native ads
        initializeAdLoaderIfRequired()
        loadNativeAdsInBackground()

        setupViews()
        setupRecyclerView()

        setupSearchView()
    }

    private fun setupRecyclerView() {
        binding.rvVerbs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = verbInfoAdapter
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

    private fun initializeTTS() {
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts.setLanguage(Locale.US)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Toast.makeText(requireContext(), "Language not supported", Toast.LENGTH_SHORT)
                        .show()
                }
            } else {
                Toast.makeText(requireContext(), "Initialization failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupViews() {
        // Initialize views
        progressBar = binding.root.findViewById(R.id.progressBar)
        loadingMessage = binding.root.findViewById(R.id.loadingMessage)
        noDataTextView = binding.root.findViewById(R.id.noDataTextView)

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
                    verbInfoAdapter.setData(wordItems)
                }
            }
        }

        // Observe error state
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            // Display error message
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
            noDataTextView.visibility = View.VISIBLE
        }
    }


    private fun observeVerbData() {

        viewModel.data.observe(viewLifecycleOwner) { verbs ->
            verbInfoAdapter.setData(verbs)
        }
    }

    private fun setupSearchView() {
        binding.searchBar.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText)
                return true
            }
        })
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

    //filter menu
    private fun sortByNameAscending() {
        // Show loading state
        showLoadingState()

        val sortedList =
            viewModel.data.value?.sortedWith(compareBy { it.infinitive?.toLowerCase() })
        sortedList?.let {
            // Delay the setting of data to simulate sorting process
            CoroutineScope(Dispatchers.Main).launch {
                delay(100)
                verbInfoAdapter.setData(it)
                // Hide loading state after sorting is finished
                hideLoadingState()
                // Scroll RecyclerView to the top
                scrollToTop()
                // Notify the adapter that the data set has changed
                verbInfoAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun sortByNameDescending() {
        // Show loading state
        showLoadingState()

        val sortedList =
            viewModel.data.value?.sortedWith(compareByDescending { it.infinitive?.toLowerCase() })
        sortedList?.let {
            // Delay the setting of data to simulate sorting process
            CoroutineScope(Dispatchers.Main).launch {
                delay(100)
                verbInfoAdapter.setData(it)
                // Hide loading state after sorting is finished
                hideLoadingState()
                // Scroll RecyclerView to the top
                scrollToTop()
                // Notify the adapter that the data set has changed
                verbInfoAdapter.notifyDataSetChanged()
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
                verbInfoAdapter.setData(it)
                // Hide loading state after sorting is finished
                hideLoadingState()
                // Scroll RecyclerView to the top
                scrollToTop()
                // Notify the adapter that the data set has changed
                verbInfoAdapter.notifyDataSetChanged()
            }
        }
    }


    private fun scrollToTop() {
        // Scroll RecyclerView to the first position
        binding.rvVerbs.scrollToPosition(0)
    }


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
                        val nameMatch = !wordItem.infinitive.isNullOrEmpty() &&
//                                wordItem.name.lowercase(Locale.ROOT)
//                                    .contains(searchText.lowercase(Locale.ROOT))
                                // exact match
                                !wordItem.infinitive.isNullOrEmpty() && wordItem.infinitive.lowercase(
                            Locale.ROOT
                        )
                            .startsWith(searchText.lowercase(Locale.ROOT))


                        nameMatch


                    }


                }

                // Update the adapter with the filtered list on the main thread
                filteredList?.let {
                    verbInfoAdapter.setFilteredList(it)
                }
            }
        }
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


    override fun onBookmarkClick(item: VerbConjugationEntity) {
        viewModel.toggleFavoriteStatus(item)
        VibrationUtil.vibrate(requireContext(), 50)


    }


    override fun onPause() {
        super.onPause()
        // Stop TextToSpeech when the fragment is paused
        tts.stop()
        adLoadingJob?.cancel()
    }

    override fun onResume() {
        super.onResume()
        loadNativeAdsInBackground()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        // Release TTS resources
        tts.stop()
        tts.shutdown()

        // Release native ads
        nativeAds.forEach { ad ->
            ad.destroy()
        }
        nativeAds.clear() // Clear the native ads list
    }
}

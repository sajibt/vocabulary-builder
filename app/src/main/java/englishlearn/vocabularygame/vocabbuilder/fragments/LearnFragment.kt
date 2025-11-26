package englishlearn.vocabularygame.vocabbuilder.fragments

import AdManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.gms.ads.interstitial.InterstitialAd
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.GrammarLessonAdapter
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentLearnBinding
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLesson
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLessonItem
import englishlearn.vocabularygame.vocabbuilder.viewmodel.GrammarLessonViewModel

class LearnFragment : Fragment() {

    private var _binding: FragmentLearnBinding? = null
    private val binding get() = _binding!!

    private lateinit var grammarLessonAdapter: GrammarLessonAdapter
    private lateinit var grammarLessonList: GrammarLesson

    private var interstitialAd: InterstitialAd? = null
    private var isAdLoaded = false


    //set up viewmodel
//    private val viewModel: GrammarLessonViewModel by viewModels()
    private val viewModel: GrammarLessonViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLearnBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // Observe data from ViewModel
        viewModel.grammarLessonListLiveData.observe(viewLifecycleOwner) { grammarLesson ->
            grammarLesson?.let {
                // Initialize grammarLessonList with the data received from the ViewModel
                grammarLessonList = it

                // Update RecyclerView adapter with new data
                grammarLessonAdapter.updateData(it.grammarLessons)

                // Log the loaded data
                Log.d("LearnFragment", "Loaded data: $it")
            }
        }

        // Load initial data
        viewModel.loadGrammarLessonData(requireContext())
        // Load initial data only if the cache is empty
//        viewModel.loadGrammarLessonData(requireContext())


        // Initialize InterstitialAd
        // Load interstitial ad when the fragment is created
        // Preload interstitial ad when the fragment is created
        AdManager.loadInterstitialAd(
            requireContext(),
            getString(R.string.admob_interstitial)
        ) {
            // Optionally, you can perform any action after the ad is loaded
        }


        // Set up RecyclerView
        grammarLessonAdapter =
            GrammarLessonAdapter(requireContext(), emptyList()) { position ->
                onLessonItemClicked(position)
            }
        binding.rvGrammarTopics.apply {
            setHasFixedSize(true)
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = grammarLessonAdapter
        }
    }


// Inside LearnFragment.kt
//private fun navigateToCategoryFragmentIfAvailable(position: Int) {
//    val lessonTitle = grammarLessonList.grammarLessons[position].lessonTitle ?: ""
//    val categoryList = grammarLessonList.grammarLessons[position].categories
//    if (categoryList != null && categoryList.isNotEmpty()) {
//        val action = MainFragmentDirections.actionMainFragmentToCategoryFragment(lessonTitle)
//        findNavController().navigate(action)
//    } else {
//        navigateToLessonFragment(position)
//    }
//}
//

    private fun navigateToCategoryFragmentIfAvailable(position: Int) {
        val lessonTitle = grammarLessonList.grammarLessons[position].lessonTitle ?: ""
        val action = MainFragmentDirections.actionMainFragmentToCategoryFragment(lessonTitle)
        findNavController().navigate(action)
    }


    private fun navigateToLessonFragment(position: Int) {
        // Retrieve the GrammarLessonItem based on the position from the ViewModel
        val item: GrammarLessonItem? = viewModel.getGrammarLessonItem(position)
        // Check if the item is not null before navigating
        item?.let {
            // Navigate to LessonFragment with the GrammarLessonItem
            val action = MainFragmentDirections.actionMainFragmentToLessonFragment(item)
            findNavController().navigate(action)
        }
    }

//    private fun navigateToCategoryFragment(position: Int) {
//        val action = LearnFragmentDirections.actionLearnFragmentToCategoryFragment(position)
//        findNavController().navigate(action)
//    }

    private fun onLessonItemClicked(position: Int) {

        // Ensure that the ViewModel has loaded the data
        if (::grammarLessonList.isInitialized && grammarLessonList.grammarLessons.isNotEmpty()) {
            // Retrieve the ViewModel LiveData
            viewModel.grammarLessonListLiveData.value?.let { grammarLesson ->
                val categoryList = grammarLesson.grammarLessons[position].categories
                if (categoryList != null && categoryList.isNotEmpty()) {

                    // ads setup and onclick to go to  categoru fragmetn if avaiable
                    AdManager.showInterstitialAd(requireActivity(), position) {
                        navigateToCategoryFragmentIfAvailable(position)
                    }

                } else {
                    navigateToLessonFragment(position)

                }
            }
        } else {
            navigateToLessonFragment(position)
        }
    }

//    private fun onLessonItemClicked(position: Int) {
//        if (::grammarLessonList.isInitialized) {
//            navigateToCategoryFragmentIfAvailable(position)
//        }
//    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

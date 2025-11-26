package englishlearn.vocabularygame.vocabbuilder.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.CategoryAdapter
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentCategoryBinding
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLessonItem
import englishlearn.vocabularygame.vocabbuilder.viewmodel.GrammarLessonViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var viewModel: GrammarLessonViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

       val viewModel: GrammarLessonViewModel
        // Initialize ViewModel
        viewModel = ViewModelProvider(requireActivity()).get(GrammarLessonViewModel::class.java)

        // Load data if not already cached
        viewModel.loadGrammarLessonData(requireContext())


        AdManager.loadInterstitialAd(requireContext(), getString(R.string.admob_interstitial)) {
            // Optionally, you can perform any action after the ad is loaded
        }
        // Observe LiveData from ViewModel
        viewModel.grammarLessonListLiveData.observe(viewLifecycleOwner, Observer { grammarLesson ->
            grammarLesson?.let {
                // Get the lesson title from the arguments
                val args = CategoryFragmentArgs.fromBundle(requireArguments())
                val lessonTitle = args.categoryTitle ?: ""


                // Execute background work using coroutines
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    val categoryList =
                        extractCategoryListForLessonTitle(it.grammarLessons, lessonTitle)

                    // Update UI on the main thread
                    launch(Dispatchers.IO) {
                        // Initialize CategoryAdapter with extracted categories
                        categoryAdapter =
                            CategoryAdapter(requireContext(),categoryList) { clickedCategory ->
                                onCategoryItemClicked(clickedCategory)
                            }

                        // Set up RecyclerView with CategoryAdapter
                        binding.rvCategory.apply {
                            setHasFixedSize(true)
                            layoutManager = GridLayoutManager(requireContext(), 2)
                            adapter = categoryAdapter
                        }
                    }
                }


            }
        })
    }

    // Extracts category list for the specified lesson title from the provided list of lessons
    private fun extractCategoryListForLessonTitle(
        lessons: List<GrammarLessonItem>,
        targetLessonTitle: String
    ): List<GrammarLessonItem> {
        val categoryList = mutableListOf<GrammarLessonItem>()
        for (lesson in lessons) {
            if (lesson.lessonTitle == targetLessonTitle) {
                // Add categories of the current lesson
                lesson.categories?.let { categories ->
                    categoryList.addAll(categories)
                    // Recursively extract categories from nested categories
                    for (category in categories) {
                        category.categories?.let {
                            categoryList.addAll(
                                extractCategoryListForLessonTitle(
                                    it,
                                    targetLessonTitle
                                )
                            )
                        }
                    }
                }
            }
        }
        return categoryList
    }

    // Handles click on a category item
    private fun onCategoryItemClicked(clickedCategory: GrammarLessonItem) {
        // Show interstitial ad
        AdManager.showInterstitialAd(requireActivity()) {
            // Once the interstitial ad is dismissed, navigate to the LessonFragment
            val action = CategoryFragmentDirections.actionCategoryFragmentToLessonFragment(clickedCategory)
            findNavController().navigate(action)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

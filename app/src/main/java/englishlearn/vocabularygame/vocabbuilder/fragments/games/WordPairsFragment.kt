package englishlearn.vocabularygame.vocabbuilder.fragments.games


import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.models.games.WordPair
import englishlearn.vocabularygame.vocabbuilder.ui.viewmodel.WordPairsViewModel
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil

class WordPairsFragment : Fragment(), View.OnClickListener {

    private lateinit var wordPairs: List<WordPair>
    private var selectedWordTextView: TextView? = null
    private var correctAnswerTextView: TextView? = null
    private lateinit var resultTextView: TextView
    private var correctAnswersList = mutableListOf<String>()
    private var solvedWordsMap = mutableMapOf<String, Boolean>()

    private lateinit var wordTextViews: List<TextView>
    private lateinit var definitionTextViews: List<TextView>

    private val viewModel: WordPairsViewModel by activityViewModels()

    // category data from arguments
    private var selectedCategory: String? = null
    private lateinit var adView: AdView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_word_pairs, container, false)
        resultTextView = view.findViewById(R.id.correct_answer_text_view)

        // Retrieve category from arguments
        selectedCategory = arguments?.getString("selectedCategory")

        context?.let { viewModel.fetchCategoriesFromLocal(it) }
        // Observe LiveData
        viewModel.categories.observe(viewLifecycleOwner, Observer { categories ->
            // Update UI with categories data
            Log.d("WordPairs", "Categories observed: $categories")
        })

        viewModel.wordPairs.observe(viewLifecycleOwner) { wordPairs ->
//            Filter word pairs for the selected category
            val selectedCategoryWordPairs =
                wordPairs.categories.firstOrNull { it.name == selectedCategory }?.words
                    ?: emptyList()
            this.wordPairs = selectedCategoryWordPairs
        }

//*/            // Get the latest categories from the ViewModel
//            val categories = viewModel.categories.value
//            // Check if categories are not null and not empty
//            if (categories != null && categories.isNotEmpty()) {
//                // Find the category matching the selected category name
//                val selectedCategory = categories.find { it.name == selectedCategory }
//
//                // Check if the selected category is found and it has words
//                if (selectedCategory != null && selectedCategory.words.isNotEmpty()) {
//                    wordPairs = selectedCategory.words
//                }
//            }j

        // Load the AdView
        adView = view.findViewById(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        // Load interstitial ad
        AdManager.loadInterstitialAd(requireContext(), getString(R.string.admob_interstitial)) {}




        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // Initialize wordTextViews and definitionTextViews here
        wordTextViews = listOf(
            requireView().findViewById(R.id.word1_text_view),
            requireView().findViewById(R.id.word2_text_view),
            requireView().findViewById(R.id.word3_text_view),
            requireView().findViewById(R.id.word4_text_view),
            requireView().findViewById(R.id.word5_text_view)
        )

        definitionTextViews = listOf(
            requireView().findViewById(R.id.definition1_text_view),
            requireView().findViewById(R.id.definition2_text_view),
            requireView().findViewById(R.id.definition3_text_view),
            requireView().findViewById(R.id.definition4_text_view),
            requireView().findViewById(R.id.definition5_text_view)
        )

        displayWordPairs()

        // Find and set click listener for the refresh button
        view.findViewById<Button>(R.id.refresh_button).setOnClickListener {
            refreshData()
        }
        // Show or hide the correct_answer_text_view based on the state of the correct answer list
        updateCorrectAnswerTextViewVisibility()

        // Apply animation when the app loads
        val animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
        view.startAnimation(animation)
    }

    private fun refreshData() {
        clearGameData()
        // and update the UI accordingly
        wordPairs = generateRandomWordPairs()
        displayWordPairs()
        // Update the visibility of correct_answer_text_view after refreshing data
        updateCorrectAnswerTextViewVisibility()
        VibrationUtil.vibrate(requireContext(), 50)
    }

    private fun generateRandomWordPairs(): List<WordPair> {
        // Add your logic here to generate random word pairs
        // This is just a sample implementation
        val shuffledPairs = wordPairs.shuffled()
        return shuffledPairs.take(5) // Take 5 random word pairs
    }

    private fun updateCorrectAnswerTextViewVisibility() {
        val correctAnswerTextView = view?.findViewById<TextView>(R.id.correct_answer_text_view)
        if (correctAnswersList.isEmpty()) {
            correctAnswerTextView?.text = "Correct answer list is empty"
            correctAnswerTextView?.visibility = View.VISIBLE
        } else {
            correctAnswerTextView?.visibility = View.GONE
        }
    }

    private fun clearGameData() {
        // Clear all word TextViews
        wordTextViews.forEach { wordTextView ->
            wordTextView.isSelected = false
            wordTextView.isEnabled = true
            wordTextView.alpha = 1.0f
            wordTextView.setBackgroundResource(R.drawable.rounded_border_background_white)
        }

        // Clear all definition TextViews
        definitionTextViews.forEach { definitionTextView ->
            definitionTextView.isEnabled = true
            definitionTextView.setBackgroundResource(R.drawable.rounded_border_background_white)
        }

        // Clear result text
        resultTextView.text = ""

        // Clear previous selections and states
        correctAnswersList.clear()
        solvedWordsMap.clear()

        // Reset variables
        selectedWordTextView = null
        correctAnswerTextView = null
    }

    override fun onClick(view: View?) {
        when (view?.tag) {
            "word" -> handleWordClick(view as TextView)
            "definition" -> handleDefinitionClick(view as TextView)
        }
    }

    private fun handleWordClick(wordTextView: TextView) {
        // If the word is already disabled or selected, return early
        if (!wordTextView.isEnabled || wordTextView.isSelected) {
            return
        }

        // Reset the previous selections
        resetPreviousSelections()

        // Highlight the selected word
        wordTextView.isSelected = true
        wordTextView.setBackgroundResource(R.drawable.selected_background_drawable)
        selectedWordTextView = wordTextView

        // Check if the exact word has a correct answer
        val word = wordTextView.text.toString()
        if (correctAnswersList.any { it.startsWith("$word") }) {
            // If a correct answer is found, disable clickability
            wordTextView.isEnabled = false
        }

        // Vibrate
        VibrationUtil.vibrate(requireContext(), 50)

        // Load animation from XML resource
        val animation = AnimationUtils.loadAnimation(requireContext(), R.anim.mix_anim)

        // Apply animation to wordTextView
        wordTextView.startAnimation(animation)
    }

    private fun resetPreviousSelections() {
        // Disable the previous selected word if it has been correctly answered
        selectedWordTextView?.let {
            val word = it.text.toString()
            if (correctAnswersList.any { it.startsWith("$word") }) {
                it.isEnabled = false
                it.alpha = 0.5f
            }
        }

        // Reset UI elements
        selectedWordTextView?.apply {
            isSelected = false
            setBackgroundResource(R.drawable.rounded_border_background_white)
        }

        correctAnswerTextView?.apply {
            setBackgroundResource(R.drawable.rounded_border_background_white)
            isEnabled = false
        }

        definitionTextViews.forEach { definitionTextView ->
            definitionTextView.isEnabled = true
            definitionTextView.setBackgroundResource(R.drawable.rounded_border_background_white)
        }

        // Clear previous selections and states
        // Clear result text
//        resultTextView.text = ""

        // Clear result text and reset variables
        // resultTextView.text = ""
        correctAnswerTextView = null
        selectedWordTextView = null

    }


    private fun handleDefinitionClick(definitionTextView: TextView) {
        selectedWordTextView?.let { selectedWordTextView ->
            val selectedWord = selectedWordTextView.text.toString()
            val selectedWordIndex = wordPairs.indexOfFirst { it.word == selectedWord }
            if (selectedWordIndex != -1) {
                val selectedDefinition = definitionTextView.text.toString()
                val correctDefinition = wordPairs[selectedWordIndex].definition
                if (selectedDefinition == correctDefinition) {
                    val answer = "$selectedWord - $selectedDefinition"
                    if (!correctAnswersList.contains(answer)) {
                        correctAnswersList.add(answer)
//                        resultTextView.text = correctAnswersList.joinToString("\n")
                        resultTextView.text = correctAnswersList.joinToString("\n--------------------\n")

                    }
                    // Call resetPreviousSelections() after correct answer
                    resetPreviousSelections()

                    // Set the background of the correct definition to green
                    definitionTextView.setBackgroundResource(R.drawable.rounded_border_correct)
                    correctAnswerTextView = definitionTextView

                    // Disable all other definition TextViews
                    disableAllDefinitionTextViewsExcept(definitionTextView)
                } else {
                    // If the answer is wrong, set its background to red
                    definitionTextView.setBackgroundResource(R.drawable.rounded_border_wrong)
                    correctAnswerTextView = definitionTextView
                }
                definitionTextView.isEnabled = false
            }
        }

        // Vibrate
        VibrationUtil.vibrate(requireContext(), 50)

        // Apply animation
        definitionTextView.startAnimation(
            AnimationUtils.loadAnimation(
                requireContext(),
                R.anim.mix_anim
            )
        )
    }

    private fun disableAllDefinitionTextViewsExcept(definitionTextView: TextView) {
        definitionTextViews.forEach { textView ->
            if (textView != definitionTextView) {
                textView.isEnabled = false
                textView.setBackgroundResource(R.drawable.rounded_border_wrong)
            }
        }
    }

    private fun displayWordPairs() {
        // Get the latest categories from the ViewModel
        val categories = viewModel.categories.value

        // Check if categories are not null and not empty
        if (categories != null && categories.isNotEmpty()) {
            // Find the category matching the selected category name
            val selectedCategory = categories.find { it.name == selectedCategory }

            // Check if the selected category is found and it has words
            if (selectedCategory != null && selectedCategory.words.isNotEmpty()) {
                // Assign word pairs to the fragment variable
                wordPairs = selectedCategory.words
                // Shuffle the word pairs list for the selected category
                val shuffledPairs = wordPairs.shuffled()

                // Take the first 5 shuffled word pairs
                val selectedPairs = shuffledPairs.take(5)

                // Shuffle the definitions within these 5 pairs
                val shuffledDefinitions = selectedPairs.map { it.definition }.shuffled()

                // Assign shuffled definitions to the TextViews
                for (i in wordTextViews.indices) {
                    if (i < selectedPairs.size && i < shuffledDefinitions.size) {
                        val wordTextView = wordTextViews[i]
                        val definitionTextView = definitionTextViews[i]

                        val wordPair = selectedPairs[i]
                        val definition = shuffledDefinitions[i]

                        wordTextView.text = wordPair.word
                        definitionTextView.text = definition

                        wordTextView.tag = "word"
                        definitionTextView.tag = "definition"

                        wordTextView.setOnClickListener(this)
                        definitionTextView.setOnClickListener(this)
                    }
                }
            } else {
                // Show a message if no words found in the selected category
                showMessage("No words found in the selected category: $selectedCategory")
            }
        } else {
            // Show a message if no categories found
            showMessage("No categories found")
        }
    }

    private fun showMessage(message: String) {
        // Check if the fragment is attached to a context
        if (isAdded && activity != null) {
            // Display the message using Toast
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        } else {
            // Log a warning if the fragment is not attached
            Log.w("WordScrambleFragment", "Fragment not attached to a context")
        }
    }

    // sho asd onpuase
    override fun onPause() {
        super.onPause()
        // Show interstitial ad when the fragment is stopped (i.e., when the user navigates away from the fragment)
        AdManager.showInterstitialAd(requireActivity()) {
        }
    }



}

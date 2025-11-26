package englishlearn.vocabularygame.vocabbuilder.fragments.flashcard

import AdManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.data.entities.IeltsWordEntity
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.utils.copyToClipboard
import englishlearn.vocabularygame.vocabbuilder.utils.speakText
import englishlearn.vocabularygame.vocabbuilder.viewmodel.IeltsWordViewModel
import java.util.Locale

class FlashcardDetailsFragment : Fragment() {

    private lateinit var word: IeltsWordEntity
    private val viewModel: IeltsWordViewModel by activityViewModels()

    private lateinit var tts: TextToSpeech


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            word = requireNotNull(it.getParcelable("word")) { "WordEntity cannot be null" }
        }
    }

    private lateinit var adView: AdView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.flashcard_details, container, false)

        // Initialize the Mobile Ads SDK
        MobileAds.initialize(requireContext())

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

//        // Observe the updatedWordItem LiveData from the ViewModel
//        viewModel.updatedWordItem.observe(viewLifecycleOwner) { updatedItem ->
//            // Log the updated item's favorite status
//            Log.d(
//                "FlashcardDetails",
//                "Updated word ${updatedItem.name} isFavorite: ${updatedItem.isFavorite}"
//            )
//        }

// Initialize TextToSpeech
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Set language to English
                val result = tts.setLanguage(Locale.ENGLISH)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Language not supported")
                } else {
                    // Set speech rate to a slower value
                    tts.setSpeechRate(0.7f)
                }
            } else {
                Log.e("TTS", "Initialization failed")
            }
        }


        // Access the TextViews and ImageView in the layout
        val titleTextView: TextView = view.findViewById(R.id.titleTextView)
        val descriptionTextView: TextView = view.findViewById(R.id.descriptionTextView)
        val exampleTextView: TextView = view.findViewById(R.id.exampleTextView) // Add this line

        val speakerIcon: ImageView = view.findViewById(R.id.speakerIcon)
        val favoriteIcon: ImageView = view.findViewById(R.id.favoriteIcon)


        // Set text for title and description
        titleTextView.text = word.name
        descriptionTextView.text = word.definition
        exampleTextView.text = word.example

        // Click listener for definition
        descriptionTextView.setOnClickListener {
            speakText(requireContext(), word.definition, tts, 0.7f) // Speak definition text
            // Apply animation to the speaker icon
            val clickAnimation = AnimationUtils.loadAnimation(context, R.anim.mix_anim)
            descriptionTextView.startAnimation(clickAnimation)

            context?.let { it1 -> copyToClipboard(it1, descriptionTextView.toString()) }
            VibrationUtil.vibrate(requireContext(), 50) // Uncomment this if needed

        }

// Click listener for example
        exampleTextView.setOnClickListener {
            speakText(requireContext(), word.example, tts, 0.7f) // Speak example text
            // Apply animation to the example speaker icon
            val clickAnimation = AnimationUtils.loadAnimation(context, R.anim.mix_anim)
            exampleTextView.startAnimation(clickAnimation)
            VibrationUtil.vibrate(requireContext(), 50) // Uncomment this if needed
        }



        speakerIcon.setOnClickListener {
            speakText(
                requireContext(),
                word.name.toString(),
                tts,
                0.7f
            ) // Assuming tts is your TextToSpeech instance

            // Apply  animation to the speaker icon
            val clickAnimation = AnimationUtils.loadAnimation(context, R.anim.click_animation)
            speakerIcon.startAnimation(clickAnimation)
            VibrationUtil.vibrate(requireContext(), 50) // Uncomment this if needed
        }

        // Set the initial state of the favorite icon based on the isFavorite property
        favoriteIcon.setImageResource(if (word.isFavorite) R.drawable.bookmark_fill else R.drawable.ic_bookmark)

        favoriteIcon.setOnClickListener {
            // Toggle the favorite status
//            word.isFavorite = !word.isFavorite
            // Update the favorite icon drawable
            favoriteIcon.setImageResource(if (word.isFavorite) R.drawable.ic_bookmark else R.drawable.bookmark_fill)
            // Notify the ViewModel about the change in favorite status
            viewModel.toggleFavoriteStatus(word)
            // Update the ViewModel with the changed item
            viewModel.updateWordItem(word)

            // Update the bookmark icon
            val animation = AnimationUtils.loadAnimation(context, R.anim.glow_animation)
            favoriteIcon.startAnimation(animation)

            // Log the current state of the isFavorite property
//            Log.d("Bookmark", "Word ${word.name} isFavorite: ${word.isFavorite}")
            // You may want to add vibration feedback here
            VibrationUtil.vibrate(requireContext(), 50) // Uncomment this if needed
        }


    }

//    companion object {
//        private const val ARG_WORD = "word"
//        fun newInstance(word: IeltsWordEntity): FlashcardDetailsFragment {
//            val fragment = FlashcardDetailsFragment()
//            val args = Bundle()
//            args.putParcelable(ARG_WORD, word)
//            fragment.arguments = args
//            return fragment
//        }
//    }


    // sho asd onpuase
    override fun onPause() {
        super.onPause()
        // Show interstitial ad when the fragment is stopped (i.e., when the user navigates away from the fragment)
        AdManager.showInterstitialAd(requireActivity()) {
        }
        tts.stop()
    }



}
package englishlearn.vocabularygame.vocabbuilder.fragments.flashcard

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.data.datasource.DataSourceType
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.utils.speakText
import englishlearn.vocabularygame.vocabbuilder.viewmodel.IeltsWordViewModel

// mainly it is ietls flashcard freagmetn deaflu flashcard freagmetn
class FlashcardFragment : Fragment() {

    private val viewModel: IeltsWordViewModel by activityViewModels()
    private lateinit var tts: TextToSpeech

    // Define a variable to store the current word
    private var currentWord: String? = null
    private lateinit var adView: AdView



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val rootView = inflater.inflate(R.layout.flashcard_fragment, container, false)


        // Initialize the Mobile Ads SDK
        MobileAds.initialize(requireContext())

        // Load the AdView
        adView = rootView.findViewById(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        // Apply animation to the root view
        val animation = AnimationUtils.loadAnimation(requireContext(), R.anim.popup_anim)
        rootView.startAnimation(animation)

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize TextToSpeech mal evoice
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
            } else {
                Log.e("TTS", "Initialization failed")
            }
        }


        // Observe the data from ViewModel
        viewModel.data.observe(viewLifecycleOwner, Observer { words ->

            if (words.isNotEmpty()) {
                // Randomly select a word from the list
                val randomIndex = (0 until words.size).random()
                val randomWord = words[randomIndex]

                // Display the randomly selected word in the flashcard
                randomWord.name?.let { showFlashcard(view.findViewById(R.id.flashcardTitle), it) }

            } else {
                // Fetch data if the list is empty
                viewModel.fetchWordItems(DataSourceType.SQLITE, null, requireContext())
            }
        })

        // hide all except framelayout when navigate there .
        fun hideAllExceptFrameLayout(view: View) {
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) {
                    val child = view.getChildAt(i)
                    if (child !is FrameLayout) {
                        child.visibility = View.GONE
                    }
                }
            }
        }

        // Handle "Not Remember" button click
        view.findViewById<View>(R.id.notRememberButton).setOnClickListener {
            animateButtonPress(it)
            VibrationUtil.vibrate(requireContext(), 50)

            // Find the FrameLayout in your activity or fragment
//            hideAllExceptFrameLayout(view)

            // Navigate to the details page for the current flashcard
            val currentFlashcard =
                viewModel.data.value?.find { it.name == requireNotNull(view.findViewById<TextView>(R.id.flashcardTitle)?.text) }

            currentFlashcard?.let {
                val action =
                    FlashcardFragmentDirections.actionFlashCardFragmentToFlashcardDetailsFragment(it)
                findNavController().navigate(action)
            }
//            currentFlashcard?.let {
//                val flashcardDetailsFragment = FlashcardDetailsFragment.newInstance(it)
//                requireActivity().supportFragmentManager.beginTransaction()
//                    .replace(R.id.detailFragmentContainer, flashcardDetailsFragment)
//                    .addToBackStack(null)
//                    .commit()
//            }
//

        }
        // Handle "Remember" button click
        view.findViewById<View>(R.id.rememberButton).setOnClickListener {
            animateButtonPress(it)
            VibrationUtil.vibrate(requireContext(), 50)
            // Show the next random word
            viewModel.data.value?.let { words ->
                if (words.isNotEmpty()) {
                    // Randomly select a word from the list
                    val randomIndex = (0 until words.size).random()
                    val randomWord = words[randomIndex]
                    // Display the randomly selected word in the flashcard
                    // Display the randomly selected word in the flashcard with animation
                    randomWord.name?.let { it1 ->
                        showFlashcard(
                            view.findViewById(R.id.flashcardTitle),
                            it1
                        )
                    }
                    // Store the current word
                    currentWord = randomWord.name
                }
            }
        }

        // Handle title text click to speak the word
        view.findViewById<TextView>(R.id.flashcardTitle)?.setOnClickListener {
            val word = view.findViewById<TextView>(R.id.flashcardTitle)?.text.toString()
            animateButtonPress(it)
            VibrationUtil.vibrate(requireContext(), 50)
//            speakText(word)
            speakText(requireContext(), word.toString(), tts, 0.7f)
            // Apply animation to the title text
//            val animation = AnimationUtils.loadAnimation(requireContext(), R.anim.bounce_anim)
//            view.findViewById<TextView>(R.id.flashcardTitle)?.startAnimation(animation)
        }
    }

    private fun showFlashcard(textView: TextView, newWord: String) {
        val animation = AnimationUtils.loadAnimation(requireContext(), R.anim.popup_anim)
        textView?.startAnimation(animation)
        // Set the new word to the title text view
        textView.text = newWord
    }


}


private const val ANIMATION_DURATION = 150L
private fun animateButtonPress(view: View) {
    val scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 0.9f)
    val scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 0.9f)
    scaleDownX.duration = ANIMATION_DURATION
    scaleDownY.duration = ANIMATION_DURATION

    val scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1f)
    val scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1f)
    scaleUpX.duration = ANIMATION_DURATION
    scaleUpY.duration = ANIMATION_DURATION

    val fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0.5f, 1f)
    fadeIn.duration = ANIMATION_DURATION / 2

    val fadeOut = ObjectAnimator.ofFloat(view, "alpha", 1f, 0.5f)
    fadeOut.duration = ANIMATION_DURATION / 2

    val scaleDown = AnimatorSet()
    scaleDown.play(scaleDownX).with(scaleDownY).with(fadeIn)

    val scaleUp = AnimatorSet()
    scaleUp.play(scaleUpX).with(scaleUpY).with(fadeOut)
    scaleUp.startDelay = ANIMATION_DURATION / 2

    val animatorSet = AnimatorSet()
    animatorSet.play(scaleDown).before(scaleUp)
    animatorSet.addListener(object : AnimatorListenerAdapter() {
        override fun onAnimationEnd(animation: Animator, isReverse: Boolean) {
            view.alpha = 1f // Reset alpha to default value
        }
    })
    animatorSet.start()
}
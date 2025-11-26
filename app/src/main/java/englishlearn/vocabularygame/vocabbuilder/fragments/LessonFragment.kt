package englishlearn.vocabularygame.vocabbuilder.fragments

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import englishlearn.vocabularygame.vocabbuilder.MainActivity
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.GrammarLessonStepAdapter
import englishlearn.vocabularygame.vocabbuilder.databinding.FragmentLessonBinding
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class LessonFragment : Fragment() {

    private var _binding: FragmentLessonBinding? = null
    private val binding get() = _binding!!

    private val args: LessonFragmentArgs by navArgs()

    private lateinit var grammarLessonStepAdapter: GrammarLessonStepAdapter

    private var nativeAds: MutableList<NativeAd> = mutableListOf()
//    private lateinit var adLoader: AdLoader
    private var adLoader: AdLoader? = null

    private var adLoadingJob: Job? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Load settings
        LoadSettings.loadTheme(requireContext())

        // Inflate the layout for this fragment
        _binding = FragmentLessonBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize AdMob
//        MobileAds.initialize(requireContext())

        initUI()
        handleButtons()


        // Create a TextToSpeech instance
        val tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Configure TextToSpeech here if needed
            } else {
                Log.e("TTS", "Initialization failed")
            }
        }


        // Initialize the adapter
        grammarLessonStepAdapter = GrammarLessonStepAdapter(
            requireContext(),
            args.grammarLessonItem,
            tts,
            nativeAds,
        )

        // Set RecyclerView
        binding.rvLessonStep.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(requireContext())
            adapter = grammarLessonStepAdapter
        }

        // Load native ads in the background
//        loadNativeAds()
        initializeAdLoaderIfRequired()

        // Update title
        binding.tvLessonTitle.text = args.grammarLessonItem.lessonTitle.toString()

    }


    private fun handleButtons() {
        binding.tvLessonTitle.setOnClickListener {
            Log.d("handleButtons", "tvLessonTitle clicked")
            val popped = findNavController().popBackStack()
            Log.d("handleButtons", "popBackStack() called, popped: $popped")
        }
    }

    private fun initUI() {
        binding.tvLessonTitle.animation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_down_anim)
    }

    override fun onResume() {
        super.onResume()
        MainActivity.appBarLayout.visibility = View.GONE
        loadNativeAdsInBackground()
    }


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
        grammarLessonStepAdapter.stopTextToSpeech()
        adLoadingJob?.cancel()
    }


    override fun onDestroy() {
        super.onDestroy()
        MainActivity.appBarLayout.visibility = View.VISIBLE
        _binding = null
//        adLoader = null
        // Release native ads
        nativeAds.forEach { ad ->
            ad.destroy()
        }
        nativeAds.clear() // Clear the native ads list
    }


}

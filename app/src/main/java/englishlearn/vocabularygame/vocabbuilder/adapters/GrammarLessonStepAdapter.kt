package englishlearn.vocabularygame.vocabbuilder.adapters

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLessonItem
import englishlearn.vocabularygame.vocabbuilder.models.lesson.Step
import englishlearn.vocabularygame.vocabbuilder.utils.Category
import englishlearn.vocabularygame.vocabbuilder.utils.Constants
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.copyToClipboard
import englishlearn.vocabularygame.vocabbuilder.utils.speakText

class GrammarLessonStepAdapter(
    private val context: Context,
    private var grammarLesson: GrammarLessonItem,
    private val tts: TextToSpeech,
    private val nativeAds: MutableList<NativeAd>,

    ) :
    Adapter<GrammarLessonStepAdapter.GrammarLessonViewHolder>() {

    private var titleSize: Float = Constants.FONT_SIZE_TITLE
    private var subtitleSize: Float = Constants.FONT_SIZE_SUB_TITLE
    private var descriptionSize: Float = Constants.FONT_SIZE_DESCRIPTION
    private var definitionSize: Float = Constants.FONT_SIZE_DEFINITION

    private val adInterval: Int = 10


    init {
        initFontSize()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GrammarLessonViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.grammar_lesson_step_item, parent, false)
        return GrammarLessonViewHolder(view)
    }


//    fun setData(nativeAds: MutableList<NativeAd>) {
//        // Clear existing data and add native ads
//        this.nativeAds.clear()
//        this.nativeAds.addAll(nativeAds)
//        notifyDataSetChanged() // Notify the adapter that the data has changed
//    }


//    override fun getItemCount(): Int {
//        // Add the number of regular items plus the number of ads
//        return grammarLesson.steps.size + getNumberOfAds()
//    }

//    override fun getItemCount(): Int {
//        // Calculate the total count of items dynamically
//        val regularItemCount = grammarLesson.steps.size
//        val adCount = regularItemCount / adInterval
//        return regularItemCount + adCount
//    }

    override fun getItemCount(): Int {
        // Return the number of regular items
        return grammarLesson.steps?.size ?: 0

    }


    override fun onBindViewHolder(holder: GrammarLessonViewHolder, position: Int) {
        // Ensure grammarLesson.steps is not null and position is within bounds
        if (grammarLesson.steps != null && position < grammarLesson.steps!!.size) {
            val currentLessonStep = grammarLesson.steps!![position]
            holder.bindRegularItemData(currentLessonStep)

            // Insert native ad if needed
            if (shouldInsertAd(position)) {
                // Fetch native ad if available
                val nativeAd = getNativeAd()
                if (nativeAd != null) {
                    holder.bindNativeAdData(nativeAd)
                }
            }

            // Hide vertical line if there are no regular items left at the bottom
            if (position == itemCount - 1) {
                holder.verticalLine.visibility = View.GONE
            } else {
                holder.verticalLine.visibility = View.VISIBLE
            }
        }
    }


    // Method to determine if a native ad should be inserted at the given position
//    private fun shouldInsertAd(position: Int): Boolean {
//        // Insert native ad at appropriate intervals, for example, every 10 items
//        return (position + 1) % 10 == 0
//    }

    private fun shouldInsertAd(position: Int): Boolean {
        // Insert native ad at positions 10, 20, 30, and so on
        return (position + 1) % adInterval == 0
    }


    // Method to fetch the next available native ad
    private fun getNativeAd(): NativeAd? {
        // Fetch the next native ad from the list of available ads
        return if (nativeAds.isNotEmpty()) {
            nativeAds.removeAt(0) // Remove and return the first native ad from the list
        } else {
            null // Return null if no native ads are available
        }
    }


    inner class GrammarLessonViewHolder(itemView: View) : ViewHolder(itemView) {
        val lessonDescription: TextView = itemView.findViewById(R.id.tvLessonTitle)
        val lessonSubtitle: TextView = itemView.findViewById(R.id.tvLessonSubtitle)
        val lessonExplanation: TextView = itemView.findViewById(R.id.tvLessonExplanation)
        val lessonExample: TextView = itemView.findViewById(R.id.tvLessonExample)
        val lessonExample2: TextView = itemView.findViewById(R.id.tvLessonExample2)

        val verticalLine: ImageView = itemView.findViewById(R.id.ivVerticalLine)


        fun bindRegularItemData(currentStep: Step) {
            // Bind data for regular items to the view holder
            // Get the current step from the lesson

            lessonDescription.text = currentStep.title
            lessonSubtitle.text = currentStep.subtitle
            lessonExplanation.text = currentStep.explanation



            //set font size
            lessonDescription.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSize)
            lessonSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, subtitleSize)
            lessonExplanation.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)
            lessonExample.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)
            lessonExample2.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)


            // Set visibility of subtitle TextView
            if (currentStep.subtitle?.isEmpty() == true || currentStep.subtitle.isNullOrEmpty()) {
                lessonSubtitle.visibility = View.GONE
            } else {
                lessonSubtitle.visibility = View.VISIBLE
                lessonSubtitle.text = currentStep.subtitle
            }



            if (currentStep.secondExample.isEmpty()) {
                lessonExample2.visibility = View.GONE
                lessonExample2.text = ""
            } else {
                lessonExample2.visibility = View.VISIBLE
                lessonExample2.text = currentStep.secondExample
            }

            if (currentStep.example.isEmpty()) {
                lessonExample.visibility = View.GONE
            } else {
                lessonExample.visibility = View.VISIBLE
                lessonExample.text = currentStep.example
            }



            //copy to clipboard
            lessonExample.setOnClickListener {

                val textToSpeak = currentStep.example
                speakText(context, textToSpeak, tts)
                copyToClipboard(context, lessonExample.text.toString())
                Toast.makeText(context, "Text Copied...", Toast.LENGTH_SHORT).show()
            }
            lessonExample2.setOnClickListener {
                val textToSpeak = currentStep.secondExample
                textToSpeak?.let { it1 -> speakText(context, it1, tts) }

                copyToClipboard(context, lessonExample.text.toString())
                Toast.makeText(context, "Text Copied...", Toast.LENGTH_SHORT).show()
            }




            //animation
            itemView.animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)

        }


        fun bindNativeAdData(nativeAd: NativeAd) {
            // Inflate the Google's sample native ad layout
            val adView = LayoutInflater.from(itemView.context)
                .inflate(R.layout.native_ad_layout, null) as NativeAdView
            adView.headlineView = adView.findViewById(R.id.ad_headline)
            adView.bodyView = adView.findViewById(R.id.ad_body)
            adView.mediaView = adView.findViewById(R.id.ad_media)
            adView.advertiserView = adView.findViewById(R.id.ad_advertiser)

            val adMediaView = adView.findViewById<MediaView>(R.id.ad_media)

            // Set a predefined aspect ratio or adjust as needed
            val aspectRatioWidth = 16
            val aspectRatioHeight = 9

            // Calculate and set dynamic height for MediaView
            val screenWidth = itemView.context.resources.displayMetrics.widthPixels
            val calculatedHeight =
                (screenWidth / aspectRatioWidth.toDouble() * aspectRatioHeight.toDouble()).toInt()

            // Get the existing LayoutParams of the MediaView
            val layoutParams = adMediaView.layoutParams

            // Check if the existing LayoutParams are of the correct type
            if (layoutParams is ViewGroup.LayoutParams) {
                // Set the calculated height to the LayoutParams
                layoutParams.height = calculatedHeight
                // Apply the LayoutParams back to the MediaView
                adMediaView.layoutParams = layoutParams
            }

            // Register the native ad with the ad view
            adView.setNativeAd(nativeAd)

            // Add the native ad view to the container
            addNativeAdView(adView)

            // Handle click events on the NativeAdView
            adView.setOnClickListener {
                // Handle the click event here
                // For example, you can start an activity or open a URL
            }
        }        // Method to add the native ad view to the layout

        fun addNativeAdView(adView: NativeAdView) {
            val adContainer = itemView.findViewById<FrameLayout>(R.id.native_ad_container)
            adContainer.removeAllViews() // Remove any existing views
            adContainer.addView(adView) // Add the native ad view to the container
        }


    }

    private fun initFontSize() {
        //load font size from local
        val sliderTitleValue = LoadSettings.getFontSize(context, Category.FS_TITLE)
        val sliderSubTitleValue = LoadSettings.getFontSize(context, Category.FS_SUB_TITLE)
        val sliderDescriptionValue = LoadSettings.getFontSize(context, Category.FS_DESCRIPTION)
        val sliderCommandValue = LoadSettings.getFontSize(context, Category.FS_COMMAND)

        titleSize = Constants.FONT_SIZE_TITLE + sliderTitleValue
        subtitleSize = Constants.FONT_SIZE_TITLE + sliderSubTitleValue
        descriptionSize = Constants.FONT_SIZE_DESCRIPTION + sliderDescriptionValue
        definitionSize = Constants.FONT_SIZE_DEFINITION + sliderCommandValue

    }

    // Method to stop TextToSpeech
    fun stopTextToSpeech() {
        tts.stop()
    }


}

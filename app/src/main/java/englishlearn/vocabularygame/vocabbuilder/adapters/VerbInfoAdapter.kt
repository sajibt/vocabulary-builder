package englishlearn.vocabularygame.vocabbuilder.adapters

import android.annotation.SuppressLint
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
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.diffcb.VerbItemDiffCallback
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity
import englishlearn.vocabularygame.vocabbuilder.utils.Category
import englishlearn.vocabularygame.vocabbuilder.utils.Constants
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.utils.copyToClipboard

class VerbInfoAdapter(
    private val context: Context,
    private var verbList: List<VerbConjugationEntity>,
    private val tts: TextToSpeech,
    private val bookmarkClickListener: BookmarkClickListener,
    private val nativeAds: MutableList<NativeAd>? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {


    private var titleSize: Float = Constants.FONT_SIZE_TITLE
    private var subTitleSize: Float = Constants.FONT_SIZE_SUB_TITLE
    private var descriptionSize: Float = Constants.FONT_SIZE_DESCRIPTION
    private var definitionSize: Float = Constants.FONT_SIZE_DEFINITION


    //admob ads interval
    private val adInterval: Int = 10

    companion object {
        private const val VIEW_TYPE_ITEM = 0
        private const val VIEW_TYPE_NATIVE_AD = 1
    }

    private val ITEMS_PER_AD = 10


    init {
        initFontSize()
    }


    interface BookmarkClickListener {
        fun onBookmarkClick(item: VerbConjugationEntity)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_ITEM -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.verb_info_item, parent, false)
                VerbInfoViewHolder(view)
            }

            VIEW_TYPE_NATIVE_AD -> {
                val adView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.native_ad_layout, parent, false) as NativeAdView
                NativeAdViewHolder(adView)
            }

            else -> throw IllegalArgumentException("Invalid view type")
        }
    }


    // admob fucntion start here
    private fun getNativeAd(position: Int): NativeAd? {
        val nativeAdPosition = position / (ITEMS_PER_AD + 1)
        return nativeAds?.getOrNull(nativeAdPosition)
    }

    override fun getItemCount(): Int {
        // Calculate the total item count including both word items and native ads
        val nativeAdCount = if (nativeAds != null) (verbList.size / adInterval) else 0
        return verbList.size + nativeAdCount

    }

    override fun getItemViewType(position: Int): Int {
        return if (nativeAds != null && position < verbList.size && (position + 1) % adInterval == 0) {
            VIEW_TYPE_NATIVE_AD
        } else {
            VIEW_TYPE_ITEM
        }
    }

    private fun getPositionWithoutAds(position: Int): Int {
        var adCount = 0
        for (i in 0 until position) {
            if ((i + 1) % adInterval == 0 && i < verbList.size) {
                adCount++
            }
        }
        // Adjust the position to account for the native ads
        return position - adCount
    }
    //ends here


    fun updateBookmarkItem(updatedItem: VerbConjugationEntity) {
        // Find the position of the updated item in the list
        val index = verbList.indexOfFirst { it.id == updatedItem.id }
        if (index != -1) {
            // Update the item at the found position with the new data
            verbList = verbList.toMutableList().apply {
                set(index, updatedItem)
            }
            // Notify the adapter that the item at the specified position has changed
            notifyItemChanged(index)

        }
    }

    fun getWordList(): List<VerbConjugationEntity> {
        return verbList
    }


    // Method to stop TextToSpeech
    fun stopTextToSpeech() {
        tts.stop()
    }

    // Flag to control animation behavior
    private var animateChanges: Boolean = true

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (holder.itemViewType) {
            VIEW_TYPE_ITEM -> {
                if (holder is VerbInfoViewHolder) {
                    // for admob
                    val currentVerb = verbList[position]


                    holder.infinitive.text = currentVerb.infinitive
                    holder.simplePast.text = currentVerb.simplePast
                    holder.pastParticiple.text = currentVerb.pastParticiple
                    holder.example.text = currentVerb.example

                    //set font size
                    holder.infinitive.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSize)
                    holder.simplePast.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)
                    holder.pastParticiple.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)
                    holder.example.setTextSize(TypedValue.COMPLEX_UNIT_SP, subTitleSize)

                    // Text-to-speech functionality
                    holder.simplePast.setOnClickListener {
                        speakText(currentVerb.simplePast)
                        copyToClipboard(context, currentVerb.simplePast)
                    }
                    holder.pastParticiple.setOnClickListener {
                        speakText(currentVerb.pastParticiple)
                        copyToClipboard(context, currentVerb.pastParticiple)
                    }

                    holder.example.setOnClickListener {
                        speakText(currentVerb.example)
                        copyToClipboard(context, currentVerb.example)
                    }

                    holder.speakerIcon.setOnClickListener {
                        val textToSpeak = holder.infinitive.text.toString()
                        englishlearn.vocabularygame.vocabbuilder.utils.speakText(
                            context,
                            textToSpeak,
                            tts
                        )
                        // Use VibrationUtil to vibrate the device for 50 milliseconds
                        VibrationUtil.vibrate(context, 50)
                        // Apply  animation to the speaker icon
                        val clickAnimation = AnimationUtils.loadAnimation(context, R.anim.click_animation)
                        holder.speakerIcon.startAnimation(clickAnimation)

                    }

                    // Toggle favorite icon and handle bookmark click fo rfavorite
                    holder.bookmarkIcon.setImageResource(
                        if (verbList[position].isFavorite) {
                            R.drawable.bookmark_fill // Use filled bookmark icon if item is favorite
                        } else {
                            R.drawable.ic_bookmark // Use regular bookmark icon if item is not favorite
                        }
                    )
                    //favorite fucntionality
                    holder.bookmarkIcon.setOnClickListener {
                        // Toggle favorite status
//            val currentItem = wordList[position]
                        // Update the bookmark icon
                        val animation = AnimationUtils.loadAnimation(context, R.anim.glow_animation)
                        holder.bookmarkIcon.startAnimation(animation)


                        holder.bookmarkIcon.setImageResource(
                            if (currentVerb.isFavorite) {
                                R.drawable.ic_bookmark // Use filled bookmark icon if item is favorite
                            } else {
                                R.drawable.bookmark_fill // Use regular bookmark icon if item is not favorite
                            }
                        )

                        // Notify the listener about the bookmark click
                        bookmarkClickListener.onBookmarkClick(currentVerb)
                    }

                    // Apply animation when app load

                    if (animateChanges) {
                        // Apply animation when app load
                        val animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
                        holder.itemView.startAnimation(animation)
                    }


                }
            }

            VIEW_TYPE_NATIVE_AD -> {
                if (holder is NativeAdViewHolder) {
                    val currentNativeAd = getNativeAd(position)
                    currentNativeAd?.let {
                        holder.populateNativeAdView(it)
                    }
                }
            }
        }


    }


    @SuppressLint("NotifyDataSetChanged")
    fun setFilteredList(newList: List<VerbConjugationEntity>) {
        // Reassign the wordList variable to a new list containing items from the filtered list
        verbList = ArrayList(newList)
        notifyDataSetChanged()
    }

    fun setData(newList: List<VerbConjugationEntity>) {
        // Calculate the difference between the old and new lists
        val diffResult = DiffUtil.calculateDiff(VerbItemDiffCallback(verbList, newList))

        // Update both the original list and the filtered list
        verbList = newList

        // Dispatch the calculated diff result to update only the changed items
        diffResult.dispatchUpdatesTo(this)
    }


    private fun speakText(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }


    fun removeItem(item: VerbConjugationEntity) {
        val newList = verbList.filter { it != item }
        val position = verbList.indexOf(item)
        if (position != -1) {
            verbList = newList
            notifyItemRemoved(position)
        }
    }


    fun setFavoriteItems(favoriteItems: List<VerbConjugationEntity>) {
        // Calculate the difference between the old and new lists
        val diffResult = DiffUtil.calculateDiff(VerbItemDiffCallback(verbList, favoriteItems))
        // Update the wordList with the new list
        verbList = favoriteItems

        // Dispatch the calculated diff result to update only the changed items
        diffResult.dispatchUpdatesTo(this)
    }


    // Method to update bookmark icon for a specific item
    fun updateBookmarkIcon(position: Int, isFavorite: Boolean) {
        // Update the item's favorite status in the list
        verbList[position].isFavorite = isFavorite
        // Temporarily disable animation
        animateChanges = false
        // Notify the adapter that the item at the specified position has changed
        notifyItemChanged(position, isFavorite)
    }

    inner class VerbInfoViewHolder(itemView: View) : ViewHolder(itemView) {
        val infinitive: TextView = itemView.findViewById(R.id.tvInfinitive)
        val simplePast: TextView = itemView.findViewById(R.id.tvSimplePast)
        val example: TextView = itemView.findViewById(R.id.tvExample)
        val pastParticiple: TextView = itemView.findViewById(R.id.tvPastParticiple)
        val bookmarkIcon: ImageView = itemView.findViewById(R.id.ivBookmark)
        val speakerIcon: ImageView = itemView.findViewById(R.id.ivSpeaker)

    }


    // admob native ads view holder
    inner class NativeAdViewHolder(itemView: View) : ViewHolder(itemView) {
        fun populateNativeAdView(nativeAd: NativeAd) {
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
            }
        }

        fun addNativeAdView(adView: NativeAdView) {
            val adContainer = itemView.findViewById<FrameLayout>(R.id.native_ad_container_final)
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

        //title
        titleSize = Constants.FONT_SIZE_TITLE + sliderTitleValue
        //sub title
        subTitleSize = Constants.FONT_SIZE_SUB_TITLE + sliderSubTitleValue
        // description
        descriptionSize = Constants.FONT_SIZE_DESCRIPTION + sliderDescriptionValue
        // definition
        definitionSize = Constants.FONT_SIZE_DEFINITION + sliderCommandValue
    }

}

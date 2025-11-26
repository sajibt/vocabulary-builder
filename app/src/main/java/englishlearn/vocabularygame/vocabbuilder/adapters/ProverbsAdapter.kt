package englishlearn.vocabularygame.vocabbuilder.adapters

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.speech.tts.TextToSpeech
import android.text.TextUtils
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.animation.BounceInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.adapters.diffcb.ProverbsDiffCallback
import englishlearn.vocabularygame.vocabbuilder.data.entities.ProverbEntity
import englishlearn.vocabularygame.vocabbuilder.utils.Category
import englishlearn.vocabularygame.vocabbuilder.utils.Constants
import englishlearn.vocabularygame.vocabbuilder.utils.LoadSettings
import englishlearn.vocabularygame.vocabbuilder.utils.VibrationUtil
import englishlearn.vocabularygame.vocabbuilder.utils.copyToClipboard
import englishlearn.vocabularygame.vocabbuilder.utils.speakText


// git info adapter to wordinfo adapter
class ProverbsAdapter(
    private val context: Context,
    private var wordList: List<ProverbEntity>,
    private val tts: TextToSpeech,
    private val bookmarkClickListener: BookmarkClickListener,
    private val nativeAds: MutableList<NativeAd>? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var titleSize: Float = Constants.FONT_SIZE_TITLE
    private var subTitleSize: Float = Constants.FONT_SIZE_SUB_TITLE
    private var descriptionSize: Float = Constants.FONT_SIZE_DESCRIPTION
    private var definitionSize: Float = Constants.FONT_SIZE_DEFINITION

    //hide descriptoin and speaker icon
    val shouldShowDescription = false
    val isSpeakerButtonVisible = false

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


    // Method to stop TextToSpeech
    fun stopTextToSpeech() {
        tts.stop()
    }


    interface BookmarkClickListener {
        fun onBookmarkClick(item: ProverbEntity)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_ITEM -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.word_info_item, parent, false)
                WordInfoViewHolder(view)
            }

            VIEW_TYPE_NATIVE_AD -> {
                val adView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.native_ad_layout, parent, false) as NativeAdView
                NativeAdViewHolder(adView)
            }

            else -> throw IllegalArgumentException("Invalid view type")
        }
    }


    //    for admob
    private fun getNativeAd(position: Int): NativeAd? {
        val nativeAdPosition = position / (ITEMS_PER_AD + 1)
        return nativeAds?.getOrNull(nativeAdPosition)
    }

    override fun getItemCount(): Int {
        // Calculate the total item count including both word items and native ads
        val nativeAdCount = if (nativeAds != null) (wordList.size / adInterval) else 0
        return wordList.size + nativeAdCount

    }

    override fun getItemViewType(position: Int): Int {
        return if (nativeAds != null && position < wordList.size && (position + 1) % adInterval == 0) {
            VIEW_TYPE_NATIVE_AD
        } else {
            VIEW_TYPE_ITEM
        }
    }

    private fun getPositionWithoutAds(position: Int): Int {
        var adCount = 0
        for (i in 0 until position) {
            if ((i + 1) % adInterval == 0 && i < wordList.size) {
                adCount++
            }
        }
        // Adjust the position to account for the native ads
        return position - adCount
    }
    //ends here


    fun updateWordItem(updatedItem: ProverbEntity) {
        // Find the position of the updated item in the list
        val index = wordList.indexOfFirst { it.id == updatedItem.id }
        if (index != -1) {
            // Update the item at the found position with the new data
            wordList = wordList.toMutableList().apply {
                set(index, updatedItem)
            }
            // Notify the adapter that the item at the specified position has changed
            notifyItemChanged(index)

        }
    }


    fun getWordList(): List<ProverbEntity> {
        return wordList
    }
    private var animateChanges: Boolean = true

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder.itemViewType) {
            VIEW_TYPE_ITEM -> {
                if (holder is WordInfoViewHolder) {
                    // for admob
                    val currentWordInfo = wordList[position]

                    holder.name.text = currentWordInfo.name
                    holder.definition.text = currentWordInfo.definition
                    // change descriptoin type to type
                    holder.example.text = currentWordInfo.example

                    //set font size
                    holder.name.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSize)
                    holder.exampleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, subTitleSize)
                    holder.description.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)
                    holder.example.setTextSize(TypedValue.COMPLEX_UNIT_SP, descriptionSize)
                    holder.definition.setTextSize(TypedValue.COMPLEX_UNIT_SP, definitionSize)

                    // hide description
                    if (shouldShowDescription) {
                        holder.tvline.visibility = View.VISIBLE
                        holder.description.visibility = View.VISIBLE
                    } else {
                        holder.tvline.visibility = View.GONE
                        holder.description.visibility = View.GONE
                    }
                    // Check if the speaker button should be visible for this fragment
                    if (isSpeakerButtonVisible) {
                        holder.speakerIcon.visibility = View.VISIBLE
                        // Reset layout parameters for the name TextView
                        val layoutParams = holder.name.layoutParams as RelativeLayout.LayoutParams
                        layoutParams.addRule(RelativeLayout.ALIGN_PARENT_START)
                        layoutParams.marginEnd = 0
                        holder.name.layoutParams = layoutParams
                    } else {
                        holder.speakerIcon.visibility = View.GONE
                        // Adjust layout parameters for the name TextView when speaker icon is hidden
                        val layoutParams = holder.name.layoutParams as RelativeLayout.LayoutParams
                        layoutParams.addRule(RelativeLayout.START_OF, R.id.ivBookmark)
                        layoutParams.marginEnd = context.resources.getDimensionPixelSize(com.intuit.ssp.R.dimen._3ssp)
                        holder.name.layoutParams = layoutParams
                    }


                    //enable marquee effect
                    holder.definition.isSelected = true

                    //copy to clipboard
                    holder.definition.setOnClickListener {
                        val textToSpeak = holder.definition.text.toString()
                        copyToClipboard(context, textToSpeak)
                        Toast.makeText(context, "Copied...", Toast.LENGTH_SHORT).show()
                        speakText(context, textToSpeak, tts)

                        // Use VibrationUtil to vibrate the device for 50 milliseconds
                        VibrationUtil.vibrate(context, 50)

                        // Toggle text view expansion
                        toggleTextViewExpansion(holder.definition)
                    }

                    // Enable marquee effect initially
                    holder.definition.ellipsize = TextUtils.TruncateAt.MARQUEE
                    // Set long click listener to toggle expansion
                    holder.definition.setOnLongClickListener() {
                        VibrationUtil.vibrate(context, 50)
                        toggleTextViewExpansion(holder.definition)
                        true // Consume the long click event
                    }

                    // Text to speech for title name
                    holder.name.setOnClickListener {
                        val textToSpeak = holder.name.text.toString()
                        speakText(context, textToSpeak, tts)
                        // Use VibrationUtil to vibrate the device for 50 milliseconds
                        VibrationUtil.vibrate(context, 50)
                    }

                    holder.example.setOnClickListener {
                        val textToSpeak = holder.example.text.toString()
                        speakText(context, textToSpeak, tts)
                        // Use VibrationUtil to vibrate the device for 50 milliseconds
                        VibrationUtil.vibrate(context, 50)
                    }

                    //animation was re-rending whoel recycle view this bitch
//        holder.itemView.animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)

//        // add to favorites
//        val currentItem = wordList[position]
//
//        // Initialize bookmark icon based on the current item's favorite status
//        holder.bookmarkIcon.setImageResource(
//            if (currentItem.isFavorite) R.drawable.ic_check else R.drawable.ic_bookmark
//        )


                    // Toggle favorite item
// Toggle favorite item
                    // Toggle favorite icon and handle bookmark click fo rfavorite
                    holder.bookmarkIcon.setImageResource(
                        if (wordList[position].isFavorite) {
                            R.drawable.bookmark_fill // Use filled bookmark icon if item is favorite
                        } else {
                            R.drawable.ic_bookmark // Use regular bookmark icon if item is not favorite
                        }
                    )

                    holder.bookmarkIcon.setOnClickListener {
                        // Toggle favorite status
//            val currentItem = wordList[position]
                        // Update the bookmark icon
                        val animation = AnimationUtils.loadAnimation(context, R.anim.glow_animation)
                        holder.bookmarkIcon.startAnimation(animation)


                        holder.bookmarkIcon.setImageResource(
                            if (currentWordInfo.isFavorite) {
                                R.drawable.ic_bookmark // Use filled bookmark icon if item is favorite
                            } else {
                                R.drawable.bookmark_fill // Use regular bookmark icon if item is not favorite
                            }
                        )

                        // Notify the listener about the bookmark click
                        bookmarkClickListener.onBookmarkClick(currentWordInfo)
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


        // end function here don't write anything below of it
    }


    @SuppressLint("NotifyDataSetChanged")
//    fun setFilteredList(newList: List<ProverbEntity>) {
//        wordList = newList
//        notifyDataSetChanged()
//    }
    fun setFilteredList(newList: List<ProverbEntity>) {
        // Reassign the wordList variable to a new list containing items from the filtered list
        wordList = ArrayList(newList)
        notifyDataSetChanged()
    }


    // toggle marquee to full text
    private fun toggleTextViewExpansion(textView: TextView) {
        if (textView.maxLines == 1) {
            // Expand the TextView to show multiple lines
            textView.maxLines = Int.MAX_VALUE
            // Set singleLine to false to allow multiple lines
            textView.isSingleLine = false
            // Set the height to WRAP_CONTENT to allow multiple lines
            textView.measure(
                View.MeasureSpec.makeMeasureSpec(textView.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            val initialHeight = textView.height
            val targetHeight = textView.measuredHeight

            val animator = ValueAnimator.ofInt(initialHeight, targetHeight)
            animator.addUpdateListener { valueAnimator ->
                val value = valueAnimator.animatedValue as Int
                val layoutParams = textView.layoutParams
                layoutParams.height = value
                textView.layoutParams = layoutParams
                textView.requestLayout()
            }
            // Use a custom interpolator for a smoother and more bouncy transition
            animator.interpolator = BounceInterpolator()
            animator.duration = 500 // Adjust the duration as needed
            animator.start()

            // Alpha animation
            textView.animate().alpha(1f).duration = 500

            // Disable the marquee effect
            textView.ellipsize = null
        } else {
            // Collapse the TextView to show a single line
            val initialHeight = textView.height
            textView.maxLines = 1
            textView.measure(
                View.MeasureSpec.makeMeasureSpec(textView.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            val targetHeight = textView.measuredHeight

            val animator = ValueAnimator.ofInt(initialHeight, targetHeight)
            animator.addUpdateListener { valueAnimator ->
                val value = valueAnimator.animatedValue as Int
                val layoutParams = textView.layoutParams
                layoutParams.height = value
                textView.layoutParams = layoutParams
                textView.requestLayout()
            }
            // Use a custom interpolator for a smoother and more bouncy transition
            animator.interpolator = BounceInterpolator()
            animator.duration = 500 // Adjust the duration as needed
            animator.start()

            // Alpha animation
            textView.animate().alpha(1f).duration = 500

            // Reset singleLine to true for single line display
            textView.isSingleLine = true

            // Enable the marquee effect
            textView.ellipsize = TextUtils.TruncateAt.MARQUEE
        }
    }


    fun setData(newList: List<ProverbEntity>) {
        // Calculate the difference between the old and new lists
        val diffResult = DiffUtil.calculateDiff(ProverbsDiffCallback(wordList, newList))

        // Update the wordList with the new list
        wordList = newList

        // Dispatch the calculated diff result to update only the changed items
        diffResult.dispatchUpdatesTo(this)
    }


//    fun updateList(newList: List<ProverbEntity>) {
//        val diffCallback = WordItemDiffCallback(wordList, newList)
//        val diffResult = DiffUtil.calculateDiff(diffCallback)
//        wordList = newList
//        diffResult.dispatchUpdatesTo(this)
//    }

//    fun setFavoriteItems(favoriteItems: List<ProverbEntity>) {
////        this.favoriteItems = favoriteItems
//        wordList = favoriteItems
//        notifyDataSetChanged()
//    }

//@SuppressLint("NotifyDataSetChanged")
//fun setFavoriteItems(favoriteItems: List<ProverbEntity>) {
//    // Update the existing wordList with the new favorite items
////    wordList = favoriteItems.toMutableList()
//        wordList = favoriteItems
//    notifyDataSetChanged()
//}


    fun setFavoriteItems(favoriteItems: List<ProverbEntity>) {
        // Calculate the difference between the old and new lists
        val diffResult = DiffUtil.calculateDiff(ProverbsDiffCallback(wordList, favoriteItems))

        // Update the wordList with the new list
        wordList = favoriteItems

        // Dispatch the calculated diff result to update only the changed items
        diffResult.dispatchUpdatesTo(this)
    }


    fun removeItem(item: ProverbEntity) {
        val newList = wordList.filter { it != item }
        val position = wordList.indexOf(item)
        if (position != -1) {
            wordList = newList
            notifyItemRemoved(position)
        }
    }


    // Method to update bookmark icon for a specific item
    fun updateBookmarkIcon(position: Int, isFavorite: Boolean) {
        // Update the item's favorite status in the list
        wordList[position].isFavorite = isFavorite

        // Temporarily disable animation
        animateChanges = false
        // Notify the adapter that the item at the specified position has changed
        notifyItemChanged(position, isFavorite)
    }

    // so this is the main for text to speech
    inner class WordInfoViewHolder(itemView: View) : ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvWordName)
        val definition: TextView = itemView.findViewById(R.id.definition)
        val description: TextView = itemView.findViewById(R.id.tvWordDescription)
        val example: TextView = itemView.findViewById(R.id.tvWordExample)
        val exampleText: TextView = itemView.findViewById(R.id.text_example)
        val speakerIcon: ImageView = itemView.findViewById(R.id.ivSpeaker)
        val bookmarkIcon: ImageView = itemView.findViewById(R.id.ivBookmark)
        val tvline: View = itemView.findViewById(R.id.tvline)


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

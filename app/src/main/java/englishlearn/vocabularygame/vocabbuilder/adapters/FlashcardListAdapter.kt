package englishlearn.vocabularygame.vocabbuilder.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.models.flashcard.FlashcardItem

class FlashcardListAdapter(private val context: Context, private val itemList: List<FlashcardItem>,

) :
    RecyclerView.Adapter<FlashcardListAdapter.FlashcardViewHolder>() {

    private var itemClickListener: ((Int) -> Unit)? = null

    fun setOnItemClickListener(listener: (Int) -> Unit) {
        itemClickListener = listener
    }

    inner class FlashcardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val flashcardSetNameTextView: TextView = itemView.findViewById(R.id.tvItemTitle)
        val flashcardSetDescriptionTextView: TextView = itemView.findViewById(R.id.tvItemDescription)
        val flashcardSetIconImageView: ImageView = itemView.findViewById(R.id.ivIcon)


        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    itemClickListener?.invoke(position)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlashcardViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.explorer_list_item, parent, false)
        return FlashcardViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: FlashcardViewHolder, position: Int) {
        val currentItem = itemList[position]
        holder.flashcardSetNameTextView.text = currentItem.flashcardSetName
        holder.flashcardSetDescriptionTextView.text = currentItem.flashcardSetDescription
        currentItem.flashcardSetIcon?.let { holder.flashcardSetIconImageView.setImageResource(it) }


        // Apply animation when app load
        val animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
        holder.itemView.startAnimation(animation)
    }

    override fun getItemCount() = itemList.size
}

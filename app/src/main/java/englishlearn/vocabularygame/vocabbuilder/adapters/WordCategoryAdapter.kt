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
import englishlearn.vocabularygame.vocabbuilder.models.games.WordCategory

class WordCategoryAdapter(private val context: Context, private val wordCategories: List<WordCategory>,     private val showIcon: Boolean = false ) :
    RecyclerView.Adapter<WordCategoryAdapter.WordCategoryViewHolder>() {

    private var itemClickListener: ((Int) -> Unit)? = null

    fun setOnItemClickListener(listener: (Int) -> Unit) {
        itemClickListener = listener
    }

    inner class WordCategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val categoryNameTextView: TextView = itemView.findViewById(R.id.tvCategoryName)
        val categoryIconImageView: ImageView = itemView.findViewById(R.id.ivCategoryIcon)


        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    itemClickListener?.invoke(position)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordCategoryViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.word_category_item, parent, false)


        return WordCategoryViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: WordCategoryViewHolder, position: Int) {
        val currentCategory = wordCategories[position]
        holder.categoryNameTextView.text = currentCategory.name
        currentCategory.iconResId?.let { holder.categoryIconImageView.setImageResource(it) }

        // Toggle visibility based on condition
        if (showIcon) {
            holder.categoryIconImageView.visibility = View.VISIBLE
        } else {
            holder.categoryIconImageView.visibility = View.GONE
        }

        // Apply animation when the app loads
        val animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
        holder.itemView.startAnimation(animation)
    }

    override fun getItemCount() = wordCategories.size
}

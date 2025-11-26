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
import englishlearn.vocabularygame.vocabbuilder.models.explorer.ExplorerItem

class ExplorerListAdapter(private val context: Context, private val itemList: List<ExplorerItem>) :
    RecyclerView.Adapter<ExplorerListAdapter.ExplorerViewHolder>() {

    private var itemClickListener: ((Int) -> Unit)? = null

    fun setOnItemClickListener(listener: (Int) -> Unit) {
        itemClickListener = listener
    }

    inner class ExplorerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemNameTextView: TextView = itemView.findViewById(R.id.tvItemTitle)
        val itemDescriptionTextView: TextView = itemView.findViewById(R.id.tvItemDescription)
        val itemIconImageView: ImageView = itemView.findViewById(R.id.ivIcon)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    itemClickListener?.invoke(position)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExplorerViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.explorer_list_item, parent, false)
        return ExplorerViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ExplorerViewHolder, position: Int) {
        val currentItem = itemList[position]
        holder.itemNameTextView.text = currentItem.title
        holder.itemDescriptionTextView.text = currentItem.description
        currentItem.icon?.let { holder.itemIconImageView.setImageResource(it) }

        // Apply animation when app load
        val animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
        holder.itemView.startAnimation(animation)

    }

    override fun getItemCount() = itemList.size
}

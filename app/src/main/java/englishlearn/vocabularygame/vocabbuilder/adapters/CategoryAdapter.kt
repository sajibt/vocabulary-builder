package englishlearn.vocabularygame.vocabbuilder.adapters


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLessonItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CategoryAdapter(
    private val context: Context,
    private var categoryList: List<GrammarLessonItem>,
    private val onCategoryItemClicked: (GrammarLessonItem) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.category_item, parent, false)
        return CategoryViewHolder(view)
    }

    override fun getItemCount(): Int = categoryList.size

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val currentCategory = categoryList[position]
        holder.bind(currentCategory)
    }

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val categoryName: TextView = itemView.findViewById(R.id.tvCategoryTitle)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val category = categoryList[position]
                    // Launch coroutine to handle item click
                    CoroutineScope(Dispatchers.Main).launch {
                        onCategoryItemClicked(category)
                    }
                }
            }
        }

        fun bind(category: GrammarLessonItem) {
            categoryName.text = category.lessonTitle
            itemView.animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)
        }
    }

    fun updateData(newData: List<GrammarLessonItem>) {
        categoryList = newData
        notifyDataSetChanged()
    }

}

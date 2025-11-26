package englishlearn.vocabularygame.vocabbuilder.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import englishlearn.vocabularygame.vocabbuilder.R
import englishlearn.vocabularygame.vocabbuilder.models.lesson.GrammarLessonItem

class GrammarLessonAdapter(
    private val context: Context,
    private var grammarLessonList: List<GrammarLessonItem>,
    private val onLessonItemClicked: (position: Int) -> Unit
) :
    Adapter<GrammarLessonAdapter.GrammarLessonViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GrammarLessonViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.grammar_lesson_item, parent, false)
        return GrammarLessonViewHolder(view)
    }

    override fun getItemCount(): Int {
        return grammarLessonList.size
    }


//    for viewmodel
    fun updateData(newData: List<GrammarLessonItem>) {
        grammarLessonList = newData
        notifyDataSetChanged()
    }


    // Method to retrieve a GrammarLessonItem at a specific position
    fun getGrammarLessonItem(position: Int): GrammarLessonItem? {
        return if (position in grammarLessonList.indices) {
            grammarLessonList[position]
        } else {
            null
        }
    }

    override fun onBindViewHolder(holder: GrammarLessonViewHolder, position: Int) {
        // Get the current grammar lesson
        val currentGrammarLesson = grammarLessonList[position]

        // Set data
        holder.lessonTitle.text = currentGrammarLesson.lessonTitle

        // Apply animation
        holder.itemView.animation = AnimationUtils.loadAnimation(context, R.anim.popup_anim)

        // Set click listener
        holder.itemView.setOnClickListener {
            onLessonItemClicked(position)
        }



    }



    inner class GrammarLessonViewHolder(itemView: View) : ViewHolder(itemView) {
        val lessonTitle: TextView = itemView.findViewById(R.id.tvLessonTitle)
        // val lessonCount: TextView = itemView.findViewById(R.id.tvLessonCount)
    }

}

package englishlearn.vocabularygame.vocabbuilder.adapters.games

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import englishlearn.vocabularygame.vocabbuilder.R

class WordScrambleAdapter(private val words: List<String>) :
    RecyclerView.Adapter<WordScrambleAdapter.WordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_word_scramble, parent, false)
        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val word = words[position]
        holder.bind(word)
    }

    override fun getItemCount(): Int {
        return words.size
    }

    inner class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewWord: TextView = itemView.findViewById(R.id.textViewWord)

        fun bind(word: String) {
            textViewWord.text = word
        }
    }
}

package englishlearn.vocabularygame.vocabbuilder.adapters.diffcb

import androidx.recyclerview.widget.DiffUtil
import englishlearn.vocabularygame.vocabbuilder.data.entities.VerbConjugationEntity

class VerbItemDiffCallback(
    private val oldList: List<VerbConjugationEntity>,
    private val newList: List<VerbConjugationEntity>
) : DiffUtil.Callback() {

    override fun getOldListSize(): Int {
        return oldList.size
    }

    override fun getNewListSize(): Int {
        return newList.size
    }

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id == newList[newItemPosition].id
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition] == newList[newItemPosition]
    }
}
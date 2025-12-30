package eu.tutorials.quizapp.adapters

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import eu.tutorials.quizapp.databinding.ItemAddSetBinding
import eu.tutorials.quizapp.entities.FlashcardEntity

class FlashcardAdapter(private val flashcards: MutableList<FlashcardEntity>) :
    RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder>() {

    inner class FlashcardViewHolder(val binding: ItemAddSetBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(flashcard: FlashcardEntity) {
            binding.etQuestion.setText(flashcard.question)
            binding.etAnswer.setText(flashcard.answer)

            binding.etQuestion.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    flashcard.question = s.toString()
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            binding.etAnswer.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    flashcard.answer = s.toString()
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlashcardViewHolder {
        val binding = ItemAddSetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FlashcardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FlashcardViewHolder, position: Int) {
        holder.bind(flashcards[position])
    }

    override fun getItemCount(): Int = flashcards.size

    fun addFlashcard(flashcard: FlashcardEntity) {
        flashcards.add(flashcard)
        notifyItemInserted(flashcards.size - 1)
    }
}

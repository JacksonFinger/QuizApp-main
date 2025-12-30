package eu.tutorials.quizapp.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import eu.tutorials.quizapp.activities.CreateStudySetActivity
import eu.tutorials.quizapp.activities.FlashcardActivity
import eu.tutorials.quizapp.databinding.ItemSetBinding
import eu.tutorials.quizapp.entities.StudySetEntity

interface OnStudySetDeleteListener {
    fun onStudySetDelete(studySet: StudySetEntity)
}

class StudySetAdapter(
    var sets: MutableList<StudySetEntity>,
    private val context: Context,
    private val deleteListener: OnStudySetDeleteListener
) : RecyclerView.Adapter<StudySetAdapter.SetViewHolder>() {

    inner class SetViewHolder(val binding: ItemSetBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SetViewHolder {
        val binding = ItemSetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SetViewHolder, position: Int) {
        val set = sets[position]
        holder.binding.setTitleTextView.text = set.title

        holder.binding.setTitleTextView.setOnClickListener {
            val intent = Intent(context, FlashcardActivity::class.java)
            intent.putExtra("STUDY_SET_ID", set.id)
            context.startActivity(intent)
        }

        holder.binding.deleteButton.setOnClickListener {
            deleteListener.onStudySetDelete(set)
        }

        holder.binding.editButton.setOnClickListener {
            // Start CreateStudySetActivity in edit mode
            val intent = Intent(context, CreateStudySetActivity::class.java)
            intent.putExtra("STUDY_SET_ID", set.id)
            intent.putExtra("IS_EDIT_MODE", true)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = sets.size

    fun removeStudySet(studySet: StudySetEntity) {
        val position = sets.indexOf(studySet)
        if (position != -1) {
            sets.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}

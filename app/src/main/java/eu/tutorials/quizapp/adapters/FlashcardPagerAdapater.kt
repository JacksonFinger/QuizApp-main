package eu.tutorials.quizapp.adapters

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import eu.tutorials.quizapp.activities.FlashcardFragment
import eu.tutorials.quizapp.entities.FlashcardEntity

class FlashcardPagerAdapter(
    fa: AppCompatActivity,
    private val flashcards: List<FlashcardEntity>
) : FragmentStateAdapter(fa) {

    override fun getItemCount(): Int = flashcards.size

    override fun createFragment(position: Int): Fragment {
        return FlashcardFragment.newInstance(flashcards[position])
    }
}

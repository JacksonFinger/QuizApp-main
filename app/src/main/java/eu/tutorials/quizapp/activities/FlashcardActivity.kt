// FlashcardActivity.kt
package eu.tutorials.quizapp.activities

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.observe
import androidx.viewpager2.widget.ViewPager2
import eu.tutorials.quizapp.FlashcardApplication
import eu.tutorials.quizapp.adapters.FlashcardPagerAdapter
import eu.tutorials.quizapp.databinding.ActivityFlashcardsBinding
import eu.tutorials.quizapp.viewmodels.FlashcardViewModel
import eu.tutorials.quizapp.viewmodels.FlashcardViewModelFactory

class FlashcardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFlashcardsBinding
    private var studySetId: Int = 0

    private val flashcardViewModel: FlashcardViewModel by viewModels {
        FlashcardViewModelFactory((application as FlashcardApplication).flashcardRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlashcardsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the studySetId from intent
        studySetId = intent.getIntExtra("STUDY_SET_ID", 0)

        // Observe flashcards for the study set
        flashcardViewModel.getFlashcardsByStudySet(studySetId).observe(this) { flashcards ->
            // Set up the ViewPager2 with the FragmentStateAdapter
            val pagerAdapter = FlashcardPagerAdapter(this, flashcards)
            binding.viewPager.adapter = pagerAdapter

            // Set initial flashcard position text
            updateFlashcardPositionText(1, flashcards.size)

            // Add a page change callback to update the flashcard position
            binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    // Update the flashcard position text
                    updateFlashcardPositionText(position + 1, flashcards.size)
                }
            })
        }
    }

    private fun updateFlashcardPositionText(currentPosition: Int, total: Int) {
        binding.tvFlashcardPosition.text = "Flashcard $currentPosition of $total"
    }
}

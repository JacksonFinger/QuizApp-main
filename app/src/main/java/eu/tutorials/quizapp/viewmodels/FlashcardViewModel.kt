// FlashcardViewModel.kt
package eu.tutorials.quizapp.viewmodels

import androidx.lifecycle.*
import eu.tutorials.quizapp.entities.FlashcardEntity
import eu.tutorials.quizapp.repositories.FlashcardRepository
import kotlinx.coroutines.launch

class FlashcardViewModel(private val repository: FlashcardRepository) : ViewModel() {

    val allFlashCards: LiveData<List<FlashcardEntity>> = repository.allFlashCards.asLiveData()

    fun getFlashcardsByStudySet(studySetId: Int): LiveData<List<FlashcardEntity>> {
        return repository.getFlashcardsByStudySet(studySetId).asLiveData()
    }

    fun insertFlashcard(flashcard: FlashcardEntity) = viewModelScope.launch {
        repository.insertFlashcard(flashcard)
    }

    fun updateFlashcard(flashcard: FlashcardEntity) = viewModelScope.launch {
        repository.updateFlashcard(flashcard)
    }

    fun deleteFlashcard(flashcard: FlashcardEntity) = viewModelScope.launch {
        repository.deleteFlashcard(flashcard)
    }

    suspend fun getFlashcardsByStudySetSync(studySetId: Int): List<FlashcardEntity> {
        return repository.getFlashcardsByStudySetSync(studySetId)
    }

}

class FlashcardViewModelFactory(private val repository: FlashcardRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlashcardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package eu.tutorials.quizapp.repositories

import eu.tutorials.quizapp.daos.FlashcardDao
import eu.tutorials.quizapp.entities.FlashcardEntity
import eu.tutorials.quizapp.entities.StudySetEntity
import kotlinx.coroutines.flow.Flow

class FlashcardRepository(private val flashcardDao: FlashcardDao) {

    val allFlashCards: Flow<List<FlashcardEntity>> = flashcardDao.getAllFlashcards()

    fun getFlashcardsByStudySet(studySetId: Int): Flow<List<FlashcardEntity>> {
        return flashcardDao.getFlashcardsByStudySet(studySetId)
    }

    fun getFlashcardById(flashcardId: Int): Flow<FlashcardEntity> {
        return flashcardDao.getFlashcardById(flashcardId)
    }

    suspend fun insertFlashcard(flashcard: FlashcardEntity): Long {
        return flashcardDao.insertFlashcard(flashcard)
    }

    suspend fun updateFlashcard(flashcard: FlashcardEntity) {
        flashcardDao.updateFlashcard(flashcard)
    }

    suspend fun deleteFlashcard(flashcard: FlashcardEntity) {
        flashcardDao.deleteFlashcard(flashcard)
    }

    suspend fun getFlashcardsByStudySetSync(studySetId: Int): List<FlashcardEntity> {
        return flashcardDao.getFlashcardsByStudySetSync(studySetId)
    }
}

package eu.tutorials.quizapp.daos

import androidx.room.*
import eu.tutorials.quizapp.entities.FlashcardEntity
import eu.tutorials.quizapp.entities.StudySetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: FlashcardEntity): Long

    @Update
    suspend fun updateFlashcard(flashcard: FlashcardEntity)

    @Delete
    suspend fun deleteFlashcard(flashcard: FlashcardEntity)

    @Query("SELECT * FROM flashcards WHERE studySetId = :studySetId")
    fun getFlashcardsByStudySet(studySetId: Int): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE id = :flashcardId")
    fun getFlashcardById(flashcardId: Int): Flow<FlashcardEntity>

    @Query("SELECT * FROM flashcards")
    fun getAllFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE studySetId = :studySetId")
    suspend fun getFlashcardsByStudySetSync(studySetId: Int): List<FlashcardEntity>
}

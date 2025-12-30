package eu.tutorials.quizapp.daos

import androidx.room.*
import eu.tutorials.quizapp.entities.StudySetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudySet(studySet: StudySetEntity): Long

    @Update
    suspend fun updateStudySet(studySet: StudySetEntity)

    @Delete
    suspend fun deleteStudySet(studySet: StudySetEntity)

    @Query("SELECT * FROM study_sets WHERE userId = :userId")
    fun getStudySetsByUser(userId: String): Flow<List<StudySetEntity>>

    @Query("SELECT * FROM study_sets WHERE id = :studySetId")
    fun getStudySetById(studySetId: Int): Flow<StudySetEntity>

    @Query("SELECT * FROM study_sets")
    fun getAllStudySets(): Flow<List<StudySetEntity>>
}

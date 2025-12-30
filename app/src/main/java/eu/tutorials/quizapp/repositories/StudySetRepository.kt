// StudySetRepository.kt
package eu.tutorials.quizapp.repositories

import eu.tutorials.quizapp.daos.StudySetDao
import eu.tutorials.quizapp.entities.StudySetEntity
import kotlinx.coroutines.flow.Flow

class StudySetRepository(private val studySetDao: StudySetDao) {

    val allStudySets: Flow<List<StudySetEntity>> = studySetDao.getAllStudySets()

    fun getStudySetsByUser(userId: String): Flow<List<StudySetEntity>> {
        return studySetDao.getStudySetsByUser(userId)
    }

    fun getStudySetById(studySetId: Int): Flow<StudySetEntity> {
        return studySetDao.getStudySetById(studySetId)
    }

    suspend fun insertStudySet(studySet: StudySetEntity): Long {
        return studySetDao.insertStudySet(studySet)
    }

    suspend fun updateStudySet(studySet: StudySetEntity) {
        studySetDao.updateStudySet(studySet)
    }

    suspend fun deleteStudySet(studySet: StudySetEntity) {
        studySetDao.deleteStudySet(studySet)
    }
}

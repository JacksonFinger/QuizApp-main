package eu.tutorials.quizapp.viewmodels

import androidx.lifecycle.*
import eu.tutorials.quizapp.entities.StudySetEntity
import eu.tutorials.quizapp.repositories.StudySetRepository
import kotlinx.coroutines.launch

class StudySetViewModel(private val repository: StudySetRepository) : ViewModel() {

    val allStudySets: LiveData<List<StudySetEntity>> = repository.allStudySets.asLiveData()

    fun getStudySetsByUser(userId: String): LiveData<List<StudySetEntity>> {
        return repository.getStudySetsByUser(userId).asLiveData()
    }

    fun getStudySetById(studySetId: Int): LiveData<StudySetEntity?> {
        return repository.getStudySetById(studySetId).asLiveData()
    }

    fun insertStudySet(studySet: StudySetEntity, callback: (Long) -> Unit) = viewModelScope.launch {
        val id = repository.insertStudySet(studySet)
        callback(id)
    }

    fun updateStudySet(studySet: StudySetEntity) = viewModelScope.launch {
        repository.updateStudySet(studySet)
    }

    fun deleteStudySet(studySet: StudySetEntity) = viewModelScope.launch {
        repository.deleteStudySet(studySet)
    }
}

class StudySetViewModelFactory(private val repository: StudySetRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudySetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudySetViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

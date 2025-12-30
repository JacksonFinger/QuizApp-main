package eu.tutorials.quizapp

import android.app.Application
import eu.tutorials.quizapp.database.AppDatabase
import eu.tutorials.quizapp.repositories.StudySetRepository
import eu.tutorials.quizapp.repositories.FlashcardRepository

class FlashcardApplication : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val studySetRepository by lazy { StudySetRepository(database.studySetDao()) }
    val flashcardRepository by lazy { FlashcardRepository(database.flashcardDao()) }
}

package eu.tutorials.quizapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import eu.tutorials.quizapp.daos.FlashcardDao
import eu.tutorials.quizapp.daos.StudySetDao
import eu.tutorials.quizapp.entities.FlashcardEntity
import eu.tutorials.quizapp.entities.StudySetEntity

@Database(entities = [StudySetEntity::class, FlashcardEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studySetDao(): StudySetDao
    abstract fun flashcardDao(): FlashcardDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flashcard_app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

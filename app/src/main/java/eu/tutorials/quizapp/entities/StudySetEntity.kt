// StudySetEntity.kt
package eu.tutorials.quizapp.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sets")
data class StudySetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String, // Store Firebase UID here
    val title: String,
    val description: String,
    val dueDate: Long? = null // Store dates as timestamps
)

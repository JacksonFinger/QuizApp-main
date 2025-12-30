package eu.tutorials.quizapp.entities

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = StudySetEntity::class,
            parentColumns = ["id"],
            childColumns = ["studySetId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var studySetId: Int,
    var question: String,
    var answer: String
) : Parcelable

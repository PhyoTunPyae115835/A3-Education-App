package sg.edu.jcu.cp3406.a3education

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResult(
    val correctAnswers: Int,
    val totalQuestions: Int,
    val completedAtMillis: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)
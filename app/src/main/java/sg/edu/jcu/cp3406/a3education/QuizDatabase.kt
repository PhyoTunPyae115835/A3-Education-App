package sg.edu.jcu.cp3406.a3education

import androidx.room.Database
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.Room

@Database(entities = [QuizResult::class], version = 1, exportSchema = false)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizResultDao(): QuizResultDao
    companion object {
        @Volatile
        private var instance: QuizDatabase? = null

        fun getInstance(context: Context): QuizDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    "geography_quiz.db"
                ).build().also { instance = it }
            }
    }
}


package sg.edu.jcu.cp3406.a3education

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Insert
    suspend fun insert(result: QuizResult)

    @Query("SELECT * FROM quiz_results ORDER BY completedAtMillis DESC, id DESC")
    fun observeResults(): Flow<List<QuizResult>>
}
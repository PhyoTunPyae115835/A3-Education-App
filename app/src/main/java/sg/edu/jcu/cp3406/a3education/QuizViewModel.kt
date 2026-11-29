package sg.edu.jcu.cp3406.a3education

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import android.util.Log
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.json.JSONException
import retrofit2.HttpException
import java.io.IOException
import android.database.sqlite.SQLiteException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class QuizViewModel(private val repository: QuizRepository) : ViewModel() {
    private var questions by mutableStateOf(repository.getPracticeQuestions())

    var isLoading by mutableStateOf(true)
        private set

    var currentRegionSource by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            try {
                questions = repository.fetchQuizQuestions()
                currentRegionSource = "World Bank"
            } catch (error: IOException) {
                Log.w("WorldBank", "Could not reach the World Bank API", error)
            } catch (error: HttpException) {
                Log.w("WorldBank", "HTTP ${error.code()}", error)
            } catch (error: JSONException) {
                Log.w("WorldBank", "Could not read the country response", error)
            } finally {
                isLoading = false
            }
        }
    }

    var questionIndex by mutableIntStateOf(0)
        private set

    var score by mutableIntStateOf(0)
        private set

    var selectedAnswer by mutableStateOf<String?>(null)
        private set

    val currentQuestion: QuizQuestion
        get() = questions[questionIndex]

    val totalQuestions: Int
        get() = questions.size

    val isLastQuestion: Boolean
        get() = questionIndex == questions.lastIndex

    fun selectAnswer(city: String) {
        if (selectedAnswer != null) return

        selectedAnswer = city
        if (city == currentQuestion.correctCapital) {
            score++
        }

        if (isLastQuestion) {
            val result = QuizResult(
                correctAnswers = score,
                totalQuestions = totalQuestions,
                completedAtMillis = System.currentTimeMillis()
            )

            viewModelScope.launch {
                try {
                    // Let the Room write finish if the player immediately returns home.
                    withContext(NonCancellable) {
                        repository.saveResult(result)
                        Log.d("QuizHistory", "Saved ${result.correctAnswers}/${result.totalQuestions}")
                    }
                } catch (error: SQLiteException) {
                    Log.e("QuizHistory", "Could not save quiz result", error)
                }
            }
        }
    }

    fun nextQuestion() {
        if (selectedAnswer == null || isLastQuestion) return

        questionIndex++
        selectedAnswer = null
    }
}
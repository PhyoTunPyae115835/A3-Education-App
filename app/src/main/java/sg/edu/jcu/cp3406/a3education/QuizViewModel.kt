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

class QuizViewModel(repository: QuizRepository) : ViewModel() {
    private val questions = repository.getPracticeQuestions()

    private var brazilRegion by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            try {
                brazilRegion = repository.fetchCountry("br").region
            } catch (error: IOException) {
                Log.w("WorldBank", "Could not reach the World Bank API", error)
            } catch (error: HttpException) {
                Log.w("WorldBank", "HTTP ${error.code()}", error)
            } catch (error: JSONException) {
                Log.w("WorldBank", "Could not read the country response", error)
            }
        }
    }

    val currentRegionSource: String?
        get() = if (questionIndex == 0 && brazilRegion != null) "World Bank" else null

    var questionIndex by mutableIntStateOf(0)
        private set

    var score by mutableIntStateOf(0)
        private set

    var selectedAnswer by mutableStateOf<String?>(null)
        private set

    val currentQuestion: QuizQuestion
        get() {
            val question = questions[questionIndex]
            val liveRegion = brazilRegion
            return if (questionIndex == 0 && liveRegion != null) {
                question.copy(region = liveRegion)
            } else {
                question
            }
        }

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
    }

    fun nextQuestion() {
        if (selectedAnswer == null || isLastQuestion) return

        questionIndex++
        selectedAnswer = null
    }
}
package sg.edu.jcu.cp3406.a3education

import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRepositoryTest {
    private val repository = QuizRepository(object : QuizResultDao {
        override suspend fun insert(result: QuizResult) = Unit

        override fun observeResults() = flowOf(emptyList<QuizResult>())
    })

    @Test
    fun offlineQuizContainsQuestions() {
        assertTrue(repository.getPracticeQuestions().isNotEmpty())
    }

    @Test
    fun everyOfflineQuestionHasFourDistinctChoicesAndOneCorrectAnswer() {
        for (question in repository.getPracticeQuestions()) {
            assertEquals(question.country, 4, question.options.size)
            assertEquals(question.country, 4, question.options.distinct().size)
            assertEquals(
                question.country,
                1,
                question.options.count { it == question.correctCapital }
            )
        }
    }
}
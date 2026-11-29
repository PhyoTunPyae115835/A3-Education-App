package sg.edu.jcu.cp3406.a3education

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import sg.edu.jcu.cp3406.a3education.ui.theme.A3EducationAppTheme

@RunWith(AndroidJUnit4::class)
class QuizScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun showQuizQuestion() {
        val question = QuizQuestion(
            country = "Peru",
            correctCapital = "Lima",
            region = "Latin America & Caribbean",
            options = listOf("Lima", "Santiago", "Brasília", "Buenos Aires")
        )
        val answer = mutableStateOf<String?>(null)

        composeRule.setContent {
            A3EducationAppTheme {
                QuizScreen(
                    question = question,
                    regionSource = null,
                    answer = answer.value,
                    onAnswerSelected = { answer.value = it },
                    onNext = {},
                    onBackHome = {},
                    finalScoreText = null
                )
            }
        }
    }

    @Test
    fun correctAnswerShowsFeedbackAndDisablesChoices() {
        showQuizQuestion()

        composeRule.onNodeWithText("Lima").performClick()
        composeRule.onNodeWithText("Correct! Lima is the capital of Peru.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Santiago").assertIsNotEnabled()
        composeRule.onNodeWithText("Next Question")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun incorrectAnswerRevealsCorrectCapital() {
        showQuizQuestion()

        composeRule.onNodeWithText("Santiago").performClick()
        composeRule.onNodeWithText("Incorrect. Lima is the capital of Peru.")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
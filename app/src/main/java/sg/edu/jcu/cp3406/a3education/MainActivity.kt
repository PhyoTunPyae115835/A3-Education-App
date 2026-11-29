package sg.edu.jcu.cp3406.a3education

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import sg.edu.jcu.cp3406.a3education.ui.theme.A3EducationAppTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import java.io.IOException
import retrofit2.HttpException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            A3EducationAppTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                onStartQuiz = { navController.navigate("quiz") }
                            )
                        }
                        composable("quiz") { backStackEntry ->

                            val quizViewModel = remember(backStackEntry) {
                                val factory = viewModelFactory {
                                    initializer { QuizViewModel(QuizRepository()) }
                                }
                                ViewModelProvider(backStackEntry, factory)[QuizViewModel::class.java]
                            }

                            if (quizViewModel.isLoading) {
                                Text("Loading questions…", modifier = Modifier.padding(24.dp))
                                return@composable
                            }

                            QuizScreen(
                                question = quizViewModel.currentQuestion,
                                regionSource = quizViewModel.currentRegionSource,
                                answer = quizViewModel.selectedAnswer,
                                onAnswerSelected = quizViewModel::selectAnswer,
                                onNext = if (quizViewModel.isLastQuestion) null else quizViewModel::nextQuestion,
                                onBackHome = { navController.popBackStack() },
                                finalScoreText = if (quizViewModel.isLastQuestion) {
                                    "Final score: ${quizViewModel.score} out of ${quizViewModel.totalQuestions} correct"
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

data class QuizQuestion(
    val country: String,
    val correctCapital: String,
    val region: String,
    val options: List<String>
)


@Composable
fun QuizScreen(
    question: QuizQuestion,
    regionSource: String?,
    answer: String?,
    onAnswerSelected: (String) -> Unit,
    onNext: (() -> Unit)?,
    onBackHome: () -> Unit,
    finalScoreText: String?
) {


    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Capital Cities Quiz", style = MaterialTheme.typography.headlineMedium)
        Text("What is the capital of ${question.country}?")

        question.options.forEach { city ->
            Button(
                onClick = { onAnswerSelected(city) },
                enabled = answer == null
            ) {
                Text(city)
            }
        }

        if (answer != null) {
            val result = if (answer == question.correctCapital) "Correct!" else "Incorrect."
            Text("$result ${question.correctCapital} is the capital of ${question.country}.")
            Text("Region: ${question.region}")
            if (regionSource != null) {
                Text("Region source: $regionSource")
            }
            if (finalScoreText != null) {
                Text(finalScoreText)
                Button(onClick = onBackHome) {
                    Text("Back to Home")
                }
            }
            if (onNext != null) {
                Button(onClick = onNext) {
                    Text("Next Question")
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onStartQuiz: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Geography Quiz",
            style = MaterialTheme.typography.headlineMedium
        )
        Text("Practise matching countries to their capital cities.")
        Button(onClick = onStartQuiz) {
            Text("Start Quiz")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    A3EducationAppTheme {
        HomeScreen(onStartQuiz = {})
    }
}
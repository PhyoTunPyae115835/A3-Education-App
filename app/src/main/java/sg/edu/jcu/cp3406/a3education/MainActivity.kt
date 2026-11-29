package sg.edu.jcu.cp3406.a3education

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import sg.edu.jcu.cp3406.a3education.ui.theme.A3EducationAppTheme

private const val SETTINGS_FILE = "quiz_settings"
private const val LARGER_QUIZ_TEXT_KEY = "larger_quiz_text"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = getSharedPreferences(SETTINGS_FILE, MODE_PRIVATE)

        setContent {
            A3EducationAppTheme {
                val navController = rememberNavController()
                var largerQuizText by remember {
                    mutableStateOf(preferences.getBoolean(LARGER_QUIZ_TEXT_KEY, false))
                }
                val repository = remember {
                    val dao = QuizDatabase.getInstance(applicationContext).quizResultDao()
                    QuizRepository(dao)
                }
                val factory = remember(repository) {
                    viewModelFactory {
                        initializer { QuizViewModel(repository) }
                        initializer { StatisticsViewModel(repository) }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                onStartQuiz = { navController.navigate("quiz") },
                                onOpenStatistics = { navController.navigate("statistics") },
                                onOpenSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("quiz") { backStackEntry ->
                            val quizViewModel = remember(backStackEntry, factory) {
                                ViewModelProvider(backStackEntry, factory)[QuizViewModel::class.java]
                            }

                            if (quizViewModel.isLoading) {
                                Text(
                                    text = "Loading questions…",
                                    modifier = Modifier.padding(24.dp)
                                )
                                return@composable
                            }

                            QuizScreen(
                                question = quizViewModel.currentQuestion,
                                regionSource = quizViewModel.currentRegionSource,
                                answer = quizViewModel.selectedAnswer,
                                onAnswerSelected = quizViewModel::selectAnswer,
                                onNext = if (quizViewModel.isLastQuestion) {
                                    null
                                } else {
                                    quizViewModel::nextQuestion
                                },
                                onBackHome = { navController.popBackStack() },
                                finalScoreText = if (quizViewModel.isLastQuestion) {
                                    val score = quizViewModel.score
                                    val total = quizViewModel.totalQuestions
                                    "Final score: $score out of $total correct"
                                } else {
                                    null
                                },
                                largerQuizText = largerQuizText
                            )
                        }

                        composable("statistics") { backStackEntry ->
                            val statisticsViewModel = remember(backStackEntry, factory) {
                                ViewModelProvider(
                                    backStackEntry,
                                    factory
                                )[StatisticsViewModel::class.java]
                            }
                            val results: List<QuizResult>? by
                            statisticsViewModel.results.collectAsState(initial = null)

                            StatisticsScreen(
                                results = results,
                                onBackHome = { navController.popBackStack() }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                largerQuizText = largerQuizText,
                                onLargerQuizTextChange = { enabled ->
                                    largerQuizText = enabled
                                    preferences.edit()
                                        .putBoolean(LARGER_QUIZ_TEXT_KEY, enabled)
                                        .apply()
                                },
                                onBackHome = { navController.popBackStack() }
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
fun HomeScreen(
    onStartQuiz: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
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

        Button(onClick = onOpenStatistics) {
            Text("Statistics")
        }

        Button(onClick = onOpenSettings) {
            Text("Settings")
        }
    }
}

@Composable
fun QuizScreen(
    question: QuizQuestion,
    regionSource: String?,
    answer: String?,
    onAnswerSelected: (String) -> Unit,
    onNext: (() -> Unit)?,
    onBackHome: () -> Unit,
    finalScoreText: String?,
    largerQuizText: Boolean = false
) {
    val typography = MaterialTheme.typography
    val questionStyle = if (largerQuizText) typography.headlineSmall else typography.bodyLarge
    val buttonStyle = if (largerQuizText) typography.titleMedium else typography.labelLarge
    val feedbackStyle = if (largerQuizText) typography.titleLarge else typography.bodyLarge
    val scrollState = key(question.country) { rememberScrollState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Capital Cities Quiz",
            style = typography.headlineMedium
        )
        Text(
            text = "What is the capital of ${question.country}?",
            style = questionStyle
        )

        question.options.forEach { city ->
            Button(
                onClick = { onAnswerSelected(city) },
                enabled = answer == null
            ) {
                Text(city, style = buttonStyle)
            }
        }

        if (answer != null) {
            val feedback = if (answer == question.correctCapital) "Correct!" else "Incorrect."
            Text(
                text = "$feedback ${question.correctCapital} is the capital of ${question.country}.",
                style = feedbackStyle
            )
            Text("Region: ${question.region}", style = feedbackStyle)

            if (regionSource != null) {
                Text("Region source: $regionSource", style = feedbackStyle)
            }

            if (finalScoreText != null) {
                Text(finalScoreText, style = feedbackStyle)
                Button(onClick = onBackHome) {
                    Text("Back to Home", style = buttonStyle)
                }
            } else if (onNext != null) {
                Button(onClick = onNext) {
                    Text("Next Question", style = buttonStyle)
                }
            }
        }
    }
}

@Composable
private fun StatisticsScreen(
    results: List<QuizResult>?,
    onBackHome: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "User Statistics",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Button(onClick = onBackHome) {
                Text("Back to Home")
            }
        }

        when {
            results == null -> item {
                Text("Loading results…")
            }

            results.isEmpty() -> item {
                Text("Complete a quiz to see your results.")
            }

            else -> {
                item {
                    Text("Completed quizzes: ${results.size}")
                }

                items(results, key = { it.id }) { result ->
                    Text("${result.correctAnswers} out of ${result.totalQuestions} correct")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    largerQuizText: Boolean,
    onLargerQuizTextChange: (Boolean) -> Unit,
    onBackHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = largerQuizText,
                    role = Role.Switch,
                    onValueChange = onLargerQuizTextChange
                )
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Larger quiz text", modifier = Modifier.weight(1f))
            Switch(checked = largerQuizText, onCheckedChange = null)
        }

        Button(onClick = onBackHome) {
            Text("Back to Home")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    A3EducationAppTheme {
        HomeScreen(
            onStartQuiz = {},
            onOpenStatistics = {},
            onOpenSettings = {}
        )
    }
}
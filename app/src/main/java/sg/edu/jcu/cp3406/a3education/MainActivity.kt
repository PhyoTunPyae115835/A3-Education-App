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
                        composable("quiz") {
                            QuizScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizScreen() {
    val selectedAnswer = rememberSaveable { mutableStateOf<String?>(null) }
    val options = listOf("Rio de Janeiro", "Brasília", "Lima", "Buenos Aires")
    val answer = selectedAnswer.value

    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Capital Cities Quiz", style = MaterialTheme.typography.headlineMedium)
        Text("What is the capital of Brazil?")

        options.forEach { city ->
            Button(
                onClick = { selectedAnswer.value = city },
                enabled = answer == null
            ) {
                Text(city)
            }
        }

        if (answer != null) {
            val result = if (answer == "Brasília") "Correct!" else "Incorrect."
            Text("$result Brasília is the capital of Brazil.")
            Text("Region: Latin America & Caribbean")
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
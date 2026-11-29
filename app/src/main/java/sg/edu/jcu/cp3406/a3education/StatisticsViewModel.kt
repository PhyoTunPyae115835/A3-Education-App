package sg.edu.jcu.cp3406.a3education

import androidx.lifecycle.ViewModel

class StatisticsViewModel(repository: QuizRepository) : ViewModel() {
    val results = repository.observeResults()
}
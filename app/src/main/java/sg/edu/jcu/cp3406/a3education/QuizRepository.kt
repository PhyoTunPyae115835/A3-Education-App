package sg.edu.jcu.cp3406.a3education

import org.json.JSONArray
import kotlinx.coroutines.flow.Flow

data class CountryDetails(
    val name: String,
    val capital: String,
    val region: String
)

class QuizRepository(private val resultDao: QuizResultDao) {

    suspend fun saveResult(result: QuizResult) {
        resultDao.insert(result)
    }
    fun observeResults(): Flow<List<QuizResult>> = resultDao.observeResults()
    private val brazilQuestion = QuizQuestion(
        country = "Brazil",
        correctCapital = "Brasília",
        region = "Latin America & Caribbean",
        options = listOf("Rio de Janeiro", "Brasília", "Lima", "Buenos Aires")
    )

    fun getPracticeQuestions(): List<QuizQuestion> = listOf(
        brazilQuestion,
        QuizQuestion(
            country = "Argentina",
            correctCapital = "Buenos Aires",
            region = "Latin America & Caribbean",
            options = listOf("Lima", "Santiago", "Buenos Aires", "Montevideo")
        )
    )

    suspend fun fetchCountry(code: String): CountryDetails {
        val json = WorldBankClient.api.getCountry(code).use { it.string() }

        val countries = JSONArray(json).getJSONArray(1)
        val country = countries.getJSONObject(0)

        return CountryDetails(
            name = country.getString("name"),
            capital = country.getString("capitalCity"),
            region = country.getJSONObject("region").getString("value")
        )
    }

    suspend fun fetchQuizQuestions(): List<QuizQuestion> {
        val countries = listOf("br", "ar", "pe", "cl")
            .map { code -> fetchCountry(code) }
            .filter { it.name.isNotBlank() && it.capital.isNotBlank() }
            .distinctBy { it.capital }

        if (countries.size < 4) {
            throw org.json.JSONException("The quiz needs four distinct capitals")
        }

        return countries.shuffled().map { country ->
            val otherCapitals = countries
                .filter { it != country }
                .map { it.capital }

            QuizQuestion(
                country = country.name,
                correctCapital = country.capital,
                region = country.region,
                options = (otherCapitals + country.capital).shuffled()
            )
        }
    }
}
package sg.edu.jcu.cp3406.a3education

import org.json.JSONArray

data class CountryDetails(
    val name: String,
    val capital: String,
    val region: String
)

class QuizRepository {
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
}
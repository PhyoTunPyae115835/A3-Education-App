package sg.edu.jcu.cp3406.a3education

import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path

interface WorldBankApi {
    @GET("v2/country/{code}?format=json")
    suspend fun getCountry(@Path("code") code: String): ResponseBody
}

object WorldBankClient {
    val api: WorldBankApi = Retrofit.Builder()
        .baseUrl("https://api.worldbank.org/")
        .build()
        .create(WorldBankApi::class.java)
}
package br.ufpr.oscarapp.api

import com.google.gson.Gson
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val URL_SERVIDOR = "http://10.0.2.2:3000/"
    const val URL_JSON = "http://200.236.3.97/"

    val oscarApi: OscarApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_SERVIDOR)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OscarApi::class.java)
    }

    val jsonApi: JsonApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_JSON)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JsonApi::class.java)
    }

    fun mensagemErro(e: HttpException): String? {
        return try {
            val corpo = e.response()?.errorBody()?.string() ?: return null
            Gson().fromJson(corpo, ErroResponse::class.java)?.erro
        } catch (ex: Exception) {
            null
        }
    }

    private data class ErroResponse(val erro: String?)
}

package br.ufpr.oscarapp.api

import br.ufpr.oscarapp.model.Diretor
import br.ufpr.oscarapp.model.Filme
import retrofit2.http.GET

interface JsonApi {
    @GET("filme.json")
    suspend fun getFilmes(): List<Filme>

    @GET("diretor.json")
    suspend fun getDiretores(): List<Diretor>
}

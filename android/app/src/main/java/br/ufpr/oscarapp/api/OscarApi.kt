package br.ufpr.oscarapp.api

import br.ufpr.oscarapp.model.LoginRequest
import br.ufpr.oscarapp.model.LoginResponse
import br.ufpr.oscarapp.model.VotoRequest
import br.ufpr.oscarapp.model.VotoResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface OscarApi {
    @POST("login")
    suspend fun login(@Body req: LoginRequest): LoginResponse

    @POST("votos")
    suspend fun votar(@Body req: VotoRequest): VotoResponse
}

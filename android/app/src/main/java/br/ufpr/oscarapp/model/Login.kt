package br.ufpr.oscarapp.model

data class LoginRequest(
    val login: String,
    val senha: String
)

data class LoginResponse(
    val id: Int,
    val nome: String,
    val token: Int,
    val votou: Boolean,
    val filme: Filme?,
    val diretor: Diretor?
)

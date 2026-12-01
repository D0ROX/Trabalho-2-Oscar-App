package br.ufpr.oscarapp.model

data class VotoRequest(
    val usuarioId: Int,
    val token: Int,
    val filmeId: String,
    val diretorId: String
)

data class VotoResponse(
    val mensagem: String
)

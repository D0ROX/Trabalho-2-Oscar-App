package br.ufpr.oscarapp.model

object Sessao {
    var usuarioId: Int = 0
    var nome: String = ""
    var token: Int = -1
    var filme: Filme? = null
    var diretor: Diretor? = null
    var votoConfirmado = false

    fun logado() = usuarioId != 0

    fun iniciar(resposta: LoginResponse) {
        usuarioId = resposta.id
        nome = resposta.nome
        token = resposta.token
        filme = resposta.filme
        diretor = resposta.diretor
        votoConfirmado = resposta.votou
    }

    fun limpar() {
        usuarioId = 0
        nome = ""
        token = -1
        filme = null
        diretor = null
        votoConfirmado = false
    }
}

package br.ufpr.oscarapp.controller

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.OscarApi
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.Sessao
import br.ufpr.oscarapp.model.VotoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class ConfirmarVotoActivity : AppCompatActivity() {

    private lateinit var tvFilme: TextView
    private lateinit var tvDiretor: TextView
    private lateinit var etToken: EditText
    private lateinit var tvStatusVoto: TextView
    private lateinit var btnConfirmar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var oscarApi: OscarApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_confirmar_voto)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvFilme = findViewById(R.id.tvFilme)
        tvDiretor = findViewById(R.id.tvDiretor)
        etToken = findViewById(R.id.etToken)
        tvStatusVoto = findViewById(R.id.tvStatusVoto)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        progressBar = findViewById(R.id.progressBar)

        oscarApi = RetrofitClient.oscarApi

        tvFilme.text = Sessao.filme?.nome ?: getString(R.string.nenhum_filme_escolhido)
        tvDiretor.text = Sessao.diretor?.nome ?: getString(R.string.nenhum_diretor_escolhido)
        atualizarEstadoVoto()
    }

    fun confirmar(view: View) {
        if (Sessao.votoConfirmado) return

        val filme = Sessao.filme
        val diretor = Sessao.diretor
        if (filme == null || diretor == null) {
            Toast.makeText(this, getString(R.string.erro_votos_incompletos), Toast.LENGTH_SHORT).show()
            return
        }

        val textoToken = etToken.text.toString().trim()
        if (textoToken.isEmpty()) {
            etToken.error = getString(R.string.erro_token_vazio)
            return
        }
        val token = textoToken.toIntOrNull()
        if (token == null || token !in 0..100) {
            etToken.error = getString(R.string.erro_token_fora_do_intervalo)
            return
        }

        enviarVoto(VotoRequest(Sessao.usuarioId, token, filme.id, diretor.id))
    }

    private fun enviarVoto(voto: VotoRequest) {
        lifecycleScope.launch {
            try {
                mostrarCarregando()
                withContext(Dispatchers.IO) {
                    oscarApi.votar(voto)
                }
                esconderCarregando()
                Sessao.votoConfirmado = true
                atualizarEstadoVoto()
                mostrarDialogo(getString(R.string.titulo_voto_confirmado), getString(R.string.mensagem_voto_confirmado))
            } catch (e: HttpException) {
                esconderCarregando()
                val mensagem = when (e.code()) {
                    401 -> getString(R.string.erro_token_invalido)
                    409 -> getString(R.string.erro_ja_votou)
                    else -> RetrofitClient.mensagemErro(e) ?: getString(R.string.erro_conexao)
                }
                mostrarDialogo(getString(R.string.titulo_erro_voto), mensagem)
            } catch (e: Exception) {
                esconderCarregando()
                Log.e("ConfirmarVotoActivity", "Erro ao confirmar voto", e)
                mostrarDialogo(getString(R.string.titulo_erro_voto), getString(R.string.erro_conexao))
            }
        }
    }

    private fun mostrarDialogo(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }

    // Depois de confirmado, os votos continuam visíveis, mas não podem mais ser alterados
    private fun atualizarEstadoVoto() {
        etToken.isEnabled = !Sessao.votoConfirmado
        btnConfirmar.isEnabled = !Sessao.votoConfirmado
        tvStatusVoto.visibility = if (Sessao.votoConfirmado) View.VISIBLE else View.GONE
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
        btnConfirmar.isEnabled = false
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
        btnConfirmar.isEnabled = true
    }
}

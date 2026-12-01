package br.ufpr.oscarapp.controller

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.JsonApi
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.Diretor
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiretorActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var rgDiretores: RadioGroup
    private lateinit var tvStatusVoto: TextView
    private lateinit var btnVotarDiretor: Button
    private lateinit var jsonApi: JsonApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_diretor)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        progressBar = findViewById(R.id.progressBar)
        rgDiretores = findViewById(R.id.rgDiretores)
        tvStatusVoto = findViewById(R.id.tvStatusVoto)
        btnVotarDiretor = findViewById(R.id.btnVotarDiretor)

        jsonApi = RetrofitClient.jsonApi

        buscarDiretores()
    }

    private fun buscarDiretores() {
        lifecycleScope.launch {
            try {
                mostrarCarregando()
                val diretores = withContext(Dispatchers.IO) {
                    jsonApi.getDiretores()
                }
                esconderCarregando()
                montarOpcoes(diretores)
            } catch (e: Exception) {
                esconderCarregando()
                Log.e("DiretorActivity", "Erro ao buscar diretores", e)
                Toast.makeText(
                    this@DiretorActivity,
                    getString(R.string.erro_buscar_diretores),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Cria um RadioButton por diretor, assim a tela acompanha qualquer mudança no JSON
    private fun montarOpcoes(diretores: List<Diretor>) {
        for (diretor in diretores) {
            val rbDiretor = RadioButton(this)
            rbDiretor.id = View.generateViewId()
            rbDiretor.text = diretor.nome
            rbDiretor.tag = diretor
            rbDiretor.isChecked = diretor.id == Sessao.diretor?.id
            rbDiretor.isEnabled = !Sessao.votoConfirmado
            rgDiretores.addView(rbDiretor)
        }
        atualizarEstadoVoto()
    }

    fun votarDiretor(view: View) {
        if (Sessao.votoConfirmado) return

        val selecionadoId = rgDiretores.checkedRadioButtonId
        if (selecionadoId == View.NO_ID) {
            Toast.makeText(this, getString(R.string.erro_diretor_nao_selecionado), Toast.LENGTH_SHORT).show()
            return
        }

        val diretor = findViewById<RadioButton>(selecionadoId).tag as Diretor
        Sessao.diretor = diretor
        Toast.makeText(
            this,
            getString(R.string.voto_diretor_registrado, diretor.nome),
            Toast.LENGTH_SHORT
        ).show()
        finish()
    }

    private fun atualizarEstadoVoto() {
        btnVotarDiretor.isEnabled = !Sessao.votoConfirmado
        tvStatusVoto.visibility = if (Sessao.votoConfirmado) View.VISIBLE else View.GONE
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
        rgDiretores.visibility = View.GONE
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
        rgDiretores.visibility = View.VISIBLE
    }
}

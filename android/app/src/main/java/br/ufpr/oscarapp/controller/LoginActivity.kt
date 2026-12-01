package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.OscarApi
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.LoginRequest
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    private lateinit var etLogin: EditText
    private lateinit var etSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var oscarApi: OscarApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etLogin = findViewById(R.id.etLogin)
        etSenha = findViewById(R.id.etSenha)
        btnEntrar = findViewById(R.id.btnEntrar)
        progressBar = findViewById(R.id.progressBar)

        oscarApi = RetrofitClient.oscarApi
    }

    fun entrar(view: View) {
        val login = etLogin.text.toString().trim()
        val senha = etSenha.text.toString().trim()

        var valido = true
        if (login.isEmpty()) {
            etLogin.error = getString(R.string.erro_login_vazio)
            valido = false
        }
        if (senha.isEmpty()) {
            etSenha.error = getString(R.string.erro_senha_vazia)
            valido = false
        }
        if (!valido) return

        fazerLogin(login, senha)
    }

    private fun fazerLogin(login: String, senha: String) {
        lifecycleScope.launch {
            try {
                mostrarCarregando()
                val resposta = withContext(Dispatchers.IO) {
                    oscarApi.login(LoginRequest(login, senha))
                }
                Sessao.iniciar(resposta)
                startActivity(Intent(this@LoginActivity, BoasVindasActivity::class.java))
                finish()
            } catch (e: HttpException) {
                esconderCarregando()
                val mensagem = if (e.code() == 401) {
                    getString(R.string.erro_login_invalido)
                } else {
                    RetrofitClient.mensagemErro(e) ?: getString(R.string.erro_conexao)
                }
                Toast.makeText(this@LoginActivity, mensagem, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                esconderCarregando()
                Log.e("LoginActivity", "Erro ao fazer login", e)
                Toast.makeText(this@LoginActivity, getString(R.string.erro_conexao), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
        btnEntrar.isEnabled = false
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
        btnEntrar.isEnabled = true
    }
}

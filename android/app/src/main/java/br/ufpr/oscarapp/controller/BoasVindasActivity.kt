package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Sessao

class BoasVindasActivity : AppCompatActivity() {

    private lateinit var tvBoasVindas: TextView
    private lateinit var etToken: EditText
    private lateinit var tvStatusVoto: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!Sessao.logado()) {
            voltarAoLogin()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_boas_vindas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvBoasVindas = findViewById(R.id.tvBoasVindas)
        etToken = findViewById(R.id.etToken)
        tvStatusVoto = findViewById(R.id.tvStatusVoto)

        tvBoasVindas.text = getString(R.string.boas_vindas, Sessao.nome)
        etToken.setText(Sessao.token.toString())
    }

    override fun onResume() {
        super.onResume()
        if (!Sessao.logado()) return
        tvStatusVoto.visibility = if (Sessao.votoConfirmado) View.VISIBLE else View.GONE
    }

    fun votarFilme(view: View) {
        startActivity(Intent(this, FilmesActivity::class.java))
    }

    fun votarDiretor(view: View) {
        startActivity(Intent(this, DiretorActivity::class.java))
    }

    fun confirmarVoto(view: View) {
        startActivity(Intent(this, ConfirmarVotoActivity::class.java))
    }

    fun sair(view: View) {
        Sessao.limpar()
        voltarAoLogin()
    }

    private fun voltarAoLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}

package br.ufpr.oscarapp.controller

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Filme
import br.ufpr.oscarapp.model.Sessao
import com.squareup.picasso.Picasso

class DetalheFilmeActivity : AppCompatActivity() {

    private lateinit var ivPoster: ImageView
    private lateinit var tvNome: TextView
    private lateinit var tvGenero: TextView
    private lateinit var tvStatusVoto: TextView
    private lateinit var btnVotar: Button
    private lateinit var filme: Filme

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalhe_filme)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val filmeRecebido = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_FILME, Filme::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_FILME) as? Filme
        }

        if (filmeRecebido == null) {
            finish()
            return
        }
        filme = filmeRecebido

        ivPoster = findViewById(R.id.ivPoster)
        tvNome = findViewById(R.id.tvNome)
        tvGenero = findViewById(R.id.tvGenero)
        tvStatusVoto = findViewById(R.id.tvStatusVoto)
        btnVotar = findViewById(R.id.btnVotar)

        tvNome.text = filme.nome
        tvGenero.text = getString(R.string.genero_filme, filme.genero)
        Picasso.get()
            .load(filme.foto?.trim()?.ifEmpty { null })
            .placeholder(R.drawable.sem_poster)
            .error(R.drawable.sem_poster)
            .into(ivPoster)

        atualizarEstadoVoto()
    }

    override fun onResume() {
        super.onResume()
        atualizarEstadoVoto()
    }

    fun votar(view: View) {
        if (Sessao.votoConfirmado) return
        Sessao.filme = filme
        Toast.makeText(
            this,
            getString(R.string.voto_filme_registrado, filme.nome),
            Toast.LENGTH_SHORT
        ).show()
        finish()
    }

    private fun atualizarEstadoVoto() {
        btnVotar.isEnabled = !Sessao.votoConfirmado
        tvStatusVoto.visibility = if (Sessao.votoConfirmado) View.VISIBLE else View.GONE
    }

    companion object {
        const val EXTRA_FILME = "FILME"
    }
}

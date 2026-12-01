package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.adapter.FilmesAdapter
import br.ufpr.oscarapp.api.JsonApi
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.Filme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FilmesActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var rvFilmes: RecyclerView
    private lateinit var jsonApi: JsonApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_filmes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        progressBar = findViewById(R.id.progressBar)
        rvFilmes = findViewById(R.id.rvFilmes)

        rvFilmes.layoutManager = LinearLayoutManager(this)
        rvFilmes.setHasFixedSize(true)
        rvFilmes.addItemDecoration(DividerItemDecoration(this, LinearLayoutManager.VERTICAL))

        jsonApi = RetrofitClient.jsonApi

        buscarFilmes()
    }

    private fun buscarFilmes() {
        lifecycleScope.launch {
            try {
                mostrarCarregando()
                val filmes = withContext(Dispatchers.IO) {
                    jsonApi.getFilmes()
                }
                esconderCarregando()
                rvFilmes.adapter = FilmesAdapter(filmes, this@FilmesActivity) { filme ->
                    abrirDetalhe(filme)
                }
            } catch (e: Exception) {
                esconderCarregando()
                Log.e("FilmesActivity", "Erro ao buscar filmes", e)
                Toast.makeText(
                    this@FilmesActivity,
                    getString(R.string.erro_buscar_filmes),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun abrirDetalhe(filme: Filme) {
        val intent = Intent(this, DetalheFilmeActivity::class.java)
        intent.putExtra(DetalheFilmeActivity.EXTRA_FILME, filme)
        startActivity(intent)
    }

    private fun mostrarCarregando() {
        progressBar.visibility = View.VISIBLE
        rvFilmes.visibility = View.GONE
    }

    private fun esconderCarregando() {
        progressBar.visibility = View.GONE
        rvFilmes.visibility = View.VISIBLE
    }
}

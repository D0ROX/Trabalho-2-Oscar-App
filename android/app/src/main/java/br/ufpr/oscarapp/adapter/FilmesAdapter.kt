package br.ufpr.oscarapp.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Filme
import com.squareup.picasso.Picasso

class FilmesAdapter(
    private val filmes: List<Filme>,
    private val context: Context,
    private val click: (Filme) -> Unit
) : RecyclerView.Adapter<FilmesAdapter.FilmesViewHolder>() {

    inner class FilmesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val filmeNome: TextView = itemView.findViewById(R.id.filmeNome)
        val filmeGenero: TextView = itemView.findViewById(R.id.filmeGenero)
        val filmePoster: ImageView = itemView.findViewById(R.id.filmePoster)

        fun bind(filme: Filme) {
            filmeNome.text = filme.nome
            filmeGenero.text = filme.genero
            // Picasso lança exceção se receber string vazia; null exibe o placeholder
            Picasso.get()
                .load(filme.foto?.trim()?.ifEmpty { null })
                .placeholder(R.drawable.sem_poster)
                .error(R.drawable.sem_poster)
                .into(filmePoster)
            itemView.setOnClickListener { click(filme) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmesViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.filme_item, parent, false)
        return FilmesViewHolder(view)
    }

    override fun getItemCount(): Int = filmes.size

    override fun onBindViewHolder(holder: FilmesViewHolder, position: Int) {
        holder.bind(filmes[position])
    }
}

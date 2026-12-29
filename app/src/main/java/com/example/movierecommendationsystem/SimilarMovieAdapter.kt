package com.example.movierecommendationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class SimilarMovieAdapter(
    private val movies: List<TmdbMovie>,
    private val onMovieClick: (TmdbMovie) -> Unit
) : RecyclerView.Adapter<SimilarMovieAdapter.SimilarMovieViewHolder>() {

    class SimilarMovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val poster: ImageView = view.findViewById(R.id.imgSimilarPoster)
        val title: TextView = view.findViewById(R.id.txtSimilarTitle)
        val rating: TextView = view.findViewById(R.id.txtSimilarRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SimilarMovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_similar_movie, parent, false)
        return SimilarMovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: SimilarMovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie.title
        holder.rating.text = "%.1f".format(java.util.Locale.US, movie.voteAverage)

        val radiusPx = (10 * holder.itemView.resources.displayMetrics.density).toInt()
        Glide.with(holder.itemView.context)
            .load(movie.posterUrl ?: movie.backdropUrl)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .transform(MultiTransformation(CenterCrop(), RoundedCorners(radiusPx)))
            .into(holder.poster)

        holder.itemView.setOnClickListener {
            onMovieClick(movie)
        }
    }

    override fun getItemCount(): Int = movies.size
}

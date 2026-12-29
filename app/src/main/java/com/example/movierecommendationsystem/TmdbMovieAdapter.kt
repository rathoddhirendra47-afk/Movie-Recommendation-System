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
import com.example.movierecommendationsystem.R

class TmdbMovieAdapter(
    private var movies: List<TmdbMovie>,
    private val onMovieClick: (TmdbMovie) -> Unit
) : RecyclerView.Adapter<TmdbMovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val poster: ImageView = view.findViewById(R.id.imgTmdbPoster)
        val title: TextView = view.findViewById(R.id.txtTmdbTitle)
        val rating: TextView = view.findViewById(R.id.txtTmdbRating)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tmdb_movie, parent, false)

        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(

        holder: MovieViewHolder,
        position: Int
    ) {
        val movie = movies[position]

        holder.title.text = movie.title
        holder.rating.visibility = View.VISIBLE
        holder.rating.text = "★ %.1f".format(java.util.Locale.US, movie.voteAverage)
        holder.rating.setTextColor(android.graphics.Color.parseColor("#E3B341"))
        holder.poster.contentDescription = "${movie.title} poster"

        // Convert rounded-corner size from dp to pixels.
        val radiusPx = (12 * holder.itemView.resources
            .displayMetrics.density).toInt()

        // Load the real TMDB poster with rounded corners.
        Glide.with(holder.itemView.context)
            .load(movie.posterUrl)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .transform(
                MultiTransformation(
                    CenterCrop(),
                    RoundedCorners(radiusPx)
                )
            )
            .into(holder.poster)

        // Preserve existing movie-details navigation.
        holder.itemView.setOnClickListener {
            onMovieClick(movie)
        }
    }

    override fun getItemCount(): Int = movies.size

    fun updateMovies(newMovies: List<TmdbMovie>) {
        movies = newMovies
        notifyDataSetChanged()
    }
}

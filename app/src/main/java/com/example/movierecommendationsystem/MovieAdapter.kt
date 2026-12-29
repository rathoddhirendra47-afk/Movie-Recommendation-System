package com.example.movierecommendationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movierecommendationsystem.R

class MovieAdapter(
    private val movies: MutableList<Movie>,
    private val onMovieClick: (Movie) -> Unit,
    private val onRemoveClick: ((Movie) -> Unit)? = null
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgMovie: ImageView =
            itemView.findViewById(R.id.imgMovie)

        val txtMovieTitle: TextView =
            itemView.findViewById(R.id.txtMovieTitle)

        val txtMovieGenre: TextView =
            itemView.findViewById(R.id.txtMovieGenre)

        val txtMovieRating: TextView =
            itemView.findViewById(R.id.txtMovieRating)

        val btnDetails: AppCompatButton =
            itemView.findViewById(R.id.btnDetails)

        val btnRemove: AppCompatButton =
            itemView.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)

        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MovieViewHolder,
        position: Int
    ) {
        val movie = movies[position]

        // Load poster from internet
        Glide.with(holder.itemView.context)
            .load(movie.imageUrl)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .centerCrop()
            .into(holder.imgMovie)

        holder.txtMovieTitle.text = movie.title
        holder.txtMovieGenre.text = movie.genre
        holder.txtMovieRating.text = "★ %.1f".format(movie.rating)

        holder.btnDetails.setOnClickListener {
            onMovieClick(movie)
        }

        holder.itemView.setOnClickListener {
            onMovieClick(movie)
        }

        if (onRemoveClick != null) {
            holder.btnRemove.visibility = View.VISIBLE
            holder.btnRemove.setOnClickListener {
                onRemoveClick.invoke(movie)
            }
        } else {
            holder.btnRemove.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return movies.size
    }
}

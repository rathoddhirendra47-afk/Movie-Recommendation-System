package com.example.movierecommendationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class SearchMovieAdapter(
    private var movies: List<TmdbMovie>,
    private val databaseHelper: DatabaseHelper,
    private val onMovieClick: (TmdbMovie) -> Unit
) : RecyclerView.Adapter<SearchMovieAdapter.SearchMovieViewHolder>() {

    class SearchMovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val poster: ImageView = view.findViewById(R.id.imgSearchPoster)
        val title: TextView = view.findViewById(R.id.txtSearchMovieTitle)
        val meta: TextView = view.findViewById(R.id.txtSearchMovieMeta)
        val rating: TextView = view.findViewById(R.id.txtSearchMovieRating)
        val overview: TextView = view.findViewById(R.id.txtSearchMovieOverview)
        val bookmark: ImageView = view.findViewById(R.id.btnBookmark)
        val genre1: TextView = view.findViewById(R.id.tagGenre1)
        val genre2: TextView = view.findViewById(R.id.tagGenre2)
        val genre3: TextView = view.findViewById(R.id.tagGenre3)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchMovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_movie_card, parent, false)
        return SearchMovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: SearchMovieViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie.title

        // Year & Runtime metadata
        val year = if (!movie.releaseDate.isNullOrEmpty() && movie.releaseDate.length >= 4) {
            movie.releaseDate.substring(0, 4)
        } else {
            "2024"
        }
        val estimatedRuntime = getSampleRuntime(movie.id)
        holder.meta.text = "$year  •  $estimatedRuntime"

        // Rating
        holder.rating.text = "%.1f".format(java.util.Locale.US, movie.voteAverage)

        // Overview / Description preview
        if (!movie.overview.isNullOrEmpty()) {
            holder.overview.visibility = View.VISIBLE
            holder.overview.text = movie.overview
        } else {
            holder.overview.visibility = View.GONE
        }

        // Genre Tags Mapping
        val genreNames = getGenreNames(movie.genreIds)
        if (genreNames.isNotEmpty()) {
            holder.genre1.visibility = View.VISIBLE
            holder.genre1.text = genreNames[0]
        } else {
            holder.genre1.visibility = View.GONE
        }

        if (genreNames.size > 1) {
            holder.genre2.visibility = View.VISIBLE
            holder.genre2.text = genreNames[1]
        } else {
            holder.genre2.visibility = View.GONE
        }

        if (genreNames.size > 2) {
            holder.genre3.visibility = View.VISIBLE
            holder.genre3.text = genreNames[2]
        } else {
            holder.genre3.visibility = View.GONE
        }

        // Bookmark Watchlist Status
        val watchlistMovies = try { databaseHelper.getWatchlist() } catch (_: Exception) { emptyList() }
        var isSaved = watchlistMovies.any { it.id == movie.id }
        updateBookmarkIcon(holder.bookmark, isSaved)

        holder.bookmark.setOnClickListener {
            if (isSaved) {
                val removed = databaseHelper.removeFromWatchlist(movie.id)
                if (removed) {
                    isSaved = false
                    updateBookmarkIcon(holder.bookmark, false)
                    Toast.makeText(holder.itemView.context, "${movie.title} removed from Watchlist", Toast.LENGTH_SHORT).show()
                }
            } else {
                val dbMovie = Movie(
                    id = movie.id,
                    title = movie.title,
                    genre = if (genreNames.isNotEmpty()) genreNames[0] else "Movie",
                    rating = movie.voteAverage,
                    description = movie.overview,
                    imageUrl = movie.posterUrl ?: movie.backdropUrl ?: ""
                )
                val added = databaseHelper.addToWatchlist(dbMovie)
                if (added) {
                    isSaved = true
                    updateBookmarkIcon(holder.bookmark, true)
                    Toast.makeText(holder.itemView.context, "${movie.title} added to Watchlist", Toast.LENGTH_SHORT).show()

                    val ctx = holder.itemView.context
                    val prefs = ctx.getSharedPreferences("auth_session", android.content.Context.MODE_PRIVATE)
                    val userId = prefs.getLong("user_id", -1L)
                    if (userId != -1L) {
                        DatabaseHelper(ctx).insertNotification(
                            userId = userId,
                            title = "Watchlist Update",
                            message = "${movie.title} has been added to your watchlist.",
                            type = "watchlist",
                            movieId = movie.id.toLong(),
                            createdAt = "Just now"
                        )
                    }
                }
            }
        }

        // Load Poster Image
        val radiusPx = (12 * holder.itemView.resources.displayMetrics.density).toInt()
        Glide.with(holder.itemView.context)
            .load(movie.posterUrl ?: movie.backdropUrl)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .transform(
                MultiTransformation(
                    CenterCrop(),
                    RoundedCorners(radiusPx)
                )
            )
            .into(holder.poster)

        holder.itemView.setOnClickListener {
            onMovieClick(movie)
        }
    }

    override fun getItemCount(): Int = movies.size

    fun updateMovies(newMovies: List<TmdbMovie>) {
        movies = newMovies
        notifyDataSetChanged()
    }

    private fun updateBookmarkIcon(imageView: ImageView, isSaved: Boolean) {
        if (isSaved) {
            imageView.setImageResource(R.drawable.ic_bookmark_filled)
        } else {
            imageView.setImageResource(R.drawable.ic_bookmark_outline)
        }
    }

    private fun getGenreNames(genreIds: List<Int>): List<String> {
        val names = mutableListOf<String>()
        for (id in genreIds) {
            when (id) {
                28 -> names.add("Action")
                12 -> names.add("Adventure")
                16 -> names.add("Animation")
                35 -> names.add("Comedy")
                80 -> names.add("Crime")
                99 -> names.add("Documentary")
                18 -> names.add("Drama")
                10751 -> names.add("Family")
                14 -> names.add("Fantasy")
                36 -> names.add("Biography")
                27 -> names.add("Horror")
                10402 -> names.add("Music")
                9648 -> names.add("Mystery")
                10749 -> names.add("Romance")
                878 -> names.add("Sci-Fi")
                53 -> names.add("Thriller")
                10752 -> names.add("War")
                37 -> names.add("Western")
            }
        }
        return names
    }

    private fun getSampleRuntime(movieId: Int): String {
        val hours = (1..2).random()
        val mins = (15..55).random()
        return "${hours}h ${mins}m"
    }
}

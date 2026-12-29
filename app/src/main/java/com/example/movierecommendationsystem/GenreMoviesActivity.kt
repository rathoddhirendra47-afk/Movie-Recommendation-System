package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class GenreMoviesActivity : AppCompatActivity() {

    private lateinit var recyclerMovies: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var btnLoadMore: Button
    private lateinit var txtTitle: TextView
    private lateinit var txtLoading: TextView

    private lateinit var tmdbApi: TmdbApi
    private val moviesList = ArrayList<TmdbMovie>()
    private lateinit var movieAdapter: TmdbMovieAdapter

    private var genreId = 28
    private var isSpecial = false
    private var specialType = ""
    private var currentPage = 1
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_genre_movies)

        tmdbApi = TmdbApi.create()

        val genreName = intent.getStringExtra("GENRE_NAME") ?: "Action"
        genreId = intent.getIntExtra("GENRE_ID", 28)
        isSpecial = intent.getBooleanExtra("IS_SPECIAL", false)
        specialType = intent.getStringExtra("SPECIAL_TYPE") ?: ""

        recyclerMovies = findViewById(R.id.recyclerGenreMovies)
        btnBack = findViewById(R.id.btnGenreMoviesBack)
        btnLoadMore = findViewById(R.id.btnGenreLoadMore)
        txtTitle = findViewById(R.id.txtGenreMoviesTitle)
        txtLoading = findViewById(R.id.txtGenreMoviesLoading)

        txtTitle.text = "$genreName Movies"

        btnBack.setOnClickListener { finish() }

        recyclerMovies.layoutManager = GridLayoutManager(this, 2)
        movieAdapter = TmdbMovieAdapter(moviesList) { movie ->
            openMovieDetails(movie)
        }
        recyclerMovies.adapter = movieAdapter

        btnLoadMore.setOnClickListener {
            if (!isLoading) {
                currentPage++
                loadGenreMovies(clearOld = false)
            }
        }

        loadGenreMovies(clearOld = true)
    }

    private fun loadGenreMovies(clearOld: Boolean) {
        if (isLoading) return
        isLoading = true

        txtLoading.visibility = View.VISIBLE
        btnLoadMore.isEnabled = false

        lifecycleScope.launch {
            try {
                val apiKey = BuildConfig.TMDB_API_KEY
                val response: TmdbMovieResponse = if (isSpecial) {
                    when (specialType) {
                        "BOLLYWOOD" -> tmdbApi.getHindiMovies(apiKey = apiKey, page = currentPage)
                        "HOLLYWOOD" -> tmdbApi.getHollywoodMovies(apiKey = apiKey, page = currentPage)
                        else -> tmdbApi.getIndianMovies(apiKey = apiKey, page = currentPage)
                    }
                } else {
                    tmdbApi.getMoviesByGenre(apiKey = apiKey, genreId = genreId, page = currentPage)
                }

                if (clearOld) {
                    moviesList.clear()
                }

                val newMovies = response.results.filter { !it.posterUrl.isNullOrEmpty() || !it.backdropUrl.isNullOrEmpty() }
                if (newMovies.isNotEmpty()) {
                    moviesList.addAll(newMovies)
                    movieAdapter.notifyDataSetChanged()
                    btnLoadMore.visibility = View.VISIBLE
                } else {
                    if (clearOld) movieAdapter.notifyDataSetChanged()
                    btnLoadMore.visibility = View.GONE
                    Toast.makeText(this@GenreMoviesActivity, "No more movies available", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                if (!clearOld) currentPage--
                Toast.makeText(this@GenreMoviesActivity, "Failed to load movies. Please try again.", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
                txtLoading.visibility = View.GONE
                btnLoadMore.isEnabled = true
            }
        }
    }

    private fun openMovieDetails(movie: TmdbMovie) {
        val intent = Intent(this, MovieDetailsActivity::class.java).apply {
            putExtra("movie_id", movie.id)
            putExtra("movie_title", movie.title)
            putExtra("movie_genre", "Movie")
            putExtra("movie_rating", movie.voteAverage)
            putExtra("movie_description", movie.overview)
            putExtra("movie_image_url", movie.posterUrl ?: movie.backdropUrl ?: "")
        }
        startActivity(intent)
    }
}

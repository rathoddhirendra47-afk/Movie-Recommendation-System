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

class UpcomingMoviesActivity : AppCompatActivity() {

    private lateinit var recyclerMovies: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var btnLoadMore: Button
    private lateinit var txtTitle: TextView
    private lateinit var txtLoading: TextView

    private lateinit var tmdbApi: TmdbApi
    private val moviesList = ArrayList<TmdbMovie>()
    private lateinit var movieAdapter: TmdbMovieAdapter

    private var currentPage = 1
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore)

        tmdbApi = TmdbApi.create()

        recyclerMovies = findViewById(R.id.recyclerExploreMovies)
        btnBack = findViewById(R.id.btnExploreBack)
        btnLoadMore = findViewById(R.id.btnLoadMore)
        txtTitle = findViewById(R.id.txtExploreTitle)
        txtLoading = findViewById(R.id.txtExploreLoading)

        txtTitle.text = "Upcoming Movies"

        btnBack.setOnClickListener { finish() }

        recyclerMovies.layoutManager = GridLayoutManager(this, 2)
        movieAdapter = TmdbMovieAdapter(moviesList) { movie ->
            openMovieDetails(movie)
        }
        recyclerMovies.adapter = movieAdapter

        btnLoadMore.setOnClickListener {
            if (!isLoading) {
                currentPage++
                loadUpcomingMovies(clearOld = false)
            }
        }

        loadUpcomingMovies(clearOld = true)
    }

    private fun loadUpcomingMovies(clearOld: Boolean) {
        if (isLoading) return
        isLoading = true

        txtLoading.visibility = View.VISIBLE
        btnLoadMore.isEnabled = false

        lifecycleScope.launch {
            try {
                val apiKey = BuildConfig.TMDB_API_KEY
                val response = tmdbApi.getUpcomingMovies(apiKey = apiKey, page = currentPage)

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
                    Toast.makeText(this@UpcomingMoviesActivity, "No more upcoming movies available", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                if (!clearOld) currentPage--
                Toast.makeText(this@UpcomingMoviesActivity, "Error loading upcoming movies", Toast.LENGTH_SHORT).show()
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
            putExtra("movie_genre", "Upcoming Movie")
            putExtra("movie_rating", movie.voteAverage)
            putExtra("movie_description", movie.overview)
            putExtra("movie_image_url", movie.posterUrl ?: movie.backdropUrl ?: "")
        }
        startActivity(intent)
    }
}

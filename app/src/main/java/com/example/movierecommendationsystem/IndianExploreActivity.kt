package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class IndianExploreActivity : AppCompatActivity() {

    private lateinit var recyclerMovies: RecyclerView
    private lateinit var recyclerGenres: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var btnLoadMore: Button
    private lateinit var txtTitle: TextView
    private lateinit var txtLoading: TextView
    private lateinit var edtSearch: EditText

    private lateinit var tmdbApi: TmdbApi
    private val moviesList = ArrayList<TmdbMovie>()
    private lateinit var movieAdapter: TmdbMovieAdapter

    private var currentGenreId = 0
    private var isSpecial = true
    private var specialType = "BOLLYWOOD"
    private var currentPage = 1
    private var isLoading = false
    private var searchQuery = ""

    private val indianGenres = listOf(
        GenreItem("All Indian", 0, true, "ALL_INDIAN"),
        GenreItem("Bollywood", 0, true, "BOLLYWOOD"),
        GenreItem("South Indian", 0, true, "SOUTH"),
        GenreItem("Telugu", 0, true, "TELUGU"),
        GenreItem("Tamil", 0, true, "TAMIL"),
        GenreItem("Malayalam", 0, true, "MALAYALAM"),
        GenreItem("Kannada", 0, true, "KANNADA"),
        GenreItem("Action", 28),
        GenreItem("Comedy", 35),
        GenreItem("Romance", 10749),
        GenreItem("Horror", 27),
        GenreItem("Drama", 18)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_indian_explore)

        tmdbApi = TmdbApi.create()

        recyclerMovies = findViewById(R.id.recyclerIndianExploreMovies)
        recyclerGenres = findViewById(R.id.recyclerIndianExploreGenres)
        btnBack = findViewById(R.id.btnIndianExploreBack)
        btnLoadMore = findViewById(R.id.btnIndianExploreLoadMore)
        txtTitle = findViewById(R.id.txtIndianExploreTitle)
        txtLoading = findViewById(R.id.txtIndianExploreLoading)
        edtSearch = findViewById(R.id.edtIndianExploreSearch)

        btnBack.setOnClickListener { finish() }

        recyclerMovies.layoutManager = GridLayoutManager(this, 2)
        movieAdapter = TmdbMovieAdapter(moviesList) { movie ->
            openMovieDetails(movie)
        }
        recyclerMovies.adapter = movieAdapter

        recyclerGenres.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerGenres.adapter = GenreAdapter(indianGenres) { genre ->
            currentPage = 1
            searchQuery = ""
            edtSearch.setText("")
            txtTitle.text = "${genre.name} Movies"
            isSpecial = genre.isSpecial
            specialType = genre.specialType
            currentGenreId = genre.genreId
            loadIndianCatalog(clearOld = true)
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                currentPage = 1
                if (searchQuery.isNotEmpty()) {
                    searchIndianMovies(clearOld = true)
                } else {
                    loadIndianCatalog(clearOld = true)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnLoadMore.setOnClickListener {
            if (!isLoading) {
                currentPage++
                if (searchQuery.isNotEmpty()) {
                    searchIndianMovies(clearOld = false)
                } else {
                    loadIndianCatalog(clearOld = false)
                }
            }
        }

        loadIndianCatalog(clearOld = true)
    }

    private fun loadIndianCatalog(clearOld: Boolean) {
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
                        "SOUTH" -> tmdbApi.getSouthIndianMovies(apiKey = apiKey, page = currentPage)
                        "TELUGU" -> tmdbApi.getTeluguMovies(apiKey = apiKey, page = currentPage)
                        "TAMIL" -> tmdbApi.getTamilMovies(apiKey = apiKey, page = currentPage)
                        "MALAYALAM" -> tmdbApi.getMalayalamMovies(apiKey = apiKey, page = currentPage)
                        "KANNADA" -> tmdbApi.getKannadaMovies(apiKey = apiKey, page = currentPage)
                        else -> tmdbApi.getIndianMovies(apiKey = apiKey, page = currentPage)
                    }
                } else {
                    tmdbApi.getMoviesByGenre(apiKey = apiKey, genreId = currentGenreId, page = currentPage)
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
                    Toast.makeText(this@IndianExploreActivity, "No more movies available", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                if (!clearOld) currentPage--
                Toast.makeText(this@IndianExploreActivity, "Failed to load catalog. Please try again.", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
                txtLoading.visibility = View.GONE
                btnLoadMore.isEnabled = true
            }
        }
    }

    private fun searchIndianMovies(clearOld: Boolean) {
        if (isLoading) return
        isLoading = true

        txtLoading.visibility = View.VISIBLE
        btnLoadMore.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = tmdbApi.searchMovies(
                    apiKey = BuildConfig.TMDB_API_KEY,
                    query = searchQuery,
                    region = "IN",
                    page = currentPage
                )

                if (clearOld) {
                    moviesList.clear()
                }

                val results = response.results.filter { !it.posterUrl.isNullOrEmpty() || !it.backdropUrl.isNullOrEmpty() }
                if (results.isNotEmpty()) {
                    moviesList.addAll(results)
                    movieAdapter.notifyDataSetChanged()
                    btnLoadMore.visibility = View.VISIBLE
                } else {
                    if (clearOld) moviesList.clear()
                    movieAdapter.notifyDataSetChanged()
                    btnLoadMore.visibility = View.GONE
                }
            } catch (e: Exception) {
                if (!clearOld) currentPage--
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

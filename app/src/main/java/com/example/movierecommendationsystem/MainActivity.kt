package com.example.movierecommendationsystem

import android.Manifest
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var edtSearch: EditText
    private lateinit var btnVoiceSearch: View
    private lateinit var recyclerHomeGenres: RecyclerView

    private val homeGenres = listOf(
        GenreItem("All Movies", 0),
        GenreItem("Action", 28),
        GenreItem("Comedy", 35),
        GenreItem("Romance", 10749),
        GenreItem("Horror", 27),
        GenreItem("Thriller", 53),
        GenreItem("Sci-Fi", 878),
        GenreItem("Drama", 18),
        GenreItem("Fantasy", 14),
        GenreItem("Mystery", 9648),
        GenreItem("Animation", 16),
        GenreItem("Family", 10751),
        GenreItem("Crime", 80),
        GenreItem("Adventure", 12),
        GenreItem("Historical", 36),
        GenreItem("Musical", 10402),
        GenreItem("Western", 37),
        GenreItem("Documentary", 99),
        GenreItem("War", 10752),
        GenreItem("Biography", 36),
        GenreItem("Bollywood", 0, true, "BOLLYWOOD"),
        GenreItem("Hollywood", 0, true, "HOLLYWOOD")
    )

    private lateinit var btnProfile: ImageView

    private lateinit var btnWatchlist: Button
    private lateinit var btnHome: Button
    private lateinit var btnProfileBottom: Button

    private lateinit var btnExplore: TextView
    private lateinit var btnExploreIndian: TextView
    private lateinit var btnExploreUpcoming: TextView
    private lateinit var btnMovieRefresh: View

    private lateinit var recyclerFeatured: RecyclerView
    private lateinit var recyclerIndianMovies: RecyclerView
    private lateinit var recyclerRecommendedMovies: RecyclerView
    private lateinit var recyclerUpcomingMovies: RecyclerView

    private lateinit var txtFeatured: TextView
    private lateinit var txtIndianMovies: TextView
    private lateinit var txtRecommendedMovies: TextView
    private lateinit var txtUpcomingMoviesHeader: TextView
    private lateinit var txtNoMovies: TextView

    private lateinit var noMoviesContainer: View


    // =========================================================
    // MOVIE BANNER
    // =========================================================

    private lateinit var imgMovieBanner: ImageView
    private lateinit var txtBannerMovieName: TextView
    private lateinit var txtBannerMovieInfo: TextView

    private var bannerMovies: List<TmdbMovie> = emptyList()
    private var currentBannerIndex = 0


    // =========================================================
    // API + DATABASE
    // =========================================================

    private lateinit var tmdbApi: TmdbApi
    private val movieRepository = MovieRepository()
    private lateinit var databaseHelper: DatabaseHelper
    private val recommendationManager by lazy { RecommendationManager(this) }


    companion object {

        private const val ACTION = 28
        private const val COMEDY = 35
        private const val DRAMA = 18
        private const val HORROR = 27
    }

    private val bannerHandler = Handler(Looper.getMainLooper())

    private val bannerRunnable = object : Runnable {
        override fun run() {

            if (bannerMovies.isNotEmpty()) {

                currentBannerIndex++

                if (currentBannerIndex >= bannerMovies.size) {
                    currentBannerIndex = 0
                }

                showBannerMovie()

                // 5 seconds baad next movie
                bannerHandler.postDelayed(this, 5000)
            }
        }
    }


    // =========================================================
    // ON CREATE
    // =========================================================

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        tmdbApi = TmdbApi.create()

        databaseHelper =
            DatabaseHelper(this)

        initializeViews()

        setupRecyclerViews()

        setupClickListeners()

        setupSearch()

        setupBanner()

        // Upcoming movies in banner
        loadFeaturedMovies()

        // Indian movies section
        loadIndianMovies()

        // Watchlist recommendations
        loadSmartRecommendations()

        // Upcoming Movies Section
        loadUpcomingMoviesSection()

        // Popular, Top Rated & Hollywood Sections
        loadPopularMoviesSection()
        loadTopRatedMoviesSection()
        loadHollywoodMoviesSection()

        // Welcome Notification & Permission Request
        checkAndShowWelcomeNotification()
    }


    // =========================================================
    // INITIALIZE VIEWS
    // =========================================================

    private fun initializeViews() {

        edtSearch =
            findViewById(R.id.edtSearch)
        btnVoiceSearch =
            findViewById(R.id.btnVoiceSearch)

        btnVoiceSearch.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startVoiceSearch()
            } else {
                requestMicrophonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }


        // Genre Chips RecyclerView (21 Categories)

        recyclerHomeGenres = findViewById(R.id.recyclerHomeGenres)
        recyclerHomeGenres.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerHomeGenres.adapter = GenreAdapter(homeGenres) { genre ->
            if (genre.genreId == 0 && !genre.isSpecial) {
                txtIndianMovies.text = "Indian Movies"
                loadIndianMovies()
                loadSmartRecommendations()
            } else if (genre.isSpecial) {
                when (genre.specialType) {
                    "BOLLYWOOD" -> {
                        txtIndianMovies.text = "Bollywood Cinema"
                        loadLanguageMovies("hi")
                    }
                    "HOLLYWOOD" -> {
                        txtIndianMovies.text = "Hollywood Movies"
                        loadHollywoodMovies()
                    }
                }
            } else {
                txtIndianMovies.text = "${genre.name} Movies"
                loadMoviesByGenre(genre.genreId)
            }
        }


        // Profile

        btnProfile =
            findViewById(R.id.btnProfile)
        loadHeaderPhoto()


        // Bottom buttons

        btnWatchlist =
            findViewById(R.id.btnWatchlist)

        btnHome =
            findViewById(R.id.btnHome)

        btnProfileBottom =
            findViewById(R.id.btnProfileBottom)


        // Explore

        btnExplore =
            findViewById(R.id.btnExplore)

        btnExploreIndian =
            findViewById(R.id.btnExploreIndian)

        btnExploreUpcoming =
            findViewById(R.id.btnExploreUpcoming)

        btnMovieRefresh =
            findViewById(R.id.btnMovieRefresh)


        // RecyclerViews

        recyclerFeatured =
            findViewById(R.id.recyclerFeatured)

        recyclerIndianMovies =
            findViewById(R.id.recyclerIndianMovies)

        recyclerRecommendedMovies =
            findViewById(R.id.recyclerRecommendedMovies)

        recyclerUpcomingMovies =
            findViewById(R.id.recyclerUpcomingMovies)


        // TextViews

        txtFeatured =
            findViewById(R.id.txtFeatured)

        txtIndianMovies =
            findViewById(R.id.txtIndianMovies)

        txtRecommendedMovies =
            findViewById(R.id.txtRecommendedMovies)

        txtUpcomingMoviesHeader =
            findViewById(R.id.txtUpcomingMoviesHeader)

        txtNoMovies =
            findViewById(R.id.txtNoMovies)


        // No movies container

        noMoviesContainer =
            findViewById(R.id.noMoviesContainer)


        // =====================================================
        // BANNER VIEWS
        // =====================================================

        imgMovieBanner =
            findViewById(R.id.imgMovieBanner)

        txtBannerMovieName =
            findViewById(R.id.txtBannerMovieName)

        txtBannerMovieInfo =
            findViewById(R.id.txtBannerMovieInfo)
    }


    // =========================================================
    // RECYCLER VIEWS
    // =========================================================

    private fun setupRecyclerViews() {

        recyclerFeatured.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )


        recyclerIndianMovies.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )


        recyclerRecommendedMovies.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )

        recyclerUpcomingMovies.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )


        recyclerFeatured.isNestedScrollingEnabled =
            false

        recyclerIndianMovies.isNestedScrollingEnabled =
            false

        recyclerRecommendedMovies.isNestedScrollingEnabled =
            false

        recyclerUpcomingMovies.isNestedScrollingEnabled =
            false
    }

    private fun startBannerAutoSlide() {

        bannerHandler.removeCallbacks(bannerRunnable)

        bannerHandler.postDelayed(
            bannerRunnable,
            5000
        )
    }


    // =========================================================
    // BANNER BUTTONS
    // =========================================================

    private fun setupBanner() {

        // =====================================================
        // CLICK BANNER
        // =====================================================

        imgMovieBanner.setOnClickListener {

            if (bannerMovies.isNotEmpty()) {

                val movie =
                    bannerMovies[
                        currentBannerIndex
                    ]

                openMovieDetails(movie)
            }
        }
    }


    // =========================================================
    // SHOW CURRENT BANNER MOVIE
    // =========================================================

    private fun showBannerMovie() {

        if (bannerMovies.isEmpty()) {
            return
        }


        val movie =
            bannerMovies[
                currentBannerIndex
            ]


        // Movie title

        txtBannerMovieName.text =
            movie.title


        // Rating + release date

        val releaseDate =
            movie.releaseDate ?: ""


        if (releaseDate.isNotBlank()) {

            txtBannerMovieInfo.text =
                "★ %.1f   •   Release: %s".format(
                    java.util.Locale.US,
                    movie.voteAverage,
                    releaseDate
                )

        } else {

            txtBannerMovieInfo.text =
                "★ %.1f".format(
                    java.util.Locale.US,
                    movie.voteAverage
                )
        }


        // Load backdrop

        Glide.with(this)
            .load(
                movie.backdropUrl
                    ?: movie.posterUrl
            )
            .placeholder(
                R.drawable.ic_poster_placeholder
            )
            .error(
                R.drawable.ic_poster_placeholder
            )
            .centerCrop()
            .into(imgMovieBanner)
    }


    // =========================================================
    // CLICK LISTENERS
    // =========================================================

    private fun setupClickListeners() {

        findViewById<View>(R.id.btnTopSearch)?.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        findViewById<View>(R.id.btnTopNotification)?.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
        findViewById<View>(R.id.btnMenu)?.setOnClickListener {
            showNavigationDrawer()
        }

        findViewById<View>(R.id.btnNavSearch)?.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        findViewById<View>(R.id.btnNavGenres)?.setOnClickListener {
            startActivity(Intent(this, GenresActivity::class.java))
        }




        // (Handled by GenreAdapter recyclerHomeGenres)


        // =====================================================
        // MOVIE REFRESH
        // =====================================================

        btnMovieRefresh.setOnClickListener {
            Toast.makeText(this, "Refreshing trending movies...", Toast.LENGTH_SHORT).show()
            loadFeaturedMovies()
            loadIndianMovies()
            loadSmartRecommendations()
        }


        // =====================================================
        // EXPLORE
        // =====================================================

        btnExplore.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ExploreActivity::class.java
                )
            )
        }

        btnExploreIndian.setOnClickListener {
            val intent = Intent(this, IndianExploreActivity::class.java)
            startActivity(intent)
        }

        btnExploreUpcoming.setOnClickListener {
            startActivity(Intent(this, UpcomingMoviesActivity::class.java))
        }


        // =====================================================
        // PROFILE TOP
        // =====================================================

        btnProfile.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ProfileActivity::class.java
                )
            )
        }


        // =====================================================
        // WATCHLIST
        // =====================================================

        btnWatchlist.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    WatchlistActivity::class.java
                )
            )
        }


        // =====================================================
        // HOME
        // =====================================================

        btnHome.setOnClickListener {

            loadIndianMovies()

            loadSmartRecommendations()
        }


        // =====================================================
        // PROFILE BOTTOM
        // =====================================================

        btnProfileBottom.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ProfileActivity::class.java
                )
            )
        }
    }


    private val requestMicrophonePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceSearch()
        } else {
            Toast.makeText(this, "Microphone permission is required for voice search", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startVoiceSearch() {
        try {
            val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak movie name...")
            }
            voiceSearchLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Voice search not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val results = result.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                val spokenText = results[0]
                edtSearch.setText(spokenText)
                edtSearch.setSelection(spokenText.length)
                Toast.makeText(this, "Searching for: $spokenText", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSearch() {

        edtSearch.addTextChangedListener(

            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }


                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    val query =
                        s?.toString()
                            ?.trim()
                            ?: ""


                    if (query.isEmpty()) {

                        txtIndianMovies.text =
                            "Indian Movies"


                        recyclerRecommendedMovies.visibility =
                            View.VISIBLE


                        txtRecommendedMovies.visibility =
                            View.VISIBLE

                        txtUpcomingMoviesHeader.visibility =
                            View.VISIBLE

                        btnExploreUpcoming.visibility =
                            View.VISIBLE

                        recyclerUpcomingMovies.visibility =
                            View.VISIBLE


                        loadIndianMovies()

                        loadSmartRecommendations()

                        loadUpcomingMoviesSection()

                    } else {

                        txtIndianMovies.text =
                            "Search Results"

                        txtUpcomingMoviesHeader.visibility =
                            View.GONE

                        btnExploreUpcoming.visibility =
                            View.GONE

                        recyclerUpcomingMovies.visibility =
                            View.GONE


                        searchMovies(query)
                    }
                }


                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )
    }


    // =========================================================
    // ⭐ UPCOMING MOVIES + TRENDING MOVIES
    // =========================================================

    private fun loadFeaturedMovies() {

        lifecycleScope.launch {

            try {
                val trendingResponse =
                    tmdbApi.getTrendingMovies(
                        apiKey = BuildConfig.TMDB_API_KEY
                    )

                val trendingMovies =
                    trendingResponse.results
                        .filter { !it.backdropUrl.isNullOrEmpty() }
                        .take(30)

                val upcomingResponse =
                    tmdbApi.getUpcomingMovies(
                        apiKey = BuildConfig.TMDB_API_KEY,
                        language = "en-US",
                        region = "IN",
                        page = 1
                    )

                val today =
                    java.text.SimpleDateFormat(
                        "yyyy-MM-dd",
                        java.util.Locale.US
                    ).format(java.util.Date())

                val upcomingMovies =
                    upcomingResponse.results
                        .filter { movie ->
                            val releaseDate = movie.releaseDate
                            releaseDate != null && releaseDate.isNotBlank() && releaseDate > today && !movie.backdropUrl.isNullOrEmpty()
                        }
                        .distinctBy { it.id }
                        .take(30)

                bannerMovies = if (upcomingMovies.isNotEmpty()) upcomingMovies else trendingMovies

                if (bannerMovies.isNotEmpty()) {
                    currentBannerIndex = 0
                    showBannerMovie()
                    startBannerAutoSlide()
                } else {
                    txtBannerMovieName.text = "No Featured Movies"
                    txtBannerMovieInfo.text = "New movies coming soon"
                    imgMovieBanner.setImageResource(R.drawable.ic_poster_placeholder)
                }

                if (trendingMovies.isNotEmpty()) {
                    recyclerFeatured.adapter =
                        TmdbMovieAdapter(trendingMovies) { movie ->
                            openMovieDetails(movie)
                        }
                }

                generateAutomaticNotifications(trendingMovies, upcomingMovies)

            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Failed to load movies. Please check your connection and try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    // =========================================================
    // INDIAN MOVIES
    // =========================================================

    private fun loadIndianMovies() {

        lifecycleScope.launch {

            try {

                val response =
                    tmdbApi.getIndianMovies(

                        apiKey =
                            BuildConfig.TMDB_API_KEY,

                        language =
                            "hi|ta|te|ml|kn",

                        region =
                            "IN"
                    )


                if (
                    response.results.isEmpty()
                ) {

                    showNoMovies()

                } else {

                    noMoviesContainer.visibility =
                        View.GONE


                    recyclerIndianMovies.visibility =
                        View.VISIBLE


                    recyclerIndianMovies.adapter =
                        TmdbMovieAdapter(
                            response.results
                                .take(30)
                        ) { movie ->

                            openMovieDetails(
                                movie
                            )
                        }
                }


            } catch (e: Exception) {

                showNoMovies()
            }
        }
    }


    // =========================================================
    // SMART RECOMMENDATION SYSTEM (WATCHLIST + WATCH HISTORY)
    // =========================================================

    private fun loadSmartRecommendations() {
        lifecycleScope.launch {
            try {
                val recommendations = recommendationManager.getPersonalizedRecommendations()

                if (recommendations.isEmpty()) {
                    txtRecommendedMovies.visibility = View.GONE
                    recyclerRecommendedMovies.visibility = View.GONE
                    return@launch
                }

                txtRecommendedMovies.text = "Recommended For You"

                txtRecommendedMovies.visibility = View.VISIBLE
                recyclerRecommendedMovies.visibility = View.VISIBLE
                recyclerRecommendedMovies.adapter = TmdbMovieAdapter(recommendations) { movie ->
                    openMovieDetails(movie)
                }

            } catch (_: Exception) {
                txtRecommendedMovies.visibility = View.GONE
                recyclerRecommendedMovies.visibility = View.GONE
            }
        }
    }

    private fun loadUpcomingMoviesSection() {
        lifecycleScope.launch {
            try {
                val response = tmdbApi.getUpcomingMovies(BuildConfig.TMDB_API_KEY)
                val movies = response.results
                if (movies.isNotEmpty()) {
                    txtUpcomingMoviesHeader.visibility = View.VISIBLE
                    btnExploreUpcoming.visibility = View.VISIBLE
                    recyclerUpcomingMovies.visibility = View.VISIBLE
                    recyclerUpcomingMovies.adapter = TmdbMovieAdapter(movies) { movie ->
                        openMovieDetails(movie)
                    }
                } else {
                    txtUpcomingMoviesHeader.visibility = View.GONE
                    btnExploreUpcoming.visibility = View.GONE
                    recyclerUpcomingMovies.visibility = View.GONE
                }
            } catch (_: Exception) {
                txtUpcomingMoviesHeader.visibility = View.GONE
                btnExploreUpcoming.visibility = View.GONE
                recyclerUpcomingMovies.visibility = View.GONE
            }
        }
    }


    // =========================================================
    // MOVIES BY GENRE
    // =========================================================

    private fun loadMoviesByGenre(
        genreId: Int
    ) {

        lifecycleScope.launch {

            try {

                val response =
                    tmdbApi.getMoviesByGenre(

                        apiKey =
                            BuildConfig.TMDB_API_KEY,

                        genreId =
                            genreId,

                        language =
                            "en-US",

                        page =
                            1
                    )


                if (
                    response.results.isEmpty()
                ) {

                    showNoMovies()

                } else {

                    noMoviesContainer.visibility =
                        View.GONE


                    recyclerIndianMovies.visibility =
                        View.VISIBLE


                    recyclerIndianMovies.adapter =
                        TmdbMovieAdapter(
                            response.results
                        ) { movie ->

                            openMovieDetails(
                                movie
                            )
                        }
                }


            } catch (e: Exception) {

                showNoMovies()
            }
        }
    }


    // =========================================================
    // LANGUAGE MOVIES
    // =========================================================

    private fun loadLanguageMovies(
        languageCode: String
    ) {

        lifecycleScope.launch {

            try {

                val response =
                    tmdbApi.getIndianMovies(

                        apiKey =
                            BuildConfig.TMDB_API_KEY,

                        language =
                            languageCode,

                        region =
                            "IN"
                    )


                if (
                    response.results.isEmpty()
                ) {

                    showNoMovies()

                } else {

                    noMoviesContainer.visibility =
                        View.GONE


                    recyclerIndianMovies.visibility =
                        View.VISIBLE


                    recyclerIndianMovies.adapter =
                        TmdbMovieAdapter(
                            response.results
                        ) { movie ->

                            openMovieDetails(
                                movie
                            )
                        }
                }


            } catch (e: Exception) {

                showNoMovies()
            }
        }
    }


    // =========================================================
    // SEARCH MOVIES
    // =========================================================

    private fun searchMovies(
        query: String
    ) {

        lifecycleScope.launch {

            try {

                val response =
                    tmdbApi.searchMovies(

                        apiKey =
                            BuildConfig.TMDB_API_KEY,

                        query =
                            query,

                        language =
                            "en-US"
                    )


                if (
                    response.results.isEmpty()
                ) {

                    showNoMovies()

                } else {

                    noMoviesContainer.visibility =
                        View.GONE


                    recyclerIndianMovies.visibility =
                        View.VISIBLE


                    recyclerIndianMovies.adapter =
                        TmdbMovieAdapter(
                            response.results
                        ) { movie ->

                            openMovieDetails(
                                movie
                            )
                        }
                }


            } catch (e: Exception) {

                showNoMovies()
            }
        }
    }


    // =========================================================
    // OPEN MOVIE DETAILS
    // =========================================================

    private fun openMovieDetails(
        movie: TmdbMovie
    ) {

        val intent =
            Intent(
                this,
                MovieDetailsActivity::class.java
            )


        intent.putExtra(
            "movie_id",
            movie.id
        )


        intent.putExtra(
            "movie_title",
            movie.title
        )


        intent.putExtra(
            "movie_genre",
            "Movie"
        )


        intent.putExtra(
            "movie_rating",
            movie.voteAverage
        )


        intent.putExtra(
            "movie_description",
            movie.overview
        )


        intent.putExtra(
            "movie_image_url",
            movie.posterUrl
                ?: movie.backdropUrl
                ?: ""
        )


        startActivity(intent)
    }


    // =========================================================
    // NO MOVIES
    // =========================================================

    private fun showNoMovies() {

        recyclerIndianMovies.adapter =
            null


        recyclerIndianMovies.visibility =
            View.GONE


        noMoviesContainer.visibility =
            View.VISIBLE


        txtNoMovies.visibility =
            View.VISIBLE
    }


    private fun loadSouthIndianMovies() {
        lifecycleScope.launch {
            try {
                val response = tmdbApi.getSouthIndianMovies(
                    apiKey = BuildConfig.TMDB_API_KEY,
                    language = "ta|te|ml|kn"
                )

                if (response.results.isEmpty()) {
                    showNoMovies()
                } else {
                    noMoviesContainer.visibility = View.GONE
                    recyclerIndianMovies.visibility = View.VISIBLE
                    recyclerIndianMovies.adapter = TmdbMovieAdapter(response.results) { movie ->
                        openMovieDetails(movie)
                    }
                }
            } catch (_: Exception) {
                showNoMovies()
            }
        }
    }

    private fun loadHollywoodMovies() {
        lifecycleScope.launch {
            try {
                val response = tmdbApi.getHollywoodMovies(
                    apiKey = BuildConfig.TMDB_API_KEY
                )

                if (response.results.isEmpty()) {
                    showNoMovies()
                } else {
                    noMoviesContainer.visibility = View.GONE
                    recyclerIndianMovies.visibility = View.VISIBLE
                    recyclerIndianMovies.adapter = TmdbMovieAdapter(response.results) { movie ->
                        openMovieDetails(movie)
                    }
                }
            } catch (_: Exception) {
                showNoMovies()
            }
        }
    }



    override fun onResume() {
        super.onResume()
        if (::databaseHelper.isInitialized) {
            loadSmartRecommendations()
            loadHeaderPhoto()
        }
        startBannerAutoSlide()
    }

    private fun generateAutomaticNotifications(trendingMovies: List<TmdbMovie>, upcomingMovies: List<TmdbMovie>) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
                val userId = prefs.getLong("user_id", -1L)
                if (userId == -1L) return@launch

                val db = databaseHelper.readableDatabase
                val cursor = db.rawQuery("SELECT COUNT(*) FROM Notifications WHERE user_id = ?", arrayOf(userId.toString()))
                var totalCount = 0
                if (cursor.moveToFirst()) {
                    totalCount = cursor.getInt(0)
                }
                cursor.close()

                if (totalCount == 0) {
                    if (trendingMovies.isNotEmpty()) {
                        val topTrending = trendingMovies.first()
                        databaseHelper.insertNotification(
                            userId = userId,
                            title = "Trending Now",
                            message = "${topTrending.title} is trending this week. Check it out!",
                            type = "trending",
                            movieId = topTrending.id.toLong(),
                            createdAt = "Just now",
                            posterUrl = topTrending.posterUrl ?: "",
                            backdropUrl = topTrending.backdropUrl ?: topTrending.posterUrl ?: "",
                            rating = topTrending.voteAverage,
                            year = topTrending.releaseDate?.take(4) ?: "2024",
                            duration = "2h 15m",
                            genre = "Trending"
                        )
                    }

                    if (upcomingMovies.isNotEmpty()) {
                        val topUpcoming = upcomingMovies.first()
                        databaseHelper.insertNotification(
                            userId = userId,
                            title = "New Movie Release",
                            message = "${topUpcoming.title} is now available on CineMatch!",
                            type = "recommendation",
                            movieId = topUpcoming.id.toLong(),
                            createdAt = "1h ago",
                            posterUrl = topUpcoming.posterUrl ?: "",
                            backdropUrl = topUpcoming.backdropUrl ?: topUpcoming.posterUrl ?: "",
                            rating = topUpcoming.voteAverage,
                            year = topUpcoming.releaseDate?.take(4) ?: "2024",
                            duration = "2h 20m",
                            genre = "Upcoming"
                        )
                    }
                }

                withContext(Dispatchers.Main) {
                }
            } catch (_: Exception) {}
        }
    }

    override fun onPause() {
        bannerHandler.removeCallbacks(bannerRunnable)
        super.onPause()
    }

    private fun showNavigationDrawer() {
        val dialog = android.app.Dialog(this, android.R.style.Theme_Translucent_NoTitleBar)
        val view = layoutInflater.inflate(R.layout.dialog_navigation_drawer, null)
        dialog.setContentView(view)

        val window = dialog.window
        window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.82).toInt(),
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        )
        window?.setGravity(android.view.Gravity.START)
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        val name = prefs.getString("name", "CineMatch User") ?: "CineMatch User"
        view.findViewById<TextView>(R.id.txtDrawerName)?.text = name

        val userId = prefs.getLong("user_id", -1L)
        val avatarImg = view.findViewById<ImageView>(R.id.imgDrawerAvatar)
        if (userId != -1L && ::databaseHelper.isInitialized) {
            try {
                val photoBytes = databaseHelper.getProfilePhoto(userId)
                if (photoBytes != null && photoBytes.isNotEmpty()) {
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
                    if (bitmap != null && avatarImg != null) {
                        avatarImg.setImageBitmap(bitmap)
                    }
                }
            } catch (_: Exception) {}
        }

        view.findViewById<View>(R.id.btnCloseDrawer)?.setOnClickListener { dialog.dismiss() }
        view.findViewById<View>(R.id.menuHome)?.setOnClickListener { dialog.dismiss() }
        view.findViewById<View>(R.id.menuMovies)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, ExploreActivity::class.java))
        }
        view.findViewById<View>(R.id.menuRecommended)?.setOnClickListener {
            dialog.dismiss()
            recyclerRecommendedMovies.requestFocus()
        }
        view.findViewById<View>(R.id.menuTrending)?.setOnClickListener {
            dialog.dismiss()
            recyclerFeatured.requestFocus()
        }
        view.findViewById<View>(R.id.menuGenres)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, GenresActivity::class.java))
        }
        view.findViewById<View>(R.id.menuMyList)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, WatchlistActivity::class.java))
        }
        view.findViewById<View>(R.id.menuWatchHistory)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, WatchHistoryActivity::class.java))
        }
        view.findViewById<View>(R.id.menuNotifications)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
        view.findViewById<View>(R.id.menuProfile)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        view.findViewById<View>(R.id.menuSettings)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        view.findViewById<View>(R.id.menuHelp)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }
        view.findViewById<View>(R.id.menuLogout)?.setOnClickListener {
            dialog.dismiss()
            prefs.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }

        dialog.show()
    }

    private fun loadHeaderPhoto() {
        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        val userId = prefs.getLong("user_id", -1L)
        if (userId != -1L && ::databaseHelper.isInitialized) {
            try {
                val photoBytes = databaseHelper.getProfilePhoto(userId)
                if (photoBytes != null && photoBytes.isNotEmpty()) {
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
                    if (bitmap != null) {
                        btnProfile.scaleType = ImageView.ScaleType.CENTER_CROP
                        btnProfile.setPadding(0, 0, 0, 0)
                        btnProfile.setImageBitmap(bitmap)
                        return
                    }
                }
            } catch (_: Exception) {
            }
        }
        btnProfile.scaleType = ImageView.ScaleType.CENTER_CROP
        btnProfile.setPadding(0, 0, 0, 0)
        btnProfile.setImageResource(R.drawable.default_profile_avatar)
    }

    private val NOTIFICATION_PERMISSION_CODE = 201
    private val WELCOME_CHANNEL_ID = "cinematch_welcome_channel"

    private fun checkAndShowWelcomeNotification() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
                return
            }
        }
        postWelcomeNotification()
    }

    private fun loadPopularMoviesSection() {
        lifecycleScope.launch {
            val list = movieRepository.getPopularMovies()
            val recycler = findViewById<RecyclerView>(R.id.recyclerPopular)
            recycler?.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            recycler?.adapter = TmdbMovieAdapter(list) { movie -> openMovieDetails(movie) }
        }
    }

    private fun loadTopRatedMoviesSection() {
        lifecycleScope.launch {
            val list = movieRepository.getTopRatedMovies()
            val recycler = findViewById<RecyclerView>(R.id.recyclerTopRated)
            recycler?.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            recycler?.adapter = TmdbMovieAdapter(list) { movie -> openMovieDetails(movie) }
        }
    }

    private fun loadHollywoodMoviesSection() {
        lifecycleScope.launch {
            val list = movieRepository.getHollywoodMovies()
            val recycler = findViewById<RecyclerView>(R.id.recyclerHollywood)
            recycler?.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            recycler?.adapter = TmdbMovieAdapter(list) { movie -> openMovieDetails(movie) }
        }
    }

    private fun postWelcomeNotification() {
        val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "App Updates & Welcome"
            val descriptionText = "Welcome and general notifications for CineMatch"
            val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
            val channel = android.app.NotificationChannel(WELCOME_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = android.app.PendingIntent.getActivity(
            this, 0, intent, android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = androidx.core.app.NotificationCompat.Builder(this, WELCOME_CHANNEL_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("Welcome to CineMatch!")
            .setContentText("Explore trending movies, Indian hits, and AI recommendations.")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            notificationManager.notify(3001, builder.build())
        } catch (e: Exception) {
            // Fallback
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                postWelcomeNotification()
            }
        }
    }
}
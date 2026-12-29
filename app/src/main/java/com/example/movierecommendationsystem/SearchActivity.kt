package com.example.movierecommendationsystem

import android.Manifest
import android.app.Activity.RESULT_OK
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {

    private lateinit var btnMenu: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var btnTopNotification: ImageView
    private lateinit var imgTopAvatar: ShapeableImageView

    private lateinit var edtSearch: EditText
    private lateinit var btnClearSearch: ImageView
    private lateinit var btnVoiceSearch: View

    private lateinit var recyclerGenreChips: RecyclerView
    private lateinit var recyclerSearchResults: RecyclerView

    private lateinit var btnFilterYear: TextView
    private lateinit var btnFilterRating: TextView
    private lateinit var btnFilterSort: TextView

    private lateinit var txtResultsCount: TextView
    private lateinit var progressSearchLoading: ProgressBar
    private lateinit var txtNoResults: TextView

    private lateinit var btnNavHome: View
    private lateinit var btnNavSearch: View
    private lateinit var btnNavGenres: View
    private lateinit var btnNavWatchlist: View
    private lateinit var btnNavProfile: View

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var tmdbApi: TmdbApi

    private val moviesList = ArrayList<TmdbMovie>()
    private val masterMoviesList = ArrayList<TmdbMovie>()
    private lateinit var movieAdapter: SearchMovieAdapter
    private lateinit var genreChipAdapter: SearchGenreChipAdapter

    private var currentGenreId = 0
    private var selectedYear = "All"
    private var selectedMinRating = 0.0
    private var selectedSortBy = "Popularity"

    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        databaseHelper = DatabaseHelper(this)
        tmdbApi = TmdbApi.create()

        initViews()
        setupTopBarAndProfile()
        setupGenreChips()
        setupSearchResultsRecycler()
        setupSearchInput()
        setupFilterDropdowns()
        setupBottomNavigation()

        // Initial default load
        loadMovies(query = "", genreId = 0)
    }

    private fun initViews() {
        btnMenu = findViewById(R.id.btnMenu)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        btnTopNotification = findViewById(R.id.btnTopNotification)
        imgTopAvatar = findViewById(R.id.imgTopAvatar)

        edtSearch = findViewById(R.id.edtSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        btnVoiceSearch = findViewById(R.id.btnVoiceSearch)

        recyclerGenreChips = findViewById(R.id.recyclerGenreChips)
        recyclerSearchResults = findViewById(R.id.recyclerSearchResults)

        btnFilterYear = findViewById(R.id.btnFilterYear)
        btnFilterRating = findViewById(R.id.btnFilterRating)
        btnFilterSort = findViewById(R.id.btnFilterSort)

        txtResultsCount = findViewById(R.id.txtResultsCount)
        progressSearchLoading = findViewById(R.id.progressSearchLoading)
        txtNoResults = findViewById(R.id.txtNoResults)

        btnNavHome = findViewById(R.id.btnNavHome)
        btnNavSearch = findViewById(R.id.btnNavSearch)
        btnNavGenres = findViewById(R.id.btnNavGenres)
        btnNavWatchlist = findViewById(R.id.btnNavWatchlist)
        btnNavProfile = findViewById(R.id.btnNavProfile)
    }

    private fun setupTopBarAndProfile() {
        btnMenu.setOnClickListener { showNavigationDrawer() }
        btnTopSearch.setOnClickListener {
            edtSearch.requestFocus()
        }
        btnTopNotification.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        // Load avatar photo from DatabaseHelper / session
        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        val userId = prefs.getLong("user_id", -1L)
        if (userId != -1L) {
            try {
                val photoBytes = databaseHelper.getProfilePhoto(userId)
                if (photoBytes != null && photoBytes.isNotEmpty()) {
                    val bitmap = BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
                    if (bitmap != null) {
                        imgTopAvatar.setImageBitmap(bitmap)
                    }
                }
            } catch (_: Exception) {}
        }

        imgTopAvatar.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupGenreChips() {
        val chipItems = listOf(
            SearchChipItem("All", 0),
            SearchChipItem("Action", 28),
            SearchChipItem("Comedy", 35),
            SearchChipItem("Drama", 18),
            SearchChipItem("Horror", 27),
            SearchChipItem("Sci-Fi", 878),
            SearchChipItem("Filter", 0, isFilterButton = true)
        )

        genreChipAdapter = SearchGenreChipAdapter(chipItems) { chip ->
            if (chip.isFilterButton) {
                showFilterOptionsDialog()
            } else {
                currentGenreId = chip.genreId
                loadMovies(query = edtSearch.text.toString().trim(), genreId = currentGenreId)
            }
        }

        recyclerGenreChips.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerGenreChips.adapter = genreChipAdapter
    }

    private fun setupSearchResultsRecycler() {
        recyclerSearchResults.layoutManager = LinearLayoutManager(this)
        movieAdapter = SearchMovieAdapter(moviesList, databaseHelper) { movie ->
            openMovieDetails(movie)
        }
        recyclerSearchResults.adapter = movieAdapter
    }

    private fun setupSearchInput() {
        btnClearSearch.setOnClickListener {
            edtSearch.setText("")
            btnClearSearch.visibility = View.GONE
            loadMovies(query = "", genreId = currentGenreId)
        }

        btnVoiceSearch.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                startVoiceSearch()
            } else {
                requestMicrophonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE

                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(350) // Debounce search
                    if (query.isNotEmpty()) {
                        databaseHelper.addSearchQuery(1L, query)
                    }
                    loadMovies(query = query, genreId = currentGenreId)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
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

    private fun setupFilterDropdowns() {
        btnFilterYear.setOnClickListener {
            val years = arrayOf("All Years", "2024", "2023", "2022", "2021", "2020")
            AlertDialog.Builder(this)
                .setTitle("Select Release Year")
                .setItems(years) { _, which ->
                    selectedYear = if (which == 0) "All" else years[which]
                    btnFilterYear.text = if (selectedYear == "All") "Year  ▾" else "$selectedYear  ▾"
                    applyLocalFilters()
                }
                .show()
        }

        btnFilterRating.setOnClickListener {
            val ratings = arrayOf("All Ratings", "★ 8.0+", "★ 7.0+", "★ 6.0+", "★ 5.0+")
            val ratingValues = doubleArrayOf(0.0, 8.0, 7.0, 6.0, 5.0)

            AlertDialog.Builder(this)
                .setTitle("Select Minimum Rating")
                .setItems(ratings) { _, which ->
                    selectedMinRating = ratingValues[which]
                    btnFilterRating.text = if (which == 0) "★  Rating   ▾" else "★  ${ratings[which]}   ▾"
                    applyLocalFilters()
                }
                .show()
        }

        btnFilterSort.setOnClickListener {
            val options = arrayOf("Popularity", "Rating: High to Low", "Release Year: Newest")
            AlertDialog.Builder(this)
                .setTitle("Sort Movies By")
                .setItems(options) { _, which ->
                    selectedSortBy = options[which]
                    btnFilterSort.text = "$selectedSortBy  ▾"
                    applyLocalFilters()
                }
                .show()
        }
    }

    private fun setupBottomNavigation() {
        btnNavHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        btnNavSearch.setOnClickListener {
            // Already on search, scroll to top
            findViewById<View>(R.id.nestedScroll)?.scrollTo(0, 0)
        }

        btnNavGenres.setOnClickListener {
            startActivity(Intent(this, GenresActivity::class.java))
        }

        btnNavWatchlist.setOnClickListener {
            startActivity(Intent(this, WatchlistActivity::class.java))
        }

        btnNavProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun loadMovies(query: String, genreId: Int) {
        progressSearchLoading.visibility = View.VISIBLE
        txtNoResults.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val apiKey = BuildConfig.TMDB_API_KEY
                val response: TmdbMovieResponse = when {
                    query.isNotEmpty() -> {
                        tmdbApi.searchMovies(apiKey = apiKey, query = query)
                    }
                    genreId != 0 -> {
                        tmdbApi.getMoviesByGenre(apiKey = apiKey, genreId = genreId)
                    }
                    else -> {
                        tmdbApi.getPopularMovies(apiKey = apiKey)
                    }
                }

                masterMoviesList.clear()
                val validMovies = response.results.filter { !it.posterUrl.isNullOrEmpty() || !it.backdropUrl.isNullOrEmpty() }
                masterMoviesList.addAll(validMovies)

                applyLocalFilters()

            } catch (e: Exception) {
                txtNoResults.visibility = View.VISIBLE
                txtResultsCount.text = "0 Results"
                moviesList.clear()
                movieAdapter.notifyDataSetChanged()
            } finally {
                progressSearchLoading.visibility = View.GONE
            }
        }
    }

    private fun applyLocalFilters() {
        var filtered = masterMoviesList.toList()

        // Filter by year if selected
        if (selectedYear != "All") {
            filtered = filtered.filter { movie ->
                !movie.releaseDate.isNullOrEmpty() && movie.releaseDate.startsWith(selectedYear)
            }
        }

        // Filter by rating
        if (selectedMinRating > 0.0) {
            filtered = filtered.filter { movie ->
                movie.voteAverage >= selectedMinRating
            }
        }

        // Sort
        filtered = when {
            selectedSortBy.contains("Rating") -> filtered.sortedByDescending { it.voteAverage }
            selectedSortBy.contains("Release Year") -> filtered.sortedByDescending { it.releaseDate ?: "" }
            else -> filtered
        }

        moviesList.clear()
        moviesList.addAll(filtered)
        movieAdapter.notifyDataSetChanged()

        txtResultsCount.text = "${moviesList.size} Results"
        txtNoResults.visibility = if (moviesList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showFilterOptionsDialog() {
        val options = arrayOf("All", "Action", "Comedy", "Drama", "Horror", "Sci-Fi")
        val ids = intArrayOf(0, 28, 35, 18, 27, 878)

        AlertDialog.Builder(this)
            .setTitle("Filter By Genre")
            .setItems(options) { _, which ->
                currentGenreId = ids[which]
                genreChipAdapter.selectGenreId(currentGenreId)
                loadMovies(query = edtSearch.text.toString().trim(), genreId = currentGenreId)
            }
            .show()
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

    private fun showNavigationDrawer() {
        val dialog = Dialog(this, android.R.style.Theme_Translucent_NoTitleBar)
        val view = layoutInflater.inflate(R.layout.dialog_navigation_drawer, null)
        dialog.setContentView(view)

        val window = dialog.window
        window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.82).toInt(),
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        window?.setGravity(android.view.Gravity.START)
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        val name = prefs.getString("name", "CineMatch User") ?: "CineMatch User"
        view.findViewById<TextView>(R.id.txtDrawerName)?.text = name

        val userId = prefs.getLong("user_id", -1L)
        val avatarImg = view.findViewById<ImageView>(R.id.imgDrawerAvatar)
        if (userId != -1L) {
            try {
                val photoBytes = databaseHelper.getProfilePhoto(userId)
                if (photoBytes != null && photoBytes.isNotEmpty()) {
                    val bitmap = BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
                    if (bitmap != null && avatarImg != null) {
                        avatarImg.setImageBitmap(bitmap)
                    }
                }
            } catch (_: Exception) {}
        }

        view.findViewById<View>(R.id.btnCloseDrawer)?.setOnClickListener { dialog.dismiss() }
        view.findViewById<View>(R.id.menuHome)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        view.findViewById<View>(R.id.menuMovies)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, ExploreActivity::class.java))
        }
        view.findViewById<View>(R.id.menuRecommended)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        view.findViewById<View>(R.id.menuTrending)?.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, ExploreActivity::class.java))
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
            startActivity(Intent(this, EditProfileActivity::class.java))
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

    override fun onResume() {
        super.onResume()
        if (::movieAdapter.isInitialized) {
            movieAdapter.notifyDataSetChanged()
        }
    }
}

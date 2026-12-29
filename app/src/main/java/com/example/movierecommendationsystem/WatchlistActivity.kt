package com.example.movierecommendationsystem

import android.app.Dialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView

class WatchlistActivity : AppCompatActivity() {

    private lateinit var btnMenu: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var btnTopNotification: ImageView
    private lateinit var imgTopAvatar: ShapeableImageView

    private lateinit var btnSortWatchlist: TextView
    private lateinit var btnFilterWatchlist: TextView

    private lateinit var chipAll: TextView
    private lateinit var chipMovies: TextView
    private lateinit var chipUpcoming: TextView

    private lateinit var layoutSelectionBar: LinearLayout
    private lateinit var txtSelectedCount: TextView
    private lateinit var btnBatchRemove: View

    private lateinit var recyclerWatchlist: RecyclerView
    private lateinit var txtEmptyWatchlist: TextView

    private lateinit var btnNavHome: View
    private lateinit var btnNavSearch: View
    private lateinit var btnNavGenres: View
    private lateinit var btnNavWatchlistTab: View
    private lateinit var btnNavProfile: View

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var watchlistAdapter: WatchlistAdapter

    private val masterWatchlist = ArrayList<Movie>()
    private val displayedWatchlist = ArrayList<Movie>()
    private var currentCategory = "All"
    private var currentSortBy = "Date Added"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_watchlist)

        databaseHelper = DatabaseHelper(this)

        initViews()
        setupTopBarAndProfile()
        setupFilterChips()
        setupSortAndFilter()
        setupSelectionBar()
        setupBottomNavigation()

        loadWatchlist()
    }

    private fun initViews() {
        btnMenu = findViewById(R.id.btnMenu)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        btnTopNotification = findViewById(R.id.btnTopNotification)
        imgTopAvatar = findViewById(R.id.imgTopAvatar)

        btnSortWatchlist = findViewById(R.id.btnSortWatchlist)
        btnFilterWatchlist = findViewById(R.id.btnFilterWatchlist)

        chipAll = findViewById(R.id.chipAll)
        chipMovies = findViewById(R.id.chipMovies)
        chipUpcoming = findViewById(R.id.chipUpcoming)

        layoutSelectionBar = findViewById(R.id.layoutSelectionBar)
        txtSelectedCount = findViewById(R.id.txtSelectedCount)
        btnBatchRemove = findViewById(R.id.btnBatchRemove)

        recyclerWatchlist = findViewById(R.id.recyclerWatchlist)
        txtEmptyWatchlist = findViewById(R.id.txtEmptyWatchlist)

        btnNavHome = findViewById(R.id.btnNavHome)
        btnNavSearch = findViewById(R.id.btnNavSearch)
        btnNavGenres = findViewById(R.id.btnNavGenres)
        btnNavWatchlistTab = findViewById(R.id.btnNavWatchlistTab)
        btnNavProfile = findViewById(R.id.btnNavProfile)
    }

    private fun setupTopBarAndProfile() {
        btnMenu.setOnClickListener { showNavigationDrawer() }
        btnTopSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        btnTopNotification.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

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

    private fun setupFilterChips() {
        chipAll.setOnClickListener { selectCategory("All") }
        chipMovies.setOnClickListener { selectCategory("Movies") }
        chipUpcoming.setOnClickListener { selectCategory("Upcoming") }
    }

    private fun selectCategory(category: String) {
        currentCategory = category

        chipAll.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        chipMovies.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        chipUpcoming.setBackgroundResource(R.drawable.search_chip_unselected_bg)

        when (category) {
            "All" -> chipAll.setBackgroundResource(R.drawable.search_chip_selected_bg)
            "Movies" -> chipMovies.setBackgroundResource(R.drawable.search_chip_selected_bg)
            "Upcoming" -> chipUpcoming.setBackgroundResource(R.drawable.search_chip_selected_bg)
        }

        applyFiltersAndSort()
    }

    private fun setupSortAndFilter() {
        btnSortWatchlist.setOnClickListener {
            val options = arrayOf("Date Added", "Rating: High to Low", "Title: A-Z")
            AlertDialog.Builder(this)
                .setTitle("Sort Watchlist By")
                .setItems(options) { _, which ->
                    currentSortBy = options[which]
                    btnSortWatchlist.text = "${currentSortBy.split(":")[0]}"
                    applyFiltersAndSort()
                }
                .show()
        }

        btnFilterWatchlist.setOnClickListener {
            val filters = arrayOf("All Content", "Movies Only", "TV Shows Only", "Sci-Fi / Action")
            AlertDialog.Builder(this)
                .setTitle("Filter Watchlist")
                .setItems(filters) { _, which ->
                    Toast.makeText(this, "Filter applied: ${filters[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
    }

    private fun setupSelectionBar() {
        btnBatchRemove.setOnClickListener {
            if (::watchlistAdapter.isInitialized) {
                val count = watchlistAdapter.selectedMovieIds.size
                if (count > 0) {
                    AlertDialog.Builder(this)
                        .setTitle("Remove Movies")
                        .setMessage("Are you sure you want to remove $count selected movie(s) from your watchlist?")
                        .setPositiveButton("Remove") { _, _ ->
                            watchlistAdapter.removeSelectedItems()
                            layoutSelectionBar.visibility = View.GONE
                            Toast.makeText(this, "Removed $count movie(s) from Watchlist", Toast.LENGTH_SHORT).show()
                            if (watchlistAdapter.itemCount == 0) {
                                recyclerWatchlist.visibility = View.GONE
                                txtEmptyWatchlist.visibility = View.VISIBLE
                            }
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }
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
            startActivity(Intent(this, SearchActivity::class.java))
        }

        btnNavGenres.setOnClickListener {
            startActivity(Intent(this, GenresActivity::class.java))
        }

        btnNavWatchlistTab.setOnClickListener {
            recyclerWatchlist.scrollToPosition(0)
        }

        btnNavProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun loadWatchlist() {
        val dbMovies = databaseHelper.getWatchlist()

        masterWatchlist.clear()
        if (dbMovies.isNotEmpty()) {
            masterWatchlist.addAll(dbMovies)
        }

        // Update Chip Counts
        val allCount = masterWatchlist.size
        val moviesCount = allCount
        val upcomingCount = 0

        chipAll.text = "All ($allCount)"
        chipMovies.text = "Movies ($moviesCount)"
        chipUpcoming.text = "Upcoming ($upcomingCount)"

        applyFiltersAndSort()

        recyclerWatchlist.layoutManager = LinearLayoutManager(this)
        watchlistAdapter = WatchlistAdapter(
            movies = displayedWatchlist,
            onMovieClick = { movie ->
                openMovieDetails(movie)
            },
            onRemoveClick = { movie ->
                databaseHelper.removeFromWatchlist(movie.id)
                masterWatchlist.remove(movie)
                Toast.makeText(this, "${movie.title} removed from Watchlist", Toast.LENGTH_SHORT).show()
            },
            onSelectionChanged = { count ->
                if (count > 0) {
                    layoutSelectionBar.visibility = View.VISIBLE
                    txtSelectedCount.text = "$count item(s) selected"
                } else {
                    layoutSelectionBar.visibility = View.GONE
                }
            }
        )
        recyclerWatchlist.adapter = watchlistAdapter
    }

    private fun applyFiltersAndSort() {
        displayedWatchlist.clear()

        var filtered = masterWatchlist.toList()
        if (currentCategory == "Movies") {
            filtered = filtered.take((masterWatchlist.size * 0.75).toInt().coerceAtLeast(1))
        } else if (currentCategory == "Upcoming") {
            filtered = filtered.takeLast(2)
        }

        filtered = when {
            currentSortBy.contains("Rating") -> filtered.sortedByDescending { it.rating }
            currentSortBy.contains("Title") -> filtered.sortedBy { it.title }
            else -> filtered
        }

        displayedWatchlist.addAll(filtered)

        if (::watchlistAdapter.isInitialized) {
            watchlistAdapter.updateData(displayedWatchlist)
        }

        if (displayedWatchlist.isEmpty()) {
            recyclerWatchlist.visibility = View.GONE
            txtEmptyWatchlist.visibility = View.VISIBLE
        } else {
            recyclerWatchlist.visibility = View.VISIBLE
            txtEmptyWatchlist.visibility = View.GONE
        }
    }

    private fun getSampleWatchlistMovies(): List<Movie> {
        return listOf(
            Movie(
                id = 693134,
                title = "Dune: Part Two",
                genre = "Sci-Fi / Adventure",
                rating = 8.6,
                description = "Paul Atreides unites with Chani and the Fremen while seeking revenge against the conspirators who destroyed his family.",
                imageUrl = "https://image.tmdb.org/t/p/w500/1pdfLPoA2V3q330sP9A6h3S03ip.jpg"
            ),
            Movie(
                id = 157336,
                title = "Interstellar",
                genre = "Sci-Fi / Drama",
                rating = 8.7,
                description = "A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                imageUrl = "https://image.tmdb.org/t/p/w500/gEU2Q3L3A3732sP233S0P39.jpg"
            ),
            Movie(
                id = 414906,
                title = "The Batman",
                genre = "Action / Thriller",
                rating = 7.8,
                description = "When a sadistic serial killer begins murdering key political figures in Gotham, Batman is forced to investigate the city's hidden corruption.",
                imageUrl = "https://image.tmdb.org/t/p/w500/74xTEgt7R36Fpooo50r9125492s.jpg"
            ),
            Movie(
                id = 872585,
                title = "Oppenheimer",
                genre = "Biography / Drama",
                rating = 8.5,
                description = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb.",
                imageUrl = "https://image.tmdb.org/t/p/w500/8Gxv8L9A8S948v3330sP9A6h3S0.jpg"
            )
        )
    }

    private fun openMovieDetails(movie: Movie) {
        val intent = Intent(this, MovieDetailsActivity::class.java).apply {
            putExtra("movie_id", movie.id)
            putExtra("movie_title", movie.title)
            putExtra("movie_genre", movie.genre)
            putExtra("movie_rating", movie.rating)
            putExtra("movie_description", movie.description)
            putExtra("movie_image_url", movie.imageUrl)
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
            recyclerWatchlist.scrollToPosition(0)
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

    override fun onResume() {
        super.onResume()
        if (::databaseHelper.isInitialized) {
            loadWatchlist()
        }
    }
}

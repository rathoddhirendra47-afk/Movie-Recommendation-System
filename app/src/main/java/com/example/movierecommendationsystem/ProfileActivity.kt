package com.example.movierecommendationsystem

import android.app.Dialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.imageview.ShapeableImageView

class ProfileActivity : AppCompatActivity() {

    private lateinit var btnMenu: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var btnTopNotification: ImageView
    private lateinit var imgTopAvatar: ShapeableImageView

    private lateinit var imgProfile: ShapeableImageView
    private lateinit var btnChangePhotoHero: ImageView
    private lateinit var txtName: TextView
    private lateinit var btnEditName: ImageView
    private lateinit var txtEmail: TextView

    private lateinit var txtWatchedCount: TextView
    private lateinit var txtWatchlistCount: TextView
    private lateinit var txtRatingsCount: TextView

    private lateinit var cardWatched: View
    private lateinit var cardWatchlist: View
    private lateinit var cardRatings: View

    private lateinit var menuEditProfile: View
    private lateinit var menuMyWatchlist: View
    private lateinit var menuWatchHistory: View
    private lateinit var menuMyRatings: View
    private lateinit var menuNotifications: View
    private lateinit var menuSettings: View
    private lateinit var menuHelpSupport: View

    private lateinit var btnLogout: View

    private lateinit var btnNavHome: View
    private lateinit var btnNavSearch: View
    private lateinit var btnNavGenres: View
    private lateinit var btnNavWatchlist: View
    private lateinit var btnNavProfile: View

    private lateinit var databaseHelper: DatabaseHelper

    private val prefs by lazy {
        getSharedPreferences("auth_session", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        databaseHelper = DatabaseHelper(this)

        if (!prefs.getBoolean("logged_in", false)) {
            openLogin()
            return
        }

        initViews()
        setupTopBar()
        setupClickListeners()
        setupBottomNavigation()
        loadProfileData()
    }

    private fun initViews() {
        btnMenu = findViewById(R.id.btnMenu)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        btnTopNotification = findViewById(R.id.btnTopNotification)
        imgTopAvatar = findViewById(R.id.imgTopAvatar)

        imgProfile = findViewById(R.id.imgProfile)
        btnChangePhotoHero = findViewById(R.id.btnChangePhotoHero)
        txtName = findViewById(R.id.txtName)
        btnEditName = findViewById(R.id.btnEditName)
        txtEmail = findViewById(R.id.txtEmail)

        txtWatchedCount = findViewById(R.id.txtWatchedCount)
        txtWatchlistCount = findViewById(R.id.txtWatchlistCount)
        txtRatingsCount = findViewById(R.id.txtRatingsCount)

        cardWatched = findViewById(R.id.cardWatched)
        cardWatchlist = findViewById(R.id.cardWatchlist)
        cardRatings = findViewById(R.id.cardRatings)

        menuEditProfile = findViewById(R.id.menuEditProfile)
        menuMyWatchlist = findViewById(R.id.menuMyWatchlist)
        menuWatchHistory = findViewById(R.id.menuWatchHistory)
        menuMyRatings = findViewById(R.id.menuMyRatings)
        menuNotifications = findViewById(R.id.menuNotifications)
        menuSettings = findViewById(R.id.menuSettings)
        menuHelpSupport = findViewById(R.id.menuHelpSupport)

        btnLogout = findViewById(R.id.btnLogout)

        btnNavHome = findViewById(R.id.btnNavHome)
        btnNavSearch = findViewById(R.id.btnNavSearch)
        btnNavGenres = findViewById(R.id.btnNavGenres)
        btnNavWatchlist = findViewById(R.id.btnNavWatchlist)
        btnNavProfile = findViewById(R.id.btnNavProfile)
    }

    private fun setupTopBar() {
        btnMenu.setOnClickListener { showNavigationDrawer() }
        btnTopSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        btnTopNotification.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
        imgTopAvatar.setOnClickListener {
            findViewById<View>(R.id.nestedScrollProfile)?.scrollTo(0, 0)
        }
    }

    private fun setupClickListeners() {
        btnChangePhotoHero.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        btnEditName.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        // Stats Clicks
        cardWatched.setOnClickListener {
            startActivity(Intent(this, WatchHistoryActivity::class.java))
        }

        cardWatchlist.setOnClickListener {
            startActivity(Intent(this, WatchlistActivity::class.java))
        }

        cardRatings.setOnClickListener {
            val count = txtRatingsCount.text.toString()
            Toast.makeText(this, "You have given $count movie ratings ★", Toast.LENGTH_SHORT).show()
        }

        // Menu Option Clicks
        menuEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        menuMyWatchlist.setOnClickListener {
            startActivity(Intent(this, WatchlistActivity::class.java))
        }

        menuWatchHistory.setOnClickListener {
            startActivity(Intent(this, WatchHistoryActivity::class.java))
        }

        menuMyRatings.setOnClickListener {
            val count = txtRatingsCount.text.toString()
            Toast.makeText(this, "My Ratings: $count movies rated", Toast.LENGTH_SHORT).show()
        }

        menuNotifications.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        menuSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        menuHelpSupport.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout") { _, _ ->
                    prefs.edit().clear().apply()
                    openLogin()
                }
                .setNegativeButton("Cancel", null)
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
            startActivity(Intent(this, SearchActivity::class.java))
        }

        btnNavGenres.setOnClickListener {
            startActivity(Intent(this, GenresActivity::class.java))
        }

        btnNavWatchlist.setOnClickListener {
            startActivity(Intent(this, WatchlistActivity::class.java))
        }

        btnNavProfile.setOnClickListener {
            findViewById<View>(R.id.nestedScrollProfile)?.scrollTo(0, 0)
        }
    }

    private fun loadProfileData() {
        val name = prefs.getString("name", "Dhirendra Rathod") ?: "Dhirendra Rathod"
        val email = prefs.getString("email", "dhirendra9@gmail.com") ?: "dhirendra9@gmail.com"

        txtName.text = name
        txtEmail.text = email

        loadProfilePhoto()
        loadStatistics()
    }

    private fun loadProfilePhoto() {
        val userId = prefs.getLong("user_id", -1L)
        if (userId == -1L) {
            imgProfile.setImageResource(R.drawable.default_profile_avatar)
            imgTopAvatar.setImageResource(R.drawable.default_profile_avatar)
            return
        }

        try {
            val photoBytes = databaseHelper.getProfilePhoto(userId)
            if (photoBytes != null && photoBytes.isNotEmpty()) {
                val bitmap = BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
                if (bitmap != null) {
                    imgProfile.setImageBitmap(bitmap)
                    imgTopAvatar.setImageBitmap(bitmap)
                    return
                }
            }
        } catch (_: Exception) {}

        imgProfile.setImageResource(R.drawable.default_profile_avatar)
        imgTopAvatar.setImageResource(R.drawable.default_profile_avatar)
    }

    private fun loadStatistics() {
        try {
            val userId = prefs.getLong("user_id", -1L)
            val stats = if (userId != -1L) databaseHelper.getWatchStats(userId) else WatchStats()
            val watchlist = databaseHelper.getWatchlist().size
            val ratings = if (userId != -1L) databaseHelper.getUserReviewsCount(userId) else 0

            txtWatchedCount.text = "${stats.totalWatched} (${stats.totalHours}h)"
            txtWatchlistCount.text = watchlist.toString()
            txtRatingsCount.text = if (stats.averageUserRating > 0) "★ ${stats.averageUserRating}" else ratings.toString()

        } catch (_: Exception) {
            txtWatchedCount.text = "0"
            txtWatchlistCount.text = "0"
            txtRatingsCount.text = "0"
        }
    }

    private fun openLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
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
            findViewById<View>(R.id.nestedScrollProfile)?.scrollTo(0, 0)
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
            openLogin()
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        if (prefs.getBoolean("logged_in", false)) {
            loadProfileData()
        }
    }
}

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
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView

class NotificationsActivity : AppCompatActivity() {

    private lateinit var btnMenu: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var btnTopNotification: ImageView
    private lateinit var imgTopAvatar: ShapeableImageView

    private lateinit var chipAll: TextView
    private lateinit var chipRecommendations: TextView
    private lateinit var chipUpdates: TextView
    private lateinit var chipWatchlist: TextView

    private lateinit var recyclerNotifications: RecyclerView
    private lateinit var notificationAdapter: NotificationAdapter

    private lateinit var btnNavHome: View
    private lateinit var btnNavSearch: View
    private lateinit var btnNavGenres: View
    private lateinit var btnNavWatchlist: View
    private lateinit var btnNavProfile: View

    private lateinit var databaseHelper: DatabaseHelper

    private val masterNotifications = ArrayList<NotificationItem>()
    private val displayedNotifications = ArrayList<NotificationItem>()
    private var currentCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        databaseHelper = DatabaseHelper(this)

        initViews()
        setupTopBarAndProfile()
        setupFilterChips()
        loadNotifications()
        setupRecycler()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun initViews() {
        btnMenu = findViewById(R.id.btnMenu)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        btnTopNotification = findViewById(R.id.btnTopNotification)
        imgTopAvatar = findViewById(R.id.imgTopAvatar)

        chipAll = findViewById(R.id.chipAll)
        chipRecommendations = findViewById(R.id.chipRecommendations)
        chipUpdates = findViewById(R.id.chipUpdates)
        chipWatchlist = findViewById(R.id.chipWatchlist)

        recyclerNotifications = findViewById(R.id.recyclerNotifications)

        btnNavHome = findViewById(R.id.btnNavHome)
        btnNavSearch = findViewById(R.id.btnNavSearch)
        btnNavGenres = findViewById(R.id.btnNavGenres)
        btnNavWatchlist = findViewById(R.id.btnNavWatchlist)
        btnNavProfile = findViewById(R.id.btnNavProfile)
    }

    private fun setupTopBarAndProfile() {
        btnMenu.setOnClickListener { showNavigationDrawer() }
        btnTopSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        btnTopNotification.setOnClickListener {
            // Already on Notifications
            recyclerNotifications.scrollToPosition(0)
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
        chipRecommendations.setOnClickListener { selectCategory("Recommendations") }
        chipUpdates.setOnClickListener { selectCategory("Updates") }
        chipWatchlist.setOnClickListener { selectCategory("Watchlist") }
    }

    private fun selectCategory(category: String) {
        currentCategory = category

        // Reset backgrounds
        chipAll.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        chipRecommendations.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        chipUpdates.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        chipWatchlist.setBackgroundResource(R.drawable.search_chip_unselected_bg)

        when (category) {
            "All" -> chipAll.setBackgroundResource(R.drawable.search_chip_selected_bg)
            "Recommendations" -> chipRecommendations.setBackgroundResource(R.drawable.search_chip_selected_bg)
            "Updates" -> chipUpdates.setBackgroundResource(R.drawable.search_chip_selected_bg)
            "Watchlist" -> chipWatchlist.setBackgroundResource(R.drawable.search_chip_selected_bg)
        }

        filterNotifications()
    }

    private fun loadNotifications() {
        masterNotifications.clear()
        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        val userId = prefs.getLong("user_id", -1L)
        if (userId != -1L && ::databaseHelper.isInitialized) {
            val dbNotifications = databaseHelper.getNotifications(userId)
            if (dbNotifications.isNotEmpty()) {
                masterNotifications.addAll(dbNotifications)
            }
        }
        filterNotifications()
    }

    private fun filterNotifications() {
        displayedNotifications.clear()
        if (currentCategory == "All") {
            displayedNotifications.addAll(masterNotifications)
        } else {
            displayedNotifications.addAll(masterNotifications.filter { it.category.equals(currentCategory, ignoreCase = true) })
        }
        if (::notificationAdapter.isInitialized) {
            notificationAdapter.updateData(displayedNotifications)
        }
    }

    private fun setupRecycler() {
        filterNotifications()
        recyclerNotifications.layoutManager = LinearLayoutManager(this)
        notificationAdapter = NotificationAdapter(
            notifications = displayedNotifications,
            onItemClick = { item ->
                databaseHelper.markNotificationRead(item.id.toLong(), true)
                openNotificationDetail(item)
            },
            onDeleteItem = { item ->
                databaseHelper.deleteNotification(item.id.toLong())
                masterNotifications.remove(item)
            }
        )
        recyclerNotifications.adapter = notificationAdapter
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
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun openNotificationDetail(item: NotificationItem) {
        val intent = Intent(this, NotificationDetailActivity::class.java).apply {
            putExtra("notification_item", item)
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
            recyclerNotifications.scrollToPosition(0)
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
}

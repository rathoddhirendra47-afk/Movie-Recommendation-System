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

class SettingsActivity : AppCompatActivity() {

    private lateinit var btnMenu: ImageView
    private lateinit var btnTopSearch: ImageView
    private lateinit var btnTopNotification: ImageView
    private lateinit var imgTopAvatar: ShapeableImageView

    // Account Group
    private lateinit var settingEditProfile: View
    private lateinit var settingChangePassword: View
    private lateinit var settingManageEmail: View
    private lateinit var settingManagePhone: View

    // App Preferences Group
    private lateinit var settingContentPref: View
    private lateinit var txtValContentPref: TextView
    private lateinit var settingAppearance: View

    // Privacy & Security Group
    private lateinit var settingPermissionManager: View
    private lateinit var settingPrivacy: View
    private lateinit var settingBlockedUsers: View
    private lateinit var settingDeleteAccount: View

    // Support Group
    private lateinit var settingHelp: View
    private lateinit var settingAbout: View

    // Bottom Navigation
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
        setContentView(R.layout.activity_settings)

        databaseHelper = DatabaseHelper(this)

        initViews()
        setupTopBarAndProfile()
        setupSettingClickListeners()
        setupBottomNavigation()
    }

    private fun initViews() {
        btnMenu = findViewById(R.id.btnMenu)
        btnTopSearch = findViewById(R.id.btnTopSearch)
        btnTopNotification = findViewById(R.id.btnTopNotification)
        imgTopAvatar = findViewById(R.id.imgTopAvatar)

        settingEditProfile = findViewById(R.id.settingEditProfile)
        settingChangePassword = findViewById(R.id.settingChangePassword)
        settingManageEmail = findViewById(R.id.settingManageEmail)
        settingManagePhone = findViewById(R.id.settingManagePhone)

        settingContentPref = findViewById(R.id.settingContentPref)
        txtValContentPref = findViewById(R.id.txtValContentPref)
        settingAppearance = findViewById(R.id.settingAppearance)

        // Load saved preferences
        txtValContentPref.text = prefs.getString("content_preference", "All Content")

        settingPermissionManager = findViewById(R.id.settingPermissionManager)
        settingPrivacy = findViewById(R.id.settingPrivacy)
        settingBlockedUsers = findViewById(R.id.settingBlockedUsers)
        settingDeleteAccount = findViewById(R.id.settingDeleteAccount)

        settingHelp = findViewById(R.id.settingHelp)
        settingAbout = findViewById(R.id.settingAbout)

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
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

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

    private fun setupSettingClickListeners() {
        // 1. Account
        settingEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        settingChangePassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        settingManageEmail.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        settingManagePhone.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        // 2. App Preferences
        settingAppearance.setOnClickListener {
            startActivity(Intent(this, ThemeActivity::class.java))
        }

        settingContentPref.setOnClickListener {
            val preferences = arrayOf("All Content", "Family Friendly", "Hindi & Regional Focus", "Hollywood & International")
            AlertDialog.Builder(this)
                .setTitle("Content Preferences")
                .setItems(preferences) { _, which ->
                    val chosen = preferences[which]
                    txtValContentPref.text = chosen
                    prefs.edit().putString("content_preference", chosen).apply()
                    Toast.makeText(this, "Content preference updated: $chosen", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // 3. Privacy & Security
        settingPermissionManager.setOnClickListener {
            startActivity(Intent(this, PermissionManagerActivity::class.java))
        }

        settingPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }

        settingBlockedUsers.setOnClickListener {
            Toast.makeText(this, "You have 0 blocked users", Toast.LENGTH_SHORT).show()
        }

        settingDeleteAccount.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? All your watchlist, history, and profile data will be permanently removed.")
                .setPositiveButton("Delete") { _, _ ->
                    val userId = prefs.getLong("user_id", -1L)
                    if (userId != -1L) {
                        databaseHelper.deleteUser(userId)
                    }
                    prefs.edit().clear().apply()
                    Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // 4. Support
        settingHelp.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicyActivity::class.java))
        }

        settingAbout.setOnClickListener {
            startActivity(Intent(this, TermsActivity::class.java))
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
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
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
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
        view.findViewById<View>(R.id.menuSettings)?.setOnClickListener {
            dialog.dismiss()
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

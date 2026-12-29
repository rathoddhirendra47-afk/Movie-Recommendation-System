package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SplashActivity : AppCompatActivity() {

    private val splashDelay = 2400L
    private val handler = Handler(Looper.getMainLooper())

    private val navigateNext = Runnable {
        if (!isFinishing && !isDestroyed) {
            val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
            val isLoggedIn = prefs.getBoolean("logged_in", false)
            val targetActivity = if (isLoggedIn) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            val intent = Intent(this, targetActivity)
            startActivity(intent)
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        loadTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Allow tapping anywhere to skip splash instantly
        findViewById<View>(android.R.id.content).setOnClickListener {
            handler.removeCallbacks(navigateNext)
            navigateNext.run()
        }

        // Cinematic scale-up and fade-in animations
        val centerContent = findViewById<View>(R.id.centerContent)
        val loadingSection = findViewById<View>(R.id.loadingSection)

        centerContent?.alpha = 0f
        centerContent?.scaleX = 0.8f
        centerContent?.scaleY = 0.8f

        loadingSection?.alpha = 0f

        centerContent?.animate()
            ?.alpha(1f)
            ?.scaleX(1f)
            ?.scaleY(1f)
            ?.setDuration(900)
            ?.setInterpolator(android.view.animation.OvershootInterpolator(1.1f))
            ?.start()

        loadingSection?.animate()
            ?.alpha(1f)
            ?.setDuration(1000)
            ?.setStartDelay(400)
            ?.start()

        handler.postDelayed(navigateNext, splashDelay)
    }

    private fun loadTheme() {
        val preferences = getSharedPreferences("CineMatchSettings", MODE_PRIVATE)
        val theme = preferences.getString("theme", "system")
        when (theme) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark", "oled" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(navigateNext)
        super.onDestroy()
    }
}

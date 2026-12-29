package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        if (prefs.getBoolean("onboarded", false)) {
            checkLoginAndNavigate()
            return
        }

        setContentView(R.layout.activity_onboarding)

        findViewById<Button>(R.id.btnGetStarted).setOnClickListener {
            prefs.edit().putBoolean("onboarded", true).apply()
            checkLoginAndNavigate()
        }
    }

    private fun checkLoginAndNavigate() {
        val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("logged_in", false)
        val target = if (isLoggedIn) MainActivity::class.java else LoginActivity::class.java
        startActivity(Intent(this, target))
        finish()
    }
}

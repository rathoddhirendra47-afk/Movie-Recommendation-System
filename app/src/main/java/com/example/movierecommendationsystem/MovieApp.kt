package com.example.movierecommendationsystem

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class MovieApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("CineMatchSettings", MODE_PRIVATE)
        when (prefs.getString("theme", "system")) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark", "oled" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
}

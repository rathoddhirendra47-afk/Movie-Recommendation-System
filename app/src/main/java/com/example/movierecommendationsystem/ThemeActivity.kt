package com.example.movierecommendationsystem

import android.os.Bundle
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class ThemeActivity : AppCompatActivity() {

    private lateinit var themeRadioGroup: RadioGroup
    private lateinit var radioLight: RadioButton
    private lateinit var radioDark: RadioButton
    private lateinit var radioOled: RadioButton
    private lateinit var radioSystem: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_theme)

        themeRadioGroup = findViewById(R.id.themeRadioGroup)
        radioLight = findViewById(R.id.radioLight)
        radioDark = findViewById(R.id.radioDark)
        radioOled = findViewById(R.id.radioOled)
        radioSystem = findViewById(R.id.radioSystem)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        loadSavedTheme()

        themeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioLight -> {
                    saveTheme("light")
                    AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                    )
                }
                R.id.radioDark -> {
                    saveTheme("dark")
                    AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                    )
                }
                R.id.radioOled -> {
                    saveTheme("oled")
                    AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                    )
                }
                R.id.radioSystem -> {
                    saveTheme("system")
                    AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                    )
                }
            }
        }
    }

    private fun saveTheme(theme: String) {
        val preferences = getSharedPreferences("CineMatchSettings", MODE_PRIVATE)
        preferences.edit()
            .putString("theme", theme)
            .apply()
    }

    private fun loadSavedTheme() {
        val preferences = getSharedPreferences("CineMatchSettings", MODE_PRIVATE)
        val theme = preferences.getString("theme", "system")

        when (theme) {
            "light" -> radioLight.isChecked = true
            "dark" -> radioDark.isChecked = true
            "oled" -> radioOled.isChecked = true
            "system" -> radioSystem.isChecked = true
        }
    }
}

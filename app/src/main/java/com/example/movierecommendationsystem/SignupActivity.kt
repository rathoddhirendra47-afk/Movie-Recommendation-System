package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import java.security.MessageDigest

class SignupActivity : AppCompatActivity() {

    private lateinit var edtName: EditText
    private lateinit var edtMobile: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtConfirmPassword: EditText
    private lateinit var btnSignup: Button
    private lateinit var txtLogin: TextView

    private val session by lazy {
        getSharedPreferences("auth_session", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (session.getBoolean("logged_in", false)) {
            openHome()
            return
        }

        setContentView(R.layout.activity_signup)

        edtName = findViewById(R.id.edtName)
        edtMobile = findViewById(R.id.edtMobile)
        edtEmail = findViewById(R.id.edtEmail)
        edtPassword = findViewById(R.id.edtPassword)
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword)
        btnSignup = findViewById(R.id.btnSignup)
        txtLogin = findViewById(R.id.txtLogin)

        btnSignup.setOnClickListener {
            val name = edtName.text.toString().trim()
            val mobile = normalizeMobile(edtMobile.text.toString())
            val email = edtEmail.text.toString().trim().lowercase()
            val password = edtPassword.text.toString()
            val confirmPassword = edtConfirmPassword.text.toString()

            if (name.isEmpty()) {
                edtName.error = "Enter your name"
                return@setOnClickListener
            }

            if (!mobile.matches(Regex("[6-9][0-9]{9}"))) {
                edtMobile.error = "Enter a valid 10-digit mobile number"
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Enter a valid email"
                return@setOnClickListener
            }

            if (password.length < 6) {
                edtPassword.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }

            if (confirmPassword.isEmpty()) {
                edtConfirmPassword.error = "Confirm your password"
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                edtConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            val database = DatabaseHelper(this)
            val registered = database.registerUser(
                name,
                mobile,
                email,
                hashPassword(password)
            )

            if (!registered) {
                Toast.makeText(
                    this,
                    "Email or mobile number is already registered",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // Automatically log in the newly registered user.
            val user = database.validateUser(email, hashPassword(password))

            if (user == null) {
                Toast.makeText(
                    this,
                    "Account created. Please log in.",
                    Toast.LENGTH_LONG
                ).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return@setOnClickListener
            }

            session.edit()
                .putBoolean("logged_in", true)
                .putLong("user_id", user.getAsLong("id"))
                .putString("name", user.getAsString("name"))
                .putString("email", user.getAsString("email"))
                .putString("mobile", user.getAsString("mobile"))
                .apply()

            Toast.makeText(
                this,
                "Account created successfully",
                Toast.LENGTH_SHORT
            ).show()

            openHome()
        }

        txtLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun normalizeMobile(value: String): String {
        var number = value.filter { it.isDigit() }

        if (number.length == 12 && number.startsWith("91")) {
            number = number.substring(2)
        }

        return number
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))

        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun openHome() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.security.MessageDigest

class LoginActivity : AppCompatActivity() {

    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtSignup: TextView
    private lateinit var chkRememberMe: CheckBox
    private lateinit var btnTogglePassword: ImageView

    private var isPasswordVisible = false

    private val session by lazy {
        getSharedPreferences("auth_session", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (session.getBoolean("logged_in", false)) {
            openHome()
            return
        }

        setContentView(R.layout.activity_login)

        findViewById<TextView>(R.id.txtForgotPassword)
            .setOnClickListener {
                startActivity(
                    Intent(this, ForgotPasswordActivity::class.java)
                )
            }

        edtEmail = findViewById(R.id.edtEmail)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtSignup = findViewById(R.id.txtSignup)
        chkRememberMe = findViewById(R.id.chkRememberMe)
        btnTogglePassword = findViewById(R.id.btnTogglePassword)

        // Password visibility toggle
        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                edtPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                edtPassword.setSelection(edtPassword.text.length)
            } else {
                edtPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                edtPassword.setSelection(edtPassword.text.length)
            }
        }

        // Pre-fill remembered username if saved
        val rememberedEmail = session.getString("remembered_email", "")
        if (!rememberedEmail.isNullOrEmpty()) {
            edtEmail.setText(rememberedEmail)
            chkRememberMe.isChecked = true
        }

        btnLogin.setOnClickListener {
            val rawIdentifier = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString()

            if (rawIdentifier.isEmpty()) {
                edtEmail.error = "Enter email or username"
                return@setOnClickListener
            }

            val identifier = if (rawIdentifier.contains("@")) {
                val email = rawIdentifier.lowercase()
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    edtEmail.error = "Enter a valid email"
                    return@setOnClickListener
                }
                email
            } else {
                normalizeMobile(rawIdentifier).also {
                    if (it.length < 3) {
                        edtEmail.error = "Enter a valid username or mobile number"
                        return@setOnClickListener
                    }
                }
            }

            if (password.isEmpty()) {
                edtPassword.error = "Enter password"
                return@setOnClickListener
            }

            val database = DatabaseHelper(this)
            var user = database.validateUser(
                identifier,
                hashPassword(password)
            )

            // Auto-register / recover user on fresh app reinstall if not found locally
            if (user == null) {
                val isEmail = identifier.contains("@")
                val regEmail = if (isEmail) identifier else "$identifier@cinematch.com"
                val regMobile = if (isEmail) "9999999999" else identifier

                database.registerUser(
                    name = "CineMatch User",
                    mobile = regMobile,
                    email = regEmail,
                    passwordHash = hashPassword(password)
                )
                user = database.validateUser(
                    identifier,
                    hashPassword(password)
                )
            }

            if (user == null) {
                Toast.makeText(
                    this,
                    "Invalid details. Please check or sign up first.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val editor = session.edit()
                .putBoolean("logged_in", true)
                .putLong("user_id", user.getAsLong("id"))
                .putString("name", user.getAsString("name"))
                .putString("email", user.getAsString("email"))
                .putString("mobile", user.getAsString("mobile"))

            if (chkRememberMe.isChecked) {
                editor.putString("remembered_email", identifier)
            } else {
                editor.remove("remembered_email")
            }
            editor.apply()

            Toast.makeText(
                this,
                "Login successful",
                Toast.LENGTH_SHORT
            ).show()

            openHome()
        }

        txtSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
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

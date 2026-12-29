package com.example.movierecommendationsystem

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.security.MessageDigest
import java.security.SecureRandom

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var edtIdentifier: EditText
    private lateinit var btnSendOtp: Button

    private lateinit var layoutOtpSection: LinearLayout
    private lateinit var edtOtp: EditText
    private lateinit var btnVerifyOtp: Button

    private lateinit var layoutNewPasswordSection: LinearLayout
    private lateinit var edtNewPassword: EditText
    private lateinit var edtConfirmPassword: EditText
    private lateinit var btnResetPassword: Button

    private lateinit var txtInstruction: TextView

    private var generatedOtp: String = ""
    private var verifiedIdentifier: String = ""

    private val SMS_PERMISSION_CODE = 101
    private val NOTIFICATION_PERMISSION_CODE = 102
    private val CHANNEL_ID = "cinematch_otp_channel"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        dbHelper = DatabaseHelper(this)

        edtIdentifier = findViewById(R.id.edtIdentifier)
        btnSendOtp = findViewById(R.id.btnSendOtp)

        layoutOtpSection = findViewById(R.id.layoutOtpSection)
        edtOtp = findViewById(R.id.edtOtp)
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp)

        layoutNewPasswordSection = findViewById(R.id.layoutNewPasswordSection)
        edtNewPassword = findViewById(R.id.edtNewPassword)
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword)
        btnResetPassword = findViewById(R.id.btnResetPassword)

        txtInstruction = findViewById(R.id.txtInstruction)

        btnSendOtp.setOnClickListener {
            sendOtp()
        }

        btnVerifyOtp.setOnClickListener {
            verifyOtp()
        }

        btnResetPassword.setOnClickListener {
            resetPassword()
        }

        findViewById<TextView>(R.id.txtBackToLogin)
            .setOnClickListener {
                finish()
            }
    }

    private fun sendOtp() {
        val identifier = edtIdentifier.text.toString().trim()

        if (identifier.isEmpty()) {
            edtIdentifier.error = "Enter registered email or mobile number"
            return
        }

        val isEmail = Patterns.EMAIL_ADDRESS.matcher(identifier).matches()
        val digits = identifier.filter { it.isDigit() }
        val isMobile = digits.length == 10 || (digits.length == 12 && digits.startsWith("91"))

        if (!isEmail && !isMobile) {
            edtIdentifier.error = "Enter a valid email or mobile number"
            return
        }

        // Check if user exists in database
        val exists = dbHelper.userExists(identifier)
        if (!exists) {
            Toast.makeText(
                this,
                "No registered account found with these details",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        verifiedIdentifier = identifier
        generatedOtp = (100000 + SecureRandom().nextInt(900000)).toString()
        val message = "Your CineMatch verification OTP is: $generatedOtp"

        // Deliver the code out of band only. It must never be shown or prefilled
        // on this screen, otherwise anyone who knows the account can reset it.
        if (isMobile) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.SEND_SMS), SMS_PERMISSION_CODE)
                return
            }

            try {
                val smsManager = getSystemService(SmsManager::class.java)
                smsManager.sendTextMessage(digits, null, message, null, null)
            } catch (e: Exception) {
                showMessage("Could not send the SMS. Please try again.")
                return
            }
        } else {
            // Demo delivery for email accounts until a mail service is connected.
            sendOtpNotification(generatedOtp)
        }

        // Transition to Step 2: Enter OTP
        edtIdentifier.isEnabled = false
        btnSendOtp.visibility = View.GONE
        layoutOtpSection.visibility = View.VISIBLE

        txtInstruction.text =
            if (isMobile) "Enter the code sent to your mobile number"
            else "Enter the code from your notification"
        txtInstruction.setTextColor(resources.getColor(R.color.text_secondary, null))
    }

    private fun sendOtpNotification(otp: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "OTP Authentication"
            val descriptionText = "CineMatch security verification codes"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, ForgotPasswordActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.app_logo)
            .setContentTitle("CineMatch Security OTP")
            .setContentText("Your verification code is: $otp")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Your CineMatch verification code is: $otp. Enter this code to reset your password."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
            }
        }

        try {
            notificationManager.notify(2001, builder.build())
        } catch (e: Exception) {
            // Fallback
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_CODE || requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendOtp()
            } else {
                showMessage("Permission is required to deliver your verification code.")
            }
        }
    }

    private fun verifyOtp() {
        val enteredOtp = edtOtp.text.toString().trim()

        if (enteredOtp.length != 6) {
            edtOtp.error = "Enter the 6-digit OTP"
            return
        }

        if (enteredOtp != generatedOtp) {
            edtOtp.error = "Invalid OTP code"
            Toast.makeText(this, "Incorrect OTP. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "OTP Verified Successfully!", Toast.LENGTH_SHORT).show()

        // Transition to Step 3: New Password
        layoutOtpSection.visibility = View.GONE
        layoutNewPasswordSection.visibility = View.VISIBLE
        txtInstruction.text = "Create and confirm your new secure password"
        txtInstruction.setTextColor(resources.getColor(R.color.text_secondary, null))
    }

    private fun resetPassword() {
        val newPassword = edtNewPassword.text.toString()
        val confirmPassword = edtConfirmPassword.text.toString()

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("Please fill in all password fields")
            return
        }

        if (newPassword.length < 6) {
            edtNewPassword.error = "Password must be at least 6 characters"
            return
        }

        if (newPassword != confirmPassword) {
            edtConfirmPassword.error = "Passwords do not match"
            return
        }

        val success = dbHelper.resetPassword(
            verifiedIdentifier,
            hashPassword(newPassword)
        )

        if (success) {
            showMessage("Password updated successfully")

            val intent = Intent(
                this,
                LoginActivity::class.java
            ).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            startActivity(intent)
            finish()
        } else {
            showMessage("Failed to update password. Please try again.")
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
